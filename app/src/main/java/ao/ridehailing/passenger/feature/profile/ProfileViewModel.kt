package ao.ridehailing.passenger.feature.profile

import androidx.lifecycle.viewModelScope
import ao.ridehailing.passenger.core.architecture.BaseViewModel
import ao.ridehailing.passenger.core.data.AuthRepository
import ao.ridehailing.passenger.core.data.ProfileRepository
import ao.ridehailing.passenger.core.model.EmergencyContact
import ao.ridehailing.passenger.core.model.Place
import ao.ridehailing.passenger.core.model.ProfileState
import ao.ridehailing.passenger.core.phone.AngolanPhone
import ao.ridehailing.passenger.core.storage.TokenStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUi(
    val profile: ProfileState? = null,
    val loggedOut: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val profiles: ProfileRepository,
    private val tokens: TokenStore,
    private val auth: AuthRepository,
) : BaseViewModel<ProfileUi>(ProfileUi()) {

    fun load() {
        viewModelScope.launch { setState(currentState.copy(profile = profiles.load())) }
    }

    fun update(name: String? = null, nif: String? = null, clearNif: Boolean = false, autoShare: Boolean? = null) {
        val current = currentState.profile ?: return
        val nextNif = when {
            clearNif -> null
            nif == null -> current.nif
            nif.isBlank() -> null
            else -> nif.trim()
        }
        val next = current.copy(
            name = name?.trim() ?: current.name,
            nif = nextNif,
            autoShare = autoShare ?: current.autoShare,
        )
        viewModelScope.launch { setState(currentState.copy(profile = profiles.save(next), error = null)) }
    }

    fun logout() {
        tokens.clear()
        setState(currentState.copy(loggedOut = true, profile = null))
    }

    fun changePlace(place: Place?, removeId: String?) {
        val current = currentState.profile ?: return
        val saved = current.saved.toMutableList()
        if (removeId != null) saved.removeAll { it.id == removeId }
        if (place != null && saved.none { it.id == place.id } && saved.size < 5) saved += place
        viewModelScope.launch { setState(currentState.copy(profile = profiles.save(current.copy(saved = saved)))) }
    }

    fun changeContact(contact: EmergencyContact?, removeId: String?) {
        val current = currentState.profile ?: return
        val book = current.contacts.toMutableList()
        if (removeId != null) book.removeAll { it.id == removeId }
        if (contact != null && book.size < 3 && AngolanPhone.e164(AngolanPhone.localDigits(contact.phone)) != null) {
            book += contact.copy(phone = AngolanPhone.e164(AngolanPhone.localDigits(contact.phone))!!)
        }
        viewModelScope.launch { setState(currentState.copy(profile = profiles.save(current.copy(contacts = book)))) }
    }

    fun savePhoto(bytes: ByteArray) {
        viewModelScope.launch { auth.uploadPhoto(bytes) }
    }
}
