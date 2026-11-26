package ao.ridehailing.passenger.core.data

import ao.ridehailing.passenger.core.model.HomeSeed
import ao.ridehailing.passenger.core.model.Place
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockHome @Inject constructor(private val world: FakeWorld) : HomeRepository {
    override suspend fun load(): HomeSeed = HomeSeed(
        name = world.profile.name,
        saved = world.profile.saved,
        recent = listOf(PilotData.aeroporto, PilotData.talatona),
        pastLabel = "${world.trips.first().day} · ${world.trips.first().summary}",
    )

    override suspend fun search(query: String): List<Place> {
        val all = listOf(PilotData.aeroporto, PilotData.talatona, PilotData.casa, PilotData.trabalho)
        if (query.isBlank()) return all
        return all.filter { it.label.contains(query, ignoreCase = true) }
    }

    override fun pickup(): Place = PilotData.luanda
}
