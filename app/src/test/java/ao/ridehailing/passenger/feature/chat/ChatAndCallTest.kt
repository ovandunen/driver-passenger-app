package ao.ridehailing.passenger.feature.chat

import ao.ridehailing.passenger.MemoryMirror
import ao.ridehailing.passenger.core.data.FakeWorld
import ao.ridehailing.passenger.core.data.MockChat
import ao.ridehailing.passenger.core.data.chatBody
import ao.ridehailing.passenger.core.model.ChatLine
import ao.ridehailing.passenger.core.model.RidePhase
import ao.ridehailing.passenger.core.mqtt.MqttConfig
import ao.ridehailing.passenger.core.mqtt.MqttConnectionManager
import ao.ridehailing.passenger.core.mqtt.MqttGateway
import ao.ridehailing.passenger.core.mqtt.MqttMessage
import ao.ridehailing.passenger.core.mqtt.MqttMessageBus
import ao.ridehailing.passenger.core.payment.ByteShrinker
import ao.ridehailing.passenger.core.ride.CallLimits
import ao.ridehailing.passenger.feature.call.CallViewModel
import ao.ridehailing.passenger.vmTest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ChatViewModelTest {
    @Test
    fun chatBodyNamesThePassenger() {
        val body = chatBody("m-1", "Olá", "text", 10L)
        assertTrue(body.contains("\"type\":\"chat.message\""))
        assertTrue(body.contains("\"senderRole\":\"passenger\""))
        assertTrue(body.contains("\"text\":\"Olá\""))
    }

    @Test
    fun sendsTextQuickMessageAndImage() = vmTest {
        val world = FakeWorld()
        val mirror = MemoryMirror()
        val model = ChatViewModel(MockChat(world, { 10L }), ByteShrinker(), mirror)
        model.open("R-100", true)
        advanceUntilIdle()
        model.sendText("Olá")
        advanceUntilIdle()
        model.sendQuick("Onde está?")
        advanceUntilIdle()
        model.sendImage(ByteArray(200 * 1024))
        advanceUntilIdle()
        assertEquals(listOf("Olá", "Onde está?", ""), model.state.value.lines.map { it.text })
        assertTrue(model.state.value.lines.last().imageUrl!!.contains("102400"))
        assertEquals(3, mirror.saved.size)
    }

    @Test
    fun receivesAndDisablesAfterCompletion() = vmTest {
        val model = ChatViewModel(MockChat(FakeWorld(), { 10L }), ByteShrinker(), MemoryMirror())
        model.open("R-100", true)
        model.onIncoming(ChatLine("d1", "R-100", "DRIVER", "Estou a chegar", null, 11L))
        assertEquals("Estou a chegar", model.state.value.lines.last().text)
        model.open("R-100", false)
        advanceUntilIdle()
        model.sendText("tarde")
        advanceUntilIdle()
        assertTrue(model.state.value.lines.none { it.text == "tarde" })
        assertFalse(model.state.value.enabled)
    }

    @Test
    fun rejectsTextOverLimit() = vmTest {
        val model = ChatViewModel(MockChat(FakeWorld(), { 10L }), ByteShrinker(), MemoryMirror())
        model.open("R-100", true)
        advanceUntilIdle()
        model.sendText("a".repeat(501))
        advanceUntilIdle()
        assertTrue(model.state.value.lines.isEmpty())
    }
}

class CallViewModelTest {
    @Test
    fun requestsParsesControlsAndCapsAtThirtyMinutes() = vmTest {
        val gateway = RecordingGateway()
        val mqtt = MqttConnectionManager(gateway, MqttMessageBus(), backgroundScope)
        val model = CallViewModel(mqtt)
        model.start("R-100", RidePhase.MATCHED, 0L)
        advanceUntilIdle()
        assertEquals(CallLimits.status(RidePhase.MATCHED), model.state.value.status)
        assertTrue(gateway.topics.last().endsWith("/call/request"))
        model.start("R-100", RidePhase.ARRIVED, 0L)
        assertEquals(CallLimits.status(RidePhase.ARRIVED), model.state.value.status)
        model.start("R-100", RidePhase.IN_TRIP, 0L)
        assertEquals(CallLimits.status(RidePhase.IN_TRIP), model.state.value.status)
        model.onResponse("""{"callId":"c1","signallingUrl":"wss://api.example.ao/v1/calls/c1/signal","proxyNumber":"+244900000000"}""")
        assertEquals("c1", model.state.value.callId)
        assertTrue(model.state.value.connected)
        model.mute()
        model.speaker()
        assertTrue(model.state.value.muted)
        assertTrue(model.state.value.speaker)
        model.tick(30L * 60 * 1000)
        assertTrue(model.state.value.ended)
        assertFalse(model.state.value.connected)
    }
}

private class RecordingGateway : MqttGateway {
    val topics = mutableListOf<String>()

    override suspend fun connect(config: MqttConfig) = Unit

    override suspend fun disconnect() = Unit

    override suspend fun subscribe(topic: String, qos: Int) = Unit

    override suspend fun unsubscribe(topic: String) = Unit

    override suspend fun publish(topic: String, body: String, qos: Int): Boolean {
        topics += topic
        return true
    }

    override fun incoming(): Flow<MqttMessage> = emptyFlow()

    override fun setWill(topic: String, body: String) = Unit
}
