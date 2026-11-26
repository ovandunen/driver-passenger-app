package ao.ridehailing.passenger.core.data

import ao.ridehailing.passenger.core.network.NetworkResult
import ao.ridehailing.passenger.core.ride.ShareLinks
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockSafety @Inject constructor(private val world: FakeWorld) : SafetyRepository {
    override suspend fun share(rideId: String, silent: Boolean): NetworkResult<String> {
        world.lastShareSilent = silent
        if (silent) world.autoShared = true
        return NetworkResult.Success(ShareLinks.forRide(rideId))
    }

    override suspend fun block(driverId: String): NetworkResult<Unit> {
        if (!world.blocked.contains(driverId)) world.blocked += driverId
        return NetworkResult.Success(Unit)
    }

    override suspend fun unblock(driverId: String): NetworkResult<Unit> {
        world.blocked.remove(driverId)
        return NetworkResult.Success(Unit)
    }

    override suspend fun report(
        rideId: String,
        driverId: String,
        category: String,
        description: String,
    ): NetworkResult<Unit> {
        world.reports += "$rideId|$driverId|$category|$description"
        return NetworkResult.Success(Unit)
    }
}
