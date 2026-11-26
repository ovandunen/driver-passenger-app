package ao.ridehailing.passenger.feature.chat

import androidx.lifecycle.viewModelScope
import ao.ridehailing.passenger.core.architecture.BaseViewModel
import ao.ridehailing.passenger.core.data.ChatMirror
import ao.ridehailing.passenger.core.data.ChatRepository
import ao.ridehailing.passenger.core.data.ImageCompressor
import ao.ridehailing.passenger.core.model.ChatLine
import ao.ridehailing.passenger.core.ride.ChatLimits
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChatUi(
    val lines: List<ChatLine> = emptyList(),
    val enabled: Boolean = true,
    val error: String? = null,
)

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chat: ChatRepository,
    private val compressor: ImageCompressor,
    private val mirror: ChatMirror,
) : BaseViewModel<ChatUi>(ChatUi()) {
    private var rideId: String = ""

    fun open(rideId: String, enabled: Boolean) {
        this.rideId = rideId
        setState(currentState.copy(enabled = enabled))
        viewModelScope.launch { setState(currentState.copy(lines = chat.history(rideId), enabled = enabled)) }
    }

    fun sendText(text: String) {
        if (!currentState.enabled) return
        val body = text.trim()
        if (body.isEmpty() || body.length > ChatLimits.TEXT) return
        viewModelScope.launch { push(body, null) }
    }

    fun sendQuick(text: String) {
        sendText(text)
    }

    fun sendImage(bytes: ByteArray) {
        if (!currentState.enabled) return
        val shrunk = compressor.underLimit(bytes)
        viewModelScope.launch { push("", "local://${shrunk.size}") }
    }

    fun onIncoming(line: ChatLine) {
        setState(currentState.copy(lines = currentState.lines + line))
    }

    private suspend fun push(text: String, image: String?) {
        val result = chat.send(rideId, text, image)
        if (result is ao.ridehailing.passenger.core.network.NetworkResult.Success) mirror.add(result.value)
        setState(currentState.copy(lines = chat.history(rideId)))
    }
}
