package ao.ridehailing.passenger.feature.call

import androidx.lifecycle.viewModelScope
import ao.ridehailing.passenger.core.architecture.BaseViewModel
import ao.ridehailing.passenger.core.model.RidePhase
import ao.ridehailing.passenger.core.mqtt.CallTopics
import ao.ridehailing.passenger.core.mqtt.MqttConnectionManager
import ao.ridehailing.passenger.core.mqtt.MqttQos
import ao.ridehailing.passenger.core.ride.CallLimits
import ao.ridehailing.passenger.phase1.VoicePath
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class CallUi(
    val phase: RidePhase = RidePhase.MATCHED,
    val status: String = "",
    val callId: String? = null,
    val signallingUrl: String? = null,
    val proxyNumber: String? = null,
    val muted: Boolean = false,
    val speaker: Boolean = false,
    val ended: Boolean = false,
    val connected: Boolean = false,
)

@HiltViewModel
class CallViewModel @Inject constructor(
    private val mqtt: MqttConnectionManager,
) : BaseViewModel<CallUi>(CallUi()) {
    private var startedAt: Long? = null
    private val voice = VoicePath()

    fun start(rideId: String, phase: RidePhase, now: Long) {
        startedAt = now
        setState(currentState.copy(phase = phase, status = CallLimits.status(phase), ended = false))
        val messageId = UUID.randomUUID()
        val body = """{"type":"call.request","messageId":"$messageId","payload":{"rideId":"$rideId","who":"passenger"}}"""
        viewModelScope.launch {
            mqtt.publish(CallTopics.request(rideId), body, MqttQos.AT_LEAST_ONCE)
        }
    }

    fun onResponse(body: String) {
        val signal = quoted(body, "signallingUrl")
        if (signal != null && signal.startsWith("ride/") && !body.contains("sdpType")) {
            val offer = voice.localOffer(quoted(body, "callId") ?: "", "passenger", "v=0")
            viewModelScope.launch { mqtt.publish(signal, offer, MqttQos.AT_LEAST_ONCE) }
        }
        if (body.contains("sdpType")) voice.remote(body)
        setState(
            currentState.copy(
                callId = quoted(body, "callId"),
                signallingUrl = quoted(body, "signallingUrl"),
                proxyNumber = quoted(body, "proxyNumber"),
                connected = true,
            ),
        )
    }

    fun mute() {
        setState(currentState.copy(muted = !currentState.muted))
    }

    fun speaker() {
        setState(currentState.copy(speaker = !currentState.speaker))
    }

    fun end() {
        setState(currentState.copy(ended = true, connected = false))
    }

    fun tick(now: Long) {
        val started = startedAt ?: return
        if (now - started >= CallLimits.MAX_MS) end()
    }

    private fun quoted(body: String, key: String): String? {
        val token = "\"$key\":\""
        val start = body.indexOf(token)
        if (start < 0) return null
        val from = start + token.length
        val end = body.indexOf('"', from)
        return if (end < 0) null else body.substring(from, end)
    }
}
