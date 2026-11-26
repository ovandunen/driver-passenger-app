package ao.ridehailing.passenger.core.data

import ao.ridehailing.passenger.core.model.ChatLine
import ao.ridehailing.passenger.core.network.NetworkResult
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockChat @Inject constructor(
    private val world: FakeWorld,
    private val clock: Clock,
) : ChatRepository {
    override suspend fun history(rideId: String): List<ChatLine> = world.chat.filter { it.rideId == rideId }

    override suspend fun send(rideId: String, text: String, imageUrl: String?): NetworkResult<ChatLine> {
        val line = ChatLine("c-${world.chat.size}", rideId, "PASSENGER", text, imageUrl, clock.now())
        if (world.offline) {
            world.outbox += line.id
            world.chat += line
            return NetworkResult.Failure("queued")
        }
        world.chat += line
        return NetworkResult.Success(line)
    }

    override suspend fun flush(rideId: String): Int {
        val pending = world.outbox.size
        world.outbox.clear()
        world.offline = false
        return pending
    }
}
