package ao.ridehailing.passenger.feature.auth

import androidx.lifecycle.viewModelScope
import ao.ridehailing.passenger.core.architecture.BaseViewModel
import ao.ridehailing.passenger.core.copy.Copy
import ao.ridehailing.passenger.core.data.AuthRepository
import ao.ridehailing.passenger.core.data.Clock
import ao.ridehailing.passenger.core.network.NetworkResult
import ao.ridehailing.passenger.core.phone.AngolanPhone
import ao.ridehailing.passenger.core.storage.TokenStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUi(
    val local: String = "",
    val formatted: String = "",
    val error: String? = null,
    val step: String = "phone",
    val code: String = "",
    val resendAt: Long = 0,
    val phone: String? = null,
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val auth: AuthRepository,
    private val tokens: TokenStore,
    private val clock: Clock,
) : BaseViewModel<AuthUi>(AuthUi()) {

    fun onLocalChanged(raw: String) {
        val local = AngolanPhone.localDigits(raw)
        val error = if (local.length > 9) Copy.InvalidPhone else null
        val kept = local.take(9)
        setState(currentState.copy(local = kept, formatted = AngolanPhone.format(kept), error = error, step = "phone"))
    }

    fun sendOtp() {
        val phone = AngolanPhone.e164(currentState.local)
        if (phone == null) {
            setState(currentState.copy(error = Copy.InvalidPhone))
            return
        }
        viewModelScope.launch {
            when (val result = auth.sendOtp(phone)) {
                is NetworkResult.Success -> setState(
                    currentState.copy(step = "otp", phone = phone, error = null, resendAt = clock.now() + 60_000),
                )
                is NetworkResult.Failure -> setState(
                    currentState.copy(
                        error = if (result.code == "NON_ANGOLAN_PHONE_NOT_SUPPORTED") Copy.ForeignPhone else result.message,
                    ),
                )
            }
        }
    }

    fun onCodeChanged(raw: String) {
        val code = raw.filter(Char::isDigit).take(6)
        setState(currentState.copy(code = code))
        if (code.length == 6) verify(code)
    }

    fun resend(now: Long) {
        if (now < currentState.resendAt) {
            setState(currentState.copy(error = "cooldown"))
            return
        }
        sendOtp()
    }

    private fun verify(code: String) {
        val phone = currentState.phone ?: return
        viewModelScope.launch {
            when (val result = auth.verifyOtp(phone, code)) {
                is NetworkResult.Success -> {
                    val session = result.value
                    tokens.save(session.token, session.passengerId, session.expiresAt)
                    val step = if (session.isNew) "onboarding" else "done"
                    setState(currentState.copy(step = step, error = null))
                }
                is NetworkResult.Failure -> setState(currentState.copy(step = "otp", error = result.message))
            }
        }
    }
}
