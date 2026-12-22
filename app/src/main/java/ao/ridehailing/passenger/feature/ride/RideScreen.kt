package ao.ridehailing.passenger.feature.ride

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ao.ridehailing.passenger.BuildConfig
import ao.ridehailing.passenger.core.data.DevAdvance
import ao.ridehailing.passenger.core.copy.Copy
import ao.ridehailing.passenger.core.map.MapCar
import ao.ridehailing.passenger.core.model.RidePhase
import ao.ridehailing.passenger.core.money.KwanzaFormat
import ao.ridehailing.passenger.core.ui.AppButton
import ao.ridehailing.passenger.core.ui.BtnKind
import ao.ridehailing.passenger.core.ui.OfflineStrip
import ao.ridehailing.passenger.feature.call.CallPanel
import ao.ridehailing.passenger.feature.chat.ChatPanel
import ao.ridehailing.passenger.feature.home.NearbyViewModel
import ao.ridehailing.passenger.feature.safety.SosScreen

private enum class RideOverlay { None, Chat, Call, Sos }

@Composable
fun RideScreen(
    onPay: (rideId: String, amount: Long, method: String) -> Unit,
    onHome: () -> Unit,
    onDone: (rideId: String, amount: Long) -> Unit,
    request: RideRequestViewModel = hiltViewModel(),
    assigned: DriverAssignedViewModel = hiltViewModel(),
    tracking: TrackingViewModel = hiltViewModel(),
    arrived: DriverArrivedViewModel = hiltViewModel(),
    inTrip: InTripViewModel = hiltViewModel(),
    advance: DevAdvance = hiltViewModel<DevAdvanceHolder>().advance,
    sync: RideSyncViewModel = hiltViewModel(),
    nearby: NearbyViewModel = hiltViewModel(),
) {
    val state by request.state.collectAsStateWithLifecycle()
    val cars by nearby.drivers.collectAsStateWithLifecycle()
    val notice by sync.ride.collectAsStateWithLifecycle()
    val incomingRide by sync.incomingRide.collectAsStateWithLifecycle()
    val driver by assigned.state.collectAsStateWithLifecycle()
    val track by tracking.state.collectAsStateWithLifecycle()
    val arrivedState by arrived.state.collectAsStateWithLifecycle()
    val trip by inTrip.state.collectAsStateWithLifecycle()
    var overlay by remember { mutableStateOf(RideOverlay.None) }
    val online = rememberOnline()
    LaunchedEffect(Unit) { request.prepare() }
    LaunchedEffect(incomingRide) {
        if (incomingRide.isNotBlank() && incomingRide == state.rideId) overlay = RideOverlay.Call
    }
    LaunchedEffect(notice) {
        val current = notice ?: return@LaunchedEffect
        request.apply(current.snapshot)
        assigned.show(current.snapshot)
        inTrip.show(current.snapshot)
        tracking.onPhase(current.snapshot.phase)
        val driverLat = current.snapshot.driverLat
        val driverLng = current.snapshot.driverLng
        if (driverLat != null && driverLng != null) {
            tracking.onLocation(driverLat, driverLng, current.snapshot.pickup.lat, current.snapshot.pickup.lng)
        }
        val driverCard = current.snapshot.driver
        if (driverCard != null && current.snapshot.phase == RidePhase.ARRIVED) {
            arrived.onArrived(driverCard.plate, current.snapshot.arrivedAtMs ?: System.currentTimeMillis(), System.currentTimeMillis())
        }
    }
    LaunchedEffect(state.phase, state.rideId, state.fareKz, state.method, notice) {
        val id = state.rideId.orEmpty()
        val current = notice
        val exit = RideNotices.confirmExit(id, current)
        val sameRide = current == null || current.snapshot.id == id || id.isBlank()
        when {
            state.phase == RidePhase.CANCELLED -> onHome()
            current != null && current.snapshot.id == id && current.snapshot.phase == RidePhase.CANCELLED -> onHome()
            exit == ConfirmExit.Rate && current?.snapshot?.id == id && !sync.passengerAlreadyConfirmed(id) -> onDone(id, state.fareKz)
            exit == ConfirmExit.Leave -> Unit
            sameRide && RideNotices.promptsPay(state.phase) && !sync.passengerAlreadyConfirmed(id) -> onPay(id, state.fareKz, state.method)
            state.phase == RidePhase.RATED -> onDone(id, state.fareKz)
        }
    }
    val rideId = state.rideId
    val markerId = driver.id.ifBlank { "driver" }
    val carsOnMap = if (driver.lat == 0.0 && driver.lng == 0.0) {
        cars
    } else {
        cars.filter { it.id != markerId } + MapCar(markerId, driver.lat, driver.lng)
    }
    if (overlay == RideOverlay.Chat && rideId != null) {
        ChatPanel(rideId, enabled = state.phase != RidePhase.RATED, title = driver.name, plate = driver.vehicle.substringAfterLast(" · "), onBack = { overlay = RideOverlay.None })
        return
    }
    if (overlay == RideOverlay.Call && rideId != null) {
        CallPanel(
            rideId,
            state.phase,
            driver.name.ifBlank { "Motorista" },
            onClose = { overlay = RideOverlay.None },
            incoming = incomingRide == rideId,
        )
        return
    }
    if (overlay == RideOverlay.Sos && rideId != null) {
        SosScreen(rideId, driver.name, driver.vehicle.substringAfterLast(" · "), state.destinationLabel, onBack = { overlay = RideOverlay.None })
        return
    }
    Box(Modifier.fillMaxSize()) {
        if (!online && state.rideId != null) OfflineStrip(Copy.Offline)
        when (state.phase) {
            RidePhase.REQUESTED -> SearchingPhase(state.quoteLabel, state.destinationLabel, request::cancel, state.pickupLat, state.pickupLng, cars)
            RidePhase.MATCHED -> AssignedPhase(driver.name, driver.rating, driver.vehicle, driver.eta, false, { overlay = RideOverlay.Chat }, { overlay = RideOverlay.Call }, { overlay = RideOverlay.Sos }, request::cancel, state.pickupLat, state.pickupLng, carsOnMap)
            RidePhase.EN_ROUTE -> AssignedPhase(driver.name, driver.rating, driver.vehicle, driver.eta.ifBlank { "${track.eta} min" }, track.arriving, { overlay = RideOverlay.Chat }, { overlay = RideOverlay.Call }, { overlay = RideOverlay.Sos }, request::cancel, state.pickupLat, state.pickupLng, carsOnMap)
            RidePhase.ARRIVED, RidePhase.BOARDING -> ArrivedPhase(arrivedState.plate.ifBlank { driver.vehicle.substringAfterLast(" · ") }, arrivedState.remainingSec, driver.vehicle, { overlay = RideOverlay.Chat })
            RidePhase.IN_TRIP -> InTripPhase(driver.name, driver.rating, state.destinationLabel, trip.eta, KwanzaFormat.format(state.fareKz), { overlay = RideOverlay.Chat }, { overlay = RideOverlay.Call }, { overlay = RideOverlay.Sos }, { rideId?.let(inTrip::share) }, state.destinationLat, state.destinationLng, cars)
            else -> ConfirmPhase(state.pickupLabel, state.destinationLabel, state.etaLabel, state.quoteLabel, state.method, state.error, { request.selectMethod(nextMethod(state.method)) }, request::request, state.pickupLat, state.pickupLng)
        }
        if (BuildConfig.DEV_BYPASS_LOGIN && state.rideId != null) {
            AppButton(
                "Avançar estado",
                {
                    advance.next()?.let { snap ->
                        request.apply(snap)
                        assigned.show(snap)
                        inTrip.show(snap)
                        tracking.onPhase(snap.phase)
                        val driverCard = snap.driver
                        if (driverCard != null && snap.phase == RidePhase.ARRIVED) {
                            arrived.onArrived(driverCard.plate, snap.arrivedAtMs ?: System.currentTimeMillis(), System.currentTimeMillis())
                        }
                    }
                },
                Modifier.align(Alignment.TopCenter).padding(top = 4.dp),
                kind = BtnKind.Ghost,
                small = true,
                fill = false,
            )
        }
    }
}

@Composable
private fun rememberOnline(): Boolean {
    val context = LocalContext.current
    var online by remember { mutableStateOf(true) }
    DisposableEffect(context) {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) { online = true }
            override fun onLost(network: Network) { online = false }
        }
        runCatching { manager.registerDefaultNetworkCallback(callback) }
        onDispose { runCatching { manager.unregisterNetworkCallback(callback) } }
    }
    return online
}

private fun nextMethod(current: String) = when (current) {
    "CASH" -> "MULTICAIXA"
    "MULTICAIXA" -> "CARD"
    "CARD" -> "WALLET"
    else -> "CASH"
}
