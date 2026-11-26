package ao.ridehailing.passenger.core.data

import ao.ridehailing.passenger.core.copy.Copy
import ao.ridehailing.passenger.core.model.FareQuote
import ao.ridehailing.passenger.core.model.Place
import ao.ridehailing.passenger.core.model.RidePhase
import ao.ridehailing.passenger.core.model.RideRequest
import ao.ridehailing.passenger.core.model.RideSnapshot
import ao.ridehailing.passenger.core.network.NetworkResult
import ao.ridehailing.passenger.core.ride.CancelPolicy
import ao.ridehailing.passenger.core.ride.ShareLinks
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockRides @Inject constructor(private val world: FakeWorld) : RideRepository {
    override suspend fun estimate(pickup: Place, destination: Place): NetworkResult<FareQuote> =
        NetworkResult.Success(PilotData.quote(pickup, destination))

    override suspend fun request(body: RideRequest): NetworkResult<RideSnapshot> {
        if (world.requestFailureCode == "NO_DRIVERS_AVAILABLE") {
            return NetworkResult.Failure(Copy.NoDrivers, world.requestFailureCode)
        }
        val quote = PilotData.quote(body.pickup, body.destination)
        val ride = RideSnapshot(
            id = "R-100",
            phase = RidePhase.REQUESTED,
            pickup = body.pickup,
            destination = body.destination,
            fareMinKz = quote.minKz,
            fareMaxKz = quote.maxKz,
            etaMin = quote.etaMin,
            etaMax = quote.etaMax,
            driver = null,
            arrivedAtMs = null,
            paymentMethod = body.paymentMethod,
            paymentToken = body.paymentToken,
            noShowFeeKz = 0,
            driverLat = null,
            driverLng = null,
            shareUrl = ShareLinks.forRide("R-100"),
        )
        world.ride = ride
        return NetworkResult.Success(ride)
    }

    override suspend fun cancel(rideId: String, now: Long): NetworkResult<RideSnapshot> {
        val current = world.ride ?: return NetworkResult.Failure("missing")
        if (!CancelPolicy.visible(current.phase)) return NetworkResult.Failure("hidden")
        val fee = CancelPolicy.feeKz(current.phase, current.arrivedAtMs, now)
        val next = current.copy(phase = RidePhase.CANCELLED, noShowFeeKz = fee)
        world.ride = next
        return NetworkResult.Success(next)
    }

    override suspend fun fetch(rideId: String): NetworkResult<RideSnapshot> {
        val ride = world.ride ?: return NetworkResult.Failure("missing")
        return NetworkResult.Success(ride)
    }

    override suspend fun share(rideId: String): NetworkResult<String> =
        NetworkResult.Success(world.ride?.shareUrl ?: ShareLinks.forRide(rideId))

    override suspend fun rate(
        rideId: String,
        stars: Int,
        tags: List<String>,
        tipKz: Long,
        feedback: String,
    ): NetworkResult<Unit> {
        world.ride = world.ride?.copy(phase = RidePhase.RATED)
        return NetworkResult.Success(Unit)
    }

    override suspend fun locations(rideId: String, since: Long): NetworkResult<List<Place>> =
        NetworkResult.Success(listOf(PilotData.luanda.copy(id = "fix", label = since.toString())))
}
