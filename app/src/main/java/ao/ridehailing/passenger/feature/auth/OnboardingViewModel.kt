package ao.ridehailing.passenger.feature.auth

import androidx.lifecycle.viewModelScope
import ao.ridehailing.passenger.core.architecture.BaseViewModel
import ao.ridehailing.passenger.core.data.AuthRepository
import ao.ridehailing.passenger.core.data.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OnboardingUi(val name: String = "", val done: Boolean = false, val error: String? = null)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val profiles: ProfileRepository,
    private val auth: AuthRepository,
) : BaseViewModel<OnboardingUi>(OnboardingUi()) {

    fun onName(name: String) {
        setState(currentState.copy(name = name, error = null))
    }

    fun submit() {
        val name = currentState.name.trim()
        if (name.isEmpty()) {
            setState(currentState.copy(error = "Nome obrigatório"))
            return
        }
        viewModelScope.launch {
            val current = profiles.load()
            profiles.save(current.copy(name = name))
            setState(currentState.copy(done = true))
        }
    }

    fun onPhoto(bytes: ByteArray) {
        viewModelScope.launch { auth.uploadPhoto(bytes) }
    }
}
