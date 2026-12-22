package ao.ridehailing.passenger.feature.ride

import ao.ridehailing.passenger.core.mqtt.MqttMessageBus
import ao.ridehailing.passenger.di.AppScope
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RideSync @Inject constructor(
    bus: MqttMessageBus,
    @AppScope scope: CoroutineScope,
) {
    private val rides = MutableStateFlow<RideNotice?>(null)
    private val payments = MutableStateFlow<String?>(null)
    private val calls = MutableStateFlow("")
    private val confirmedByPassenger = MutableStateFlow<Set<String>>(emptySet())
    val ride: StateFlow<RideNotice?> = rides.asStateFlow()
    val payment: StateFlow<String?> = payments.asStateFlow()
    val incomingRide: StateFlow<String> = calls.asStateFlow()
    val passengerConfirmedRides: StateFlow<Set<String>> = confirmedByPassenger.asStateFlow()

    fun passengerConfirmed(rideId: String) {
        if (rideId.isBlank()) return
        confirmedByPassenger.update { it + rideId }
    }

    fun passengerAlreadyConfirmed(rideId: String): Boolean = rideId in confirmedByPassenger.value

    init {
        scope.launch {
            bus.stream.collect { message ->
                if (message.body.contains("\"type\":\"call.incoming\"") && message.body.contains("\"from\":\"driver\"")
                    && !message.body.contains("phone") && !message.body.contains("proxyNumber")
                ) {
                    val rideId = message.body.substringAfter("\"rideId\":\"").substringBefore("\"")
                    if (rideId.isNotBlank() && !rideId.contains("+")) calls.value = rideId
                }
                if (message.topic.endsWith("/location")) {
                    val current = rides.value ?: return@collect
                    val lat = RideNotices.number(message.body, "driverLat")
                        ?: RideNotices.number(message.body, "lat")
                    val lng = RideNotices.number(message.body, "driverLng")
                        ?: RideNotices.number(message.body, "lng")
                    if (lat != null && lng != null) {
                        rides.value = current.copy(
                            snapshot = current.snapshot.copy(driverLat = lat, driverLng = lng),
                        )
                    }
                    return@collect
                }
                val notice = RideNotices.parse(message.body) ?: return@collect
                if (RideNotices.reopensPay(rides.value, notice)) return@collect
                if (notice.paymentStatus != null) {
                    payments.value = notice.paymentStatus
                }
                val previous = rides.value
                rides.value = if (
                    previous != null &&
                    previous.snapshot.id == notice.snapshot.id &&
                    notice.snapshot.driverLat == null &&
                    previous.snapshot.driverLat != null
                ) {
                    notice.copy(
                        snapshot = notice.snapshot.copy(
                            driverLat = previous.snapshot.driverLat,
                            driverLng = previous.snapshot.driverLng,
                        ),
                    )
                } else {
                    notice
                }
            }
        }
    }
}

@HiltViewModel
class RideSyncViewModel @Inject constructor(private val sync: RideSync) : ViewModel() {
    val ride: StateFlow<RideNotice?> = sync.ride
    val payment: StateFlow<String?> = sync.payment
    val incomingRide: StateFlow<String> = sync.incomingRide

    fun passengerAlreadyConfirmed(rideId: String): Boolean = sync.passengerAlreadyConfirmed(rideId)
}
