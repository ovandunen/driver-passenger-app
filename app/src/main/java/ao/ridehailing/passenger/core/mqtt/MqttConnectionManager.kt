package ao.ridehailing.passenger.core.mqtt

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

class MqttConnectionManager(
    private val gateway: MqttGateway,
    private val bus: MqttMessageBus,
    private val scope: CoroutineScope,
    private val brokerHost: () -> String = { "" },
    private val brokerPort: () -> Int = { 0 },
    private val tls: () -> Boolean = { false },
    private val username: () -> String = { "" },
    private val password: () -> String = { "" },
    private val certPin: String = "",
) {
    private var config: MqttConfig? = null
    private var attempt = 0
    private var ready = false
    private val listening = AtomicBoolean(false)
    val messages: SharedFlow<MqttMessage> = bus.stream

    init {
        listen()
    }

    fun listen() {
        if (!listening.compareAndSet(false, true)) return
        scope.launch {
            gateway.incoming().collect { bus.emit(it) }
        }
    }

    fun isReady() = ready

    suspend fun connect(next: MqttConfig) {
        config = next
        gateway.setWill(next.willTopic, next.willBody)
        open()
    }

    suspend fun subscribe(topic: String, qos: Int) {
        if (PassengerTopics.forbidden(topic)) return
        gateway.subscribe(topic, qos)
    }

    suspend fun publish(topic: String, body: String, qos: Int): Boolean = gateway.publish(topic, body, qos)

    suspend fun disconnectSession() {
        ready = false
        gateway.disconnect()
    }

    fun brokerConfig(passengerId: String): MqttConfig = MqttConfig(
        host = brokerHost(),
        port = brokerPort(),
        tls = tls(),
        username = username(),
        password = password(),
        clientId = "passenger-$passengerId",
        willTopic = PassengerTopics.status(passengerId),
        willBody = PresenceBody.offline(),
        certPin = certPin,
    )

    private suspend fun open() {
        val current = config ?: return
        try {
            gateway.connect(current)
            attempt = 0
            ready = true
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            ready = false
            retry()
        }
    }

    private fun retry() {
        val wait = ReconnectDelay.millis(attempt)
        attempt += 1
        scope.launch {
            delay(wait)
            open()
        }
    }
}
