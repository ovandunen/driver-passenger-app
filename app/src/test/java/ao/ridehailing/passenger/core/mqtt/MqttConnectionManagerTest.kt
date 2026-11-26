package ao.ridehailing.passenger.core.mqtt

import ao.ridehailing.passenger.core.security.CertPinCheck
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.security.MessageDigest
import java.util.Base64

class MqttExtrasTest {
    @Test
    fun acceptsDottedIpv4AndPort() {
        val endpoint = MqttExtras.parse("10.0.2.2", "1883")
        assertEquals("10.0.2.2", endpoint?.host)
        assertEquals(1883, endpoint?.port)
    }

    @Test
    fun rejectsHostnamesAndBadPorts() {
        assertEquals(null, MqttExtras.parse("broker.local", "1883"))
        assertEquals(null, MqttExtras.parse("10.0.2.2", ""))
        assertEquals(null, MqttExtras.parse("10.0.2.2", "0"))
        assertEquals(null, MqttExtras.parse("10.0.2", "1883"))
    }
}

class MqttConnectionManagerTest {
    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun connectSubscribePublishReceiveDedupAndReconnect() = runTest {
        val gateway = FakeMqttGateway()
        gateway.failTimes = 1
        val bus = MqttMessageBus()
        val manager = MqttConnectionManager(gateway, bus, backgroundScope)
        manager.listen()
        val seen = mutableListOf<String>()
        backgroundScope.launch { bus.stream.collect { seen += it.messageId } }
        runCurrent()
        manager.connect(
            MqttConfig("mqtt.example.ao", 8883, true, "", "", "passenger-P-DEV-001", "passenger/P-DEV-001/status", PresenceBody.offline()),
        )
        assertEquals(1, gateway.connects)
        advanceTimeBy(1_000)
        runCurrent()
        assertEquals(2, gateway.connects)
        assertEquals("passenger/P-DEV-001/status", gateway.willTopic)
        manager.subscribe("driver/D-1/ride-offers", 1)
        manager.subscribe("ride/R-1/state", 1)
        assertEquals(listOf("ride/R-1/state"), gateway.subscribed)
        manager.publish("ride/R-1/chat", "ola", 0)
        assertEquals("ride/R-1/chat", gateway.published.last())
        gateway.emit(MqttMessage("ride/R-1/state", """{"messageId":"m1"}""", 1, "m1"))
        gateway.emit(MqttMessage("ride/R-1/state", """{"messageId":"m1"}""", 1, "m1"))
        runCurrent()
        assertEquals(listOf("m1"), seen)
    }
}

class PassengerTopicTest {
    @Test
    fun passengerTaxonomyAndQos() {
        assertEquals("passenger/P-1/ride-status", PassengerTopics.rideStatus("P-1"))
        assertEquals("passenger/P-1/status", PassengerTopics.status("P-1"))
        assertEquals("ride/R-1/state", PassengerTopics.state("R-1"))
        assertEquals("ride/R-1/location", PassengerTopics.location("R-1"))
        assertEquals("ride/R-1/chat", PassengerTopics.chat("R-1"))
        assertEquals("ride/R-1/payment", PassengerTopics.payment("R-1"))
        assertEquals("system/health", PassengerTopics.systemHealth())
        assertEquals("ride/R-1/call/request", CallTopics.request("R-1"))
        assertTrue(PassengerTopics.forbidden("driver/D-1/status"))
        assertTrue(PassengerTopics.forbidden("ride/R-1/offer"))
        assertTrue(PassengerTopics.forbidden("ride/R-1/accept"))
        assertTrue(PassengerTopics.forbidden("ride/R-1/decline"))
        val topics = PassengerSubscriptions.all("P-1", "R-1")
        assertTrue(topics.none { PassengerTopics.forbidden(it.first) })
        assertEquals(0, topics.first { it.first.endsWith("/location") }.second)
        assertEquals(1, topics.first { it.first.endsWith("/state") }.second)
        assertEquals(1_000L, ReconnectDelay.millis(0))
        assertEquals(2_000L, ReconnectDelay.millis(1))
        assertEquals(4_000L, ReconnectDelay.millis(2))
        assertEquals(8_000L, ReconnectDelay.millis(3))
        assertEquals(30_000L, ReconnectDelay.millis(5))
    }
}

class MessageDeduperTest {
    @Test
    fun dropsDuplicatesInsideSixtySeconds() {
        var time = 0L
        val deduper = MessageDeduper(now = { time }, windowMs = 60_000)
        assertTrue(deduper.firstTime("a"))
        assertFalse(deduper.firstTime("a"))
        time = 60_001
        assertTrue(deduper.firstTime("a"))
    }
}

class CertPinCheckTest {
    @Test
    fun matchesSha256Pin() {
        val encoded = "cert".toByteArray()
        val pin = Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-256").digest(encoded))
        assertTrue(CertPinCheck().matches(encoded, pin))
        assertFalse(CertPinCheck().matches(encoded, ""))
    }
}

private class FakeMqttGateway : MqttGateway {
    var failTimes = 0
    var connects = 0
    var willTopic = ""
    val subscribed = mutableListOf<String>()
    val published = mutableListOf<String>()
    private val incoming = MutableSharedFlow<MqttMessage>(extraBufferCapacity = 8)

    override suspend fun connect(config: MqttConfig) {
        willTopic = config.willTopic
        connects += 1
        if (connects <= failTimes) error("down")
    }

    override suspend fun disconnect() = Unit

    override suspend fun subscribe(topic: String, qos: Int) {
        subscribed += topic
    }

    override suspend fun unsubscribe(topic: String) = Unit

    override suspend fun publish(topic: String, body: String, qos: Int): Boolean {
        published += topic
        return true
    }

    override fun incoming(): Flow<MqttMessage> = incoming

    override fun setWill(topic: String, body: String) {
        willTopic = topic
    }

    suspend fun emit(message: MqttMessage) {
        incoming.emit(message)
    }
}
