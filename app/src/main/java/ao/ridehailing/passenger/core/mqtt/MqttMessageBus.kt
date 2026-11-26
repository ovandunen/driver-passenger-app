package ao.ridehailing.passenger.core.mqtt

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class MqttMessageBus(
    private val deduper: MessageDeduper = MessageDeduper(),
) {
    private val messages = MutableSharedFlow<MqttMessage>(extraBufferCapacity = 64)
    val stream: SharedFlow<MqttMessage> = messages.asSharedFlow()

    suspend fun emit(message: MqttMessage): Boolean {
        val id = message.messageId.ifEmpty { MessageIds.from(message.body) }
        if (id.isNotEmpty() && !deduper.firstTime(id)) return false
        messages.emit(message.copy(messageId = id))
        return true
    }
}
