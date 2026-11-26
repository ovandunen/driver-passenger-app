package ao.ridehailing.passenger.feature.pay

import androidx.lifecycle.viewModelScope
import ao.ridehailing.passenger.core.architecture.BaseViewModel
import ao.ridehailing.passenger.core.data.PayRepository
import ao.ridehailing.passenger.core.model.SavedMethod
import ao.ridehailing.passenger.core.network.NetworkResult
import ao.ridehailing.passenger.core.payment.MulticaixaLink
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MethodsUi(
    val methods: List<SavedMethod> = emptyList(),
    val link: String? = null,
    val error: String? = null,
)

@HiltViewModel
class PaymentMethodsViewModel @Inject constructor(
    private val pay: PayRepository,
) : BaseViewModel<MethodsUi>(MethodsUi()) {

    fun load() {
        viewModelScope.launch { setState(currentState.copy(methods = pay.methods())) }
    }

    fun addToken(token: String) {
        viewModelScope.launch {
            when (val result = pay.addCard(token)) {
                is NetworkResult.Success -> load()
                is NetworkResult.Failure -> setState(currentState.copy(error = result.message))
            }
        }
    }

    fun remove(id: String) {
        viewModelScope.launch {
            pay.remove(id)
            load()
        }
    }

    fun setDefault(id: String) {
        viewModelScope.launch {
            pay.setDefault(id)
            load()
        }
    }

    fun linkMulticaixa() {
        viewModelScope.launch {
            pay.linkMulticaixa()
            setState(currentState.copy(link = MulticaixaLink.link(), methods = pay.methods()))
        }
    }
}
