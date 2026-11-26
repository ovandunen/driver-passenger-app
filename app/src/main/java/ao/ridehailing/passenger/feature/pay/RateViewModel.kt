package ao.ridehailing.passenger.feature.pay

import androidx.lifecycle.viewModelScope
import ao.ridehailing.passenger.core.architecture.BaseViewModel
import ao.ridehailing.passenger.core.data.RideRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RateUi(
    val stars: Int = 0,
    val tags: Set<String> = emptySet(),
    val tipKz: Long = 0,
    val feedback: String = "",
    val done: Boolean = false,
    val feedbackError: Boolean = false,
)

@HiltViewModel
class RateViewModel @Inject constructor(
    private val rides: RideRepository,
) : BaseViewModel<RateUi>(RateUi()) {
    private var rideId: String = ""

    fun bind(rideId: String) {
        this.rideId = rideId
    }

    fun setStars(stars: Int) {
        setState(currentState.copy(stars = stars.coerceIn(1, 5)))
    }

    fun toggleTag(tag: String) {
        val next = currentState.tags.toMutableSet()
        if (!next.add(tag)) next.remove(tag)
        setState(currentState.copy(tags = next))
    }

    fun setTip(kz: Long) {
        setState(currentState.copy(tipKz = kz))
    }

    fun setFeedback(text: String) {
        setState(currentState.copy(feedback = text.take(500), feedbackError = text.length > 500))
    }

    fun submit() {
        if (currentState.stars == 0) return
        viewModelScope.launch {
            rides.rate(rideId, currentState.stars, currentState.tags.toList(), currentState.tipKz, currentState.feedback)
            setState(currentState.copy(done = true))
        }
    }
}
