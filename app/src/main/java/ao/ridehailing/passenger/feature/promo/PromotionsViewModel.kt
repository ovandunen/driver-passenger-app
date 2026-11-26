package ao.ridehailing.passenger.feature.promo

import androidx.lifecycle.viewModelScope
import ao.ridehailing.passenger.core.architecture.BaseViewModel
import ao.ridehailing.passenger.core.data.PromoRepository
import ao.ridehailing.passenger.core.data.WorkScheduler
import ao.ridehailing.passenger.core.model.PromoGrant
import ao.ridehailing.passenger.core.network.NetworkResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PromoUi(
    val shareText: String = "",
    val grants: List<PromoGrant> = emptyList(),
    val error: String? = null,
)

@HiltViewModel
class PromotionsViewModel @Inject constructor(
    private val promos: PromoRepository,
    private val work: WorkScheduler,
) : BaseViewModel<PromoUi>(PromoUi()) {

    fun load() {
        viewModelScope.launch {
            work.syncReferral()
            val text = promos.invite("Dev Passenger")
            setState(currentState.copy(shareText = text, grants = promos.active(), error = null))
        }
    }

    fun apply(code: String) {
        viewModelScope.launch {
            when (val result = promos.apply(code)) {
                is NetworkResult.Success -> setState(currentState.copy(grants = promos.active(), error = null))
                is NetworkResult.Failure -> setState(currentState.copy(error = result.code.ifBlank { result.message }))
            }
        }
    }
}
