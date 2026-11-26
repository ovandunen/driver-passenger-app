package ao.ridehailing.passenger.feature.ride

import ao.ridehailing.passenger.core.mqtt.MqttMessageBus
import ao.ridehailing.passenger.di.AppScope
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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
    val ride: StateFlow<RideNotice?> = rides.asStateFlow()
    val payment: StateFlow<String?> = payments.asStateFlow()
    val incomingRide: StateFlow<String> = calls.asStateFlow()

    init {
        scope.launch {
            bus.stream.collect { message ->
                if (message.body.contains("\"type\":\"call.incoming\"") && message.body.contains("\"from\":\"driver\"")
                    && !message.body.contains("phone") && !message.body.contains("proxyNumber")
                ) {
                    val rideId = message.body.substringAfter("\"rideId\":\"").substringBefore("\"")
                    if (rideId.isNotBlank() && !rideId.contains("+")) calls.value = rideId
                }
                val notice = RideNotices.parse(message.body) ?: return@collect
                if (notice.paymentStatus != null) {
                    payments.value = notice.paymentStatus
                }
                rides.value = notice
            }
        }
    }
}

@HiltViewModel
class RideSyncViewModel @Inject constructor(sync: RideSync) : ViewModel() {
    val ride: StateFlow<RideNotice?> = sync.ride
    val payment: StateFlow<String?> = sync.payment
    val incomingRide: StateFlow<String> = sync.incomingRide
}
