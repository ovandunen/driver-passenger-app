package ao.ridehailing.passenger.feature.ride

import androidx.lifecycle.viewModelScope
import ao.ridehailing.passenger.core.architecture.BaseViewModel
import ao.ridehailing.passenger.core.copy.Copy
import ao.ridehailing.passenger.core.data.Clock
import ao.ridehailing.passenger.core.data.RideRepository
import ao.ridehailing.passenger.core.data.TripDraft
import ao.ridehailing.passenger.core.model.DriverCard
import ao.ridehailing.passenger.core.model.Place
import ao.ridehailing.passenger.core.model.RidePhase
import ao.ridehailing.passenger.core.model.RideRequest
import ao.ridehailing.passenger.core.model.RideSnapshot
import ao.ridehailing.passenger.core.money.KwanzaFormat
import ao.ridehailing.passenger.core.mqtt.RideHail
import ao.ridehailing.passenger.core.network.NetworkResult
import ao.ridehailing.passenger.core.ride.CancelPolicy
import ao.ridehailing.passenger.core.ride.RideProgress
import ao.ridehailing.passenger.core.ride.Proximity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RequestUi(
    val quoteLabel: String = "",
    val etaLabel: String = "",
    val method: String = "CASH",
    val phase: RidePhase = RidePhase.IDLE,
    val error: String? = null,
    val cancelVisible: Boolean = false,
    val feeKz: Long = 0,
    val searching: Boolean = false,
    val rideId: String? = null,
    val pickupLabel: String = "",
    val destinationLabel: String = "",
    val fareKz: Long = 0,
    val pickupLat: Double = 0.0,
    val pickupLng: Double = 0.0,
    val destinationLat: Double = 0.0,
    val destinationLng: Double = 0.0,
)

@HiltViewModel
class RideRequestViewModel @Inject constructor(
    private val rides: RideRepository,
    private val draft: TripDraft,
    private val clock: Clock,
    private val hail: RideHail,
    private val sync: RideSync,
) : BaseViewModel<RequestUi>(RequestUi()) {
    init {
        viewModelScope.launch {
            sync.passengerConfirmedRides.collect { ids ->
                val id = currentState.rideId
                if (id != null && id in ids) releasePaidRide()
            }
        }
        viewModelScope.launch {
            sync.ride.collect { notice ->
                val snapshot = notice?.snapshot ?: return@collect
                apply(snapshot)
            }
        }
    }

    fun prepare() {
        val destination = draft.destination ?: return
        if (draft.armRequest) releaseIfFinished()
        viewModelScope.launch {
            when (val quote = rides.estimate(draft.pickup, destination)) {
                is NetworkResult.Success -> setState(
                    currentState.copy(
                        quoteLabel = KwanzaFormat.range(quote.value.minKz, quote.value.maxKz),
                        etaLabel = "${quote.value.etaMin}–${quote.value.etaMax} min",
                        method = draft.method,
                        pickupLabel = draft.pickup.label,
                        destinationLabel = destination.label,
                        fareKz = quote.value.maxKz,
                        pickupLat = draft.pickup.lat,
                        pickupLng = draft.pickup.lng,
                        destinationLat = destination.lat,
                        destinationLng = destination.lng,
                    ),
                )
                is NetworkResult.Failure -> setState(currentState.copy(error = quote.message))
            }
            if (draft.armRequest) {
                draft.armRequest = false
                send(destination)
            }
        }
    }

    fun selectMethod(method: String) {
        draft.method = method
        setState(currentState.copy(method = method))
    }

    fun request() {
        val destination = draft.destination ?: return
        releaseIfFinished()
        viewModelScope.launch { send(destination) }
    }

    private suspend fun send(destination: Place) {
        val snapshot = RideSnapshot(
            id = currentState.rideId ?: java.util.UUID.randomUUID().toString(),
            phase = RidePhase.REQUESTED,
            pickup = draft.pickup,
            destination = destination,
            fareMinKz = currentState.fareKz,
            fareMaxKz = currentState.fareKz,
            etaMin = 0,
            etaMax = 0,
            driver = null,
            arrivedAtMs = null,
            paymentMethod = draft.method,
            paymentToken = draft.token,
            noShowFeeKz = 0,
            driverLat = null,
            driverLng = null,
            shareUrl = null,
        )
        if (hail.announced(snapshot)) apply(snapshot) else setState(currentState.copy(error = Copy.NoDrivers))
    }

    fun cancel() {
        val id = currentState.rideId ?: return
        if (!currentState.cancelVisible) return
        val phase = currentState.phase
        viewModelScope.launch {
            when (val result = rides.cancel(id, clock.now())) {
                is NetworkResult.Success -> {
                    hail.cancelled(id)
                    apply(result.value)
                }
                is NetworkResult.Failure -> if (CancelPolicy.visible(phase)) {
                    hail.cancelled(id)
                    setState(currentState.copy(phase = RidePhase.CANCELLED, searching = false, cancelVisible = false, feeKz = 0, error = null))
                } else {
                    setState(currentState.copy(error = result.message))
                }
            }
        }
    }

    fun apply(snapshot: RideSnapshot) {
        if (snapshot.id.isNotBlank() && sync.passengerAlreadyConfirmed(snapshot.id) && RideNotices.rideClosed(snapshot.phase)) {
            if (currentState.rideId == snapshot.id) releasePaidRide()
            return
        }
        val currentId = currentState.rideId
        val switched = !currentId.isNullOrBlank() && snapshot.id.isNotBlank() && currentId != snapshot.id
        if (switched && !RideNotices.rideClosed(currentState.phase)) return
        if (!switched && !RideProgress.follows(currentState.phase, snapshot.phase)) return
        val keepPickup = snapshot.pickup.label.isBlank() && snapshot.pickup.lat == 0.0 && snapshot.pickup.lng == 0.0
        val keepDestination = snapshot.destination.label.isBlank() && snapshot.destination.lat == 0.0 && snapshot.destination.lng == 0.0
        setState(
            currentState.copy(
                phase = snapshot.phase,
                rideId = snapshot.id.ifBlank { currentState.rideId },
                searching = snapshot.phase == RidePhase.REQUESTED,
                cancelVisible = CancelPolicy.visible(snapshot.phase),
                feeKz = snapshot.noShowFeeKz,
                error = null,
                pickupLabel = if (keepPickup) currentState.pickupLabel else snapshot.pickup.label,
                destinationLabel = if (keepDestination) currentState.destinationLabel else snapshot.destination.label,
                fareKz = if (snapshot.fareMaxKz > 0) snapshot.fareMaxKz else currentState.fareKz,
                pickupLat = if (keepPickup) currentState.pickupLat else snapshot.pickup.lat,
                pickupLng = if (keepPickup) currentState.pickupLng else snapshot.pickup.lng,
                destinationLat = if (keepDestination) currentState.destinationLat else snapshot.destination.lat,
                destinationLng = if (keepDestination) currentState.destinationLng else snapshot.destination.lng,
            ),
        )
    }

    private fun releaseIfFinished() {
        val id = currentState.rideId
        val paid = id != null && sync.passengerAlreadyConfirmed(id)
        if (paid || RideNotices.rideClosed(currentState.phase)) releasePaidRide()
    }

    private fun releasePaidRide() {
        setState(
            currentState.copy(
                phase = RidePhase.IDLE,
                rideId = null,
                searching = false,
                cancelVisible = false,
                feeKz = 0,
            ),
        )
    }
}

data class AssignedUi(
    val id: String = "",
    val name: String = "",
    val rating: String = "",
    val vehicle: String = "",
    val eta: String = "",
    val cancelVisible: Boolean = false,
    val phase: RidePhase = RidePhase.IDLE,
    val lat: Double = 0.0,
    val lng: Double = 0.0,
)

@HiltViewModel
class DriverAssignedViewModel @Inject constructor(
    private val rides: RideRepository,
    private val clock: Clock,
) : BaseViewModel<AssignedUi>(AssignedUi()) {
    private var rideId: String? = null

    fun show(snapshot: RideSnapshot) {
        rideId = snapshot.id
        val driver = snapshot.driver
        val named = driverIdentified(driver)
        setState(
            AssignedUi(
                id = driver?.id?.ifBlank { currentState.id } ?: currentState.id,
                name = keptDriverName(currentState.name, driver),
                rating = if (named) "${driver?.rating} ★" else currentState.rating,
                vehicle = keptVehicle(currentState.vehicle, driver),
                eta = if (snapshot.etaMin > 0) "Chega em ${snapshot.etaMin} min" else currentState.eta.ifBlank { "A caminho" },
                cancelVisible = CancelPolicy.visible(snapshot.phase),
                phase = snapshot.phase,
                lat = snapshot.driverLat ?: currentState.lat,
                lng = snapshot.driverLng ?: currentState.lng,
            ),
        )
    }

    fun cancel() {
        val id = rideId ?: return
        if (!currentState.cancelVisible) return
        viewModelScope.launch { rides.cancel(id, clock.now()) }
    }
}

internal fun driverIdentified(driver: DriverCard?): Boolean {
    if (driver == null) return false
    if (driver.plate.isNotBlank()) return true
    return driver.name.isNotBlank() && driver.name != "Motorista"
}

internal fun keptDriverName(previous: String, driver: DriverCard?): String {
    val incoming = driver?.name.orEmpty()
    if (!driverIdentified(driver)) return previous.ifBlank { incoming }
    return incoming.ifBlank { previous }
}

internal fun keptVehicle(previous: String, driver: DriverCard?): String {
    if (driver == null || driver.plate.isBlank()) return previous
    return "${driver.make} ${driver.model} · ${driver.color} · ${driver.plate}"
}

data class TrackUi(
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val eta: Int = 0,
    val arriving: Boolean = false,
    val arrived: Boolean = false,
)

@HiltViewModel
class TrackingViewModel @Inject constructor() : BaseViewModel<TrackUi>(TrackUi()) {
    fun onLocation(lat: Double, lng: Double, pickupLat: Double, pickupLng: Double) {
        val near = Proximity.arriving(Proximity.meters(lat, lng, pickupLat, pickupLng))
        setState(currentState.copy(lat = lat, lng = lng, arriving = near && !currentState.arrived))
    }

    fun onEta(minutes: Int) {
        setState(currentState.copy(eta = minutes))
    }

    fun onPhase(phase: RidePhase) {
        setState(currentState.copy(arrived = phase == RidePhase.ARRIVED || phase == RidePhase.BOARDING))
    }
}
