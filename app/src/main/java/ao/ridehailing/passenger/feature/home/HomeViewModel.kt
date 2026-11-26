package ao.ridehailing.passenger.feature.home

import androidx.lifecycle.viewModelScope
import ao.ridehailing.passenger.BuildConfig
import ao.ridehailing.passenger.core.architecture.BaseViewModel
import ao.ridehailing.passenger.phase1.AddressGeocode
import ao.ridehailing.passenger.core.data.DevFlags
import ao.ridehailing.passenger.core.data.HomeRepository
import ao.ridehailing.passenger.core.data.TripDraft
import ao.ridehailing.passenger.core.model.Place
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import javax.inject.Inject

data class HomeUi(
    val name: String = "",
    val devBanner: Boolean = false,
    val saved: List<Place> = emptyList(),
    val recent: List<Place> = emptyList(),
    val pastLabel: String = "",
    val pickup: Place? = null,
    val query: String = "",
    val suggestions: List<Place> = emptyList(),
    val destination: Place? = null,
    val hint: String = "",
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val home: HomeRepository,
    private val flags: DevFlags,
    private val draft: TripDraft,
) : BaseViewModel<HomeUi>(HomeUi()) {

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            val seed = home.load()
            val pickup = draft.pickup
            setState(
                currentState.copy(
                    name = seed.name,
                    devBanner = flags.bypassLogin,
                    saved = seed.saved,
                    recent = seed.recent,
                    pastLabel = seed.pastLabel,
                    pickup = pickup,
                ),
            )
        }
    }

    fun onQuery(text: String) {
        setState(currentState.copy(query = text, hint = ""))
        viewModelScope.launch {
            setState(currentState.copy(suggestions = home.search(needle(text))))
        }
    }

    fun submit(onChosen: () -> Unit) {
        val query = currentState.query.trim()
        val ready = currentState.suggestions.firstOrNull()
        if (ready != null) {
            selectPlace(ready)
            onChosen()
            return
        }
        if (query.length < 2) {
            setState(currentState.copy(hint = "Escreva um local e prima Ir"))
            return
        }
        viewModelScope.launch {
            val local = home.search(needle(query)).firstOrNull()
            if (local != null) {
                selectPlace(local)
                onChosen()
                return@launch
            }
            setState(currentState.copy(hint = "A procurar \"$query\"…"))
            val found = withContext(Dispatchers.IO) { geocode(query) }
            if (found == null) {
                setState(currentState.copy(hint = "Sem resultados para \"$query\""))
            } else {
                selectPlace(found)
                onChosen()
            }
        }
    }

    fun selectPlace(place: Place) {
        draft.destination = place
        draft.armRequest = true
        setState(currentState.copy(destination = place, query = place.label, suggestions = emptyList(), hint = ""))
    }

    fun selectSaved(id: String) {
        val place = currentState.saved.find { it.id == id } ?: return
        selectPlace(place)
    }

    private fun needle(query: String): String = when (query.trim().lowercase()) {
        "work" -> "trabalho"
        "home" -> "casa"
        "airport" -> "aeroporto"
        else -> query
    }

    private fun geocode(query: String): Place? {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val root = BuildConfig.BACKEND_BASE_URL.trimEnd('/')
        val connection = (URL("$root/places?q=$encoded").openConnection() as HttpURLConnection).apply {
            connectTimeout = 5000
            readTimeout = 5000
            setRequestProperty("Accept", "application/json")
        }
        return try {
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            if (connection.responseCode >= 400) null else AddressGeocode.read(body)
        } catch (_: Exception) {
            null
        } finally {
            connection.disconnect()
        }
    }

    fun movePickup(lat: Double, lng: Double) {
        val next = Place("pickup", "Recolha", lat, lng)
        draft.pickup = next
        setState(currentState.copy(pickup = next))
    }
}
