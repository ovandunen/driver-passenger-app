package ao.ridehailing.passenger.core.data

import ao.ridehailing.passenger.core.model.ChatLine
import ao.ridehailing.passenger.core.mqtt.MqttConnectionManager
import ao.ridehailing.passenger.core.mqtt.MqttQos
import ao.ridehailing.passenger.core.mqtt.PassengerTopics
import ao.ridehailing.passenger.core.network.NetworkResult
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MqttChat @Inject constructor(
    private val local: MockChat,
    private val mqtt: MqttConnectionManager,
) : ChatRepository {
    override suspend fun history(rideId: String): List<ChatLine> = local.history(rideId)

    override suspend fun send(rideId: String, text: String, imageUrl: String?): NetworkResult<ChatLine> {
        val result = local.send(rideId, text, imageUrl)
        if (result is NetworkResult.Success && rideId.isNotBlank()) {
            val line = result.value
            val kind = if (line.imageUrl != null) "image" else "text"
            val shown = line.text.ifBlank { line.imageUrl.orEmpty() }
            mqtt.publish(
                PassengerTopics.chat(rideId),
                chatBody(line.id, shown, kind, line.sentAt),
                MqttQos.AT_MOST_ONCE,
            )
        }
        return result
    }

    override suspend fun flush(rideId: String): Int = local.flush(rideId)
}

internal fun chatBody(id: String, text: String, kind: String, sentAt: Long): String {
    val safeId = esc(id)
    val safeText = esc(text)
    return """{"type":"chat.message","messageId":"$safeId","payload":{"messageId":"$safeId","senderRole":"passenger","text":"$safeText","kind":"$kind","timestamp":"$sentAt"}}"""
}

private fun esc(value: String) = value.replace("\\", "\\\\").replace("\"", "\\\"")
