package ao.ridehailing.passenger.feature.offline

import androidx.lifecycle.viewModelScope
import ao.ridehailing.passenger.core.architecture.BaseViewModel
import ao.ridehailing.passenger.core.copy.Copy
import ao.ridehailing.passenger.core.data.ChatRepository
import ao.ridehailing.passenger.core.data.PayRepository
import ao.ridehailing.passenger.core.data.RideRepository
import ao.ridehailing.passenger.core.data.SafetyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OfflineUi(
    val banner: String? = null,
    val resynced: Boolean = false,
    val flushed: Int = 0,
    val retried: Int = 0,
    val sosSent: Boolean = false,
)

@HiltViewModel
class OfflineRecoveryViewModel @Inject constructor(
    private val rides: RideRepository,
    private val chat: ChatRepository,
    private val pay: PayRepository,
    private val safety: SafetyRepository,
) : BaseViewModel<OfflineUi>(OfflineUi()) {
    private var lostAt: Long? = null

    fun onLost(now: Long) {
        lostAt = now
        setState(currentState.copy(banner = Copy.Offline, resynced = false))
    }

    fun onRestored(rideId: String) {
        viewModelScope.launch {
            rides.fetch(rideId)
            rides.locations(rideId, lostAt ?: 0L)
            val flushed = chat.flush(rideId)
            val retried = pay.retryPending()
            lostAt = null
            setState(currentState.copy(banner = null, resynced = true, flushed = flushed, retried = retried))
        }
    }

    fun tick(now: Long, rideId: String, active: Boolean) {
        val since = lostAt ?: return
        if (!active || now - since < 5 * 60 * 1000L || currentState.sosSent) return
        viewModelScope.launch {
            safety.share(rideId, silent = true)
            setState(currentState.copy(sosSent = true))
        }
    }
}
