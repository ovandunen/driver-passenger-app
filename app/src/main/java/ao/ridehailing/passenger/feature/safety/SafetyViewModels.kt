package ao.ridehailing.passenger.feature.safety

import androidx.lifecycle.viewModelScope
import ao.ridehailing.passenger.core.architecture.BaseViewModel
import ao.ridehailing.passenger.core.copy.Copy
import ao.ridehailing.passenger.core.data.SafetyRepository
import ao.ridehailing.passenger.core.network.NetworkResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SosUi(
    val link: String? = null,
    val revealed: Boolean = false,
    val silentSent: Boolean = false,
)

@HiltViewModel
class SosViewModel @Inject constructor(
    private val safety: SafetyRepository,
) : BaseViewModel<SosUi>(SosUi()) {

    fun share(rideId: String, silent: Boolean) {
        viewModelScope.launch {
            when (val result = safety.share(rideId, silent)) {
                is NetworkResult.Success -> setState(
                    currentState.copy(link = result.value, revealed = !silent, silentSent = silent),
                )
                is NetworkResult.Failure -> Unit
            }
        }
    }

    fun onTripStarted(rideId: String, autoShare: Boolean) {
        if (!autoShare) return
        share(rideId, silent = true)
    }
}

data class ReportUi(
    val blocked: Boolean = false,
    val sent: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class ReportDriverViewModel @Inject constructor(
    private val safety: SafetyRepository,
) : BaseViewModel<ReportUi>(ReportUi()) {

    fun block(driverId: String) {
        viewModelScope.launch {
            safety.block(driverId)
            setState(currentState.copy(blocked = true))
        }
    }

    fun unblock(driverId: String) {
        viewModelScope.launch {
            safety.unblock(driverId)
            setState(currentState.copy(blocked = false))
        }
    }

    fun submit(rideId: String, driverId: String, category: String, description: String) {
        if (!Copy.reportCategories.contains(category) || description.length > 1000) {
            setState(currentState.copy(error = "invalid"))
            return
        }
        viewModelScope.launch {
            when (safety.report(rideId, driverId, category, description)) {
                is NetworkResult.Success -> setState(currentState.copy(sent = true, error = null))
                is NetworkResult.Failure -> setState(currentState.copy(error = "fail"))
            }
        }
    }
}
