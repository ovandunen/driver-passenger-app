package ao.ridehailing.passenger.feature.ride

import androidx.lifecycle.viewModelScope
import ao.ridehailing.passenger.core.architecture.BaseViewModel
import ao.ridehailing.passenger.core.copy.Copy
import ao.ridehailing.passenger.core.data.Clock
import ao.ridehailing.passenger.core.data.RideRepository
import ao.ridehailing.passenger.core.data.TripDraft
import ao.ridehailing.passenger.core.model.Place
import ao.ridehailing.passenger.core.model.RidePhase
import ao.ridehailing.passenger.core.model.RideRequest
import ao.ridehailing.passenger.core.model.RideSnapshot
import ao.ridehailing.passenger.core.money.KwanzaFormat
import ao.ridehailing.passenger.core.mqtt.RideHail
import ao.ridehailing.passenger.core.network.NetworkResult
import ao.ridehailing.passenger.core.ride.CancelPolicy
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
) : BaseViewModel<RequestUi>(RequestUi()) {

    fun prepare() {
        val destination = draft.destination ?: return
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
        viewModelScope.launch {
            when (val result = rides.cancel(id, clock.now())) {
                is NetworkResult.Success -> apply(result.value)
                is NetworkResult.Failure -> if (currentState.phase == RidePhase.REQUESTED) {
                setState(currentState.copy(phase = RidePhase.CANCELLED, searching = false, cancelVisible = false, feeKz = 0))
            } else {
                setState(currentState.copy(error = result.message))
            }
            }
        }
    }

    fun apply(snapshot: RideSnapshot) {
        setState(
            currentState.copy(
                phase = snapshot.phase,
                rideId = snapshot.id,
                searching = snapshot.phase == RidePhase.REQUESTED,
                cancelVisible = CancelPolicy.visible(snapshot.phase),
                feeKz = snapshot.noShowFeeKz,
                error = null,
                pickupLabel = snapshot.pickup.label,
                destinationLabel = snapshot.destination.label,
                fareKz = snapshot.fareMaxKz,
                pickupLat = snapshot.pickup.lat,
                pickupLng = snapshot.pickup.lng,
                destinationLat = snapshot.destination.lat,
                destinationLng = snapshot.destination.lng,
            ),
        )
    }
}

data class AssignedUi(
    val name: String = "",
    val rating: String = "",
    val vehicle: String = "",
    val eta: String = "",
    val cancelVisible: Boolean = false,
    val phase: RidePhase = RidePhase.IDLE,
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
        setState(
            AssignedUi(
                name = driver?.name.orEmpty(),
                rating = if (driver == null) "" else "${driver.rating} ★",
                vehicle = if (driver == null) "" else "${driver.make} ${driver.model} · ${driver.color} · ${driver.plate}",
                eta = "Chega em ${snapshot.etaMin} min",
                cancelVisible = CancelPolicy.visible(snapshot.phase),
                phase = snapshot.phase,
            ),
        )
    }

    fun cancel() {
        val id = rideId ?: return
        if (!currentState.cancelVisible) return
        viewModelScope.launch { rides.cancel(id, clock.now()) }
    }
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
