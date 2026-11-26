package ao.ridehailing.passenger.core.data

import ao.ridehailing.passenger.core.model.RidePhase
import ao.ridehailing.passenger.core.model.RideSnapshot
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DevAdvance @Inject constructor(
    private val world: FakeWorld,
) {
    fun next(): RideSnapshot? {
        val ride = world.ride ?: return null
        val phase = when (ride.phase) {
            RidePhase.REQUESTED -> RidePhase.MATCHED
            RidePhase.MATCHED -> RidePhase.EN_ROUTE
            RidePhase.EN_ROUTE -> RidePhase.ARRIVED
            RidePhase.ARRIVED -> RidePhase.IN_TRIP
            RidePhase.IN_TRIP -> RidePhase.COMPLETED
            else -> return ride
        }
        val next = ride.copy(
            phase = phase,
            driver = ride.driver ?: PilotData.driver(),
            arrivedAtMs = if (phase == RidePhase.ARRIVED) System.currentTimeMillis() else ride.arrivedAtMs,
            driverLat = PilotData.luanda.lat,
            driverLng = PilotData.luanda.lng,
        )
        world.ride = next
        return next
    }
}
