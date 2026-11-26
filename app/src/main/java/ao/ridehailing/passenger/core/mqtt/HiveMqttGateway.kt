package ao.ridehailing.passenger.core.mqtt

import android.util.Log
import ao.ridehailing.passenger.BuildConfig
import com.hivemq.client.mqtt.MqttClient
import com.hivemq.client.mqtt.datatypes.MqttQos
import com.hivemq.client.mqtt.mqtt5.Mqtt5AsyncClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLException

class HiveMqttGateway : MqttGateway {
    private val incoming = MutableSharedFlow<MqttMessage>(extraBufferCapacity = 64)
    private var client: Mqtt5AsyncClient? = null
    private var willTopic = ""
    private var willBody = ""

    override suspend fun connect(config: MqttConfig) = withContext(Dispatchers.IO) {
        val built = MqttClient.builder()
            .useMqttVersion5()
            .identifier(config.clientId)
            .serverHost(config.host)
            .serverPort(config.port)
        if (config.tls) built.sslWithDefaultConfig()
        if (config.tls && config.certPin.isNotBlank()) {
            PinnedSsl.check(config.certPin)
        }
        val next = built.buildAsync()
        var connect = next.connectWith().cleanStart(true)
        if (config.username.isNotEmpty()) {
            connect = connect.simpleAuth()
                .username(config.username)
                .password(config.password.toByteArray(Charsets.UTF_8))
                .applySimpleAuth()
        }
        val topic = config.willTopic.ifEmpty { willTopic }
        val body = config.willBody.ifEmpty { willBody }
        if (topic.isNotEmpty()) {
            connect = connect.willPublish()
                .topic(topic)
                .payload(body.toByteArray(Charsets.UTF_8))
                .qos(MqttQos.AT_LEAST_ONCE)
                .applyWillPublish()
        }
        connect.send().get(15, TimeUnit.SECONDS)
        client = next
    }

    override suspend fun disconnect() = withContext(Dispatchers.IO) {
        client?.disconnect()?.get(15, TimeUnit.SECONDS)
        client = null
    }

    override suspend fun subscribe(topic: String, qos: Int) {
        if (PassengerTopics.forbidden(topic)) return
        val current = client ?: return
        withContext(Dispatchers.IO) {
            try {
                current.subscribeWith()
                    .topicFilter(topic)
                    .qos(qosOf(qos))
                    .callback { publish ->
                        val text = String(publish.payloadAsBytes, Charsets.UTF_8)
                        MqttLog.debug(publish.topic.toString(), text)
                        incoming.tryEmit(
                            MqttMessage(publish.topic.toString(), text, qos, MessageIds.from(text)),
                        )
                    }
                    .send()
                    .get(15, TimeUnit.SECONDS)
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (failed: Exception) {
                Log.w("passenger-mqtt", "subscribe $topic failed: ${failed.message}")
            }
        }
    }

    override suspend fun unsubscribe(topic: String) {
        val current = client ?: return
        withContext(Dispatchers.IO) {
            try {
                current.unsubscribeWith().topicFilter(topic).send().get(15, TimeUnit.SECONDS)
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (failed: Exception) {
                Log.w("passenger-mqtt", "unsubscribe $topic failed: ${failed.message}")
            }
        }
    }

    override suspend fun publish(topic: String, body: String, qos: Int): Boolean {
        val current = client ?: return false
        MqttLog.debug(topic, body)
        return withContext(Dispatchers.IO) {
            try {
                current.publishWith()
                    .topic(topic)
                    .payload(body.toByteArray(Charsets.UTF_8))
                    .qos(qosOf(qos))
                    .send()
                    .get(15, TimeUnit.SECONDS)
                true
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (failed: Exception) {
                Log.w("passenger-mqtt", "publish $topic failed: ${failed.message}")
                false
            }
        }
    }

    override fun incoming(): Flow<MqttMessage> = incoming

    override fun setWill(topic: String, body: String) {
        willTopic = topic
        willBody = body
    }
}

private fun qosOf(qos: Int): MqttQos = if (qos == 0) MqttQos.AT_MOST_ONCE else MqttQos.AT_LEAST_ONCE

object PayloadMasker {
    private val phone = Regex("\\+244\\d{9}")
    private val pan = Regex("\\b\\d{13,16}\\b")

    fun mask(body: String): String = pan.replace(phone.replace(body, "[phone]"), "[pan]")
        .replace(Regex("\"name\"\\s*:\\s*\"[^\"]*\""), "\"name\":\"[name]\"")
}

object MqttLog {
    fun debug(topic: String, body: String) {
        if (!BuildConfig.DEBUG) return
        Log.d("passenger-mqtt", "$topic ${PayloadMasker.mask(body)}")
    }
}

object PinnedSsl {
    fun check(pin: String) {
        if (!pin.matches(Regex("^[A-Za-z0-9+/]{43}=$"))) {
            throw SSLException("pin")
        }
    }
}
