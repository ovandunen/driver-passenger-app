package ao.ridehailing.passenger.feature.home

import androidx.lifecycle.ViewModel
import ao.ridehailing.passenger.core.map.MapCar
import ao.ridehailing.passenger.core.mqtt.MqttMessageBus
import ao.ridehailing.passenger.di.AppScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NearbyDrivers @Inject constructor(
    bus: MqttMessageBus,
    @AppScope scope: CoroutineScope,
) {
    private val points = MutableStateFlow<List<MapCar>>(emptyList())
    val drivers: StateFlow<List<MapCar>> = points.asStateFlow()

    init {
        scope.launch {
            bus.stream.collect { message ->
                if (message.topic != "city/luanda/drivers") return@collect
                val car = carOf(message.body) ?: return@collect
                points.value = points.value.filter { it.id != car.id } + car
            }
        }
    }

    private fun carOf(json: String): MapCar? {
        val id = value(json, "driverId") ?: return null
        val lat = value(json, "lat")?.toDoubleOrNull() ?: return null
        val lng = value(json, "lng")?.toDoubleOrNull() ?: return null
        if (id.isBlank()) return null
        return MapCar(id, lat, lng)
    }

    private fun value(json: String, name: String): String? {
        val key = "\"$name\""
        val start = json.indexOf(key)
        if (start < 0) return null
        var index = json.indexOf(':', start + key.length)
        if (index < 0) return null
        index += 1
        while (index < json.length && json[index].isWhitespace()) index += 1
        if (index >= json.length) return null
        if (json[index] == '"') {
            val end = json.indexOf('"', index + 1)
            if (end < 0) return null
            return json.substring(index + 1, end)
        }
        val end = json.indexOfAny(charArrayOf(',', '}'), index)
        if (end < 0) return null
        return json.substring(index, end).trim()
    }
}

@HiltViewModel
class NearbyViewModel @Inject constructor(nearby: NearbyDrivers) : ViewModel() {
    val drivers: StateFlow<List<MapCar>> = nearby.drivers
}
