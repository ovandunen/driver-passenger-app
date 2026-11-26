package ao.ridehailing.passenger.feature.ride

import ao.ridehailing.passenger.core.model.RidePhase
import ao.ridehailing.passenger.core.ride.RideProgress
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class RideNoticesTest {
    @Test
    fun followsTheDriverFromHailToPayment() {
        assertEquals(RidePhase.REQUESTED, RideNotices.phaseOf("requested"))
        assertEquals(RidePhase.EN_ROUTE, RideNotices.phaseOf("en_route_to_pickup"))
        assertEquals(RidePhase.ARRIVED, RideNotices.phaseOf("at_pickup"))
        assertEquals(RidePhase.BOARDING, RideNotices.phaseOf("passenger_boarded"))
        assertEquals(RidePhase.IN_TRIP, RideNotices.phaseOf("en_route_to_destination"))
        assertEquals(RidePhase.COMPLETED, RideNotices.phaseOf("at_destination"))
        assertNull(RideNotices.phaseOf("nope"))
        val arrived = RideNotices.parse(
            """{"type":"ride.state","messageId":"R-1-at_pickup","payload":{"rideId":"R-1","state":"at_pickup","timestamp":"2026-11-26T00:00:00Z","driverId":"D-1"}}""",
        )
        assertEquals("R-1", arrived?.snapshot?.id)
        assertEquals(RidePhase.ARRIVED, arrived?.snapshot?.phase)
        assertNull(
            RideNotices.parse(
                """{"type":"ride.state","messageId":"R-1-at_pickup","payload":{"state":"at_pickup","timestamp":"2026-11-26T00:00:00Z","driverId":"D-1"}}""",
            ),
        )
        val notice = RideNotices.parse(
            """{"type":"ride.state","messageId":"m","payload":{"rideId":"R-100","state":"en_route_to_pickup","driverName":"Dev Driver","plate":"LD-0000-XX","pickupAddress":"Largo do Kinaxixi","destinationAddress":"Talatona","fareAoa":4500,"paymentMethod":"CASH","etaMin":12}}""",
        )
        assertEquals("R-100", notice!!.snapshot.id)
        assertEquals(RidePhase.EN_ROUTE, notice.snapshot.phase)
        assertEquals("Largo do Kinaxixi", notice.snapshot.pickup.label)
        assertEquals("Dev Driver", notice.snapshot.driver!!.name)
        val accepted = RideNotices.parse(
            """{"type":"ride.state","messageId":"R-1-accepted","payload":{"rideId":"R-1","state":"accepted","driverId":"D-1","driverName":"Dev Driver","make":"Dev Car","plate":"LD-0000-XX","driverLat":-8.84,"driverLng":13.29,"fareAoa":4500}}""",
        )
        assertEquals(RidePhase.EN_ROUTE, accepted?.snapshot?.phase)
        assertEquals("Dev Driver", accepted?.snapshot?.driver?.name)
        assertEquals("LD-0000-XX", accepted?.snapshot?.driver?.plate)
        assertEquals("Dev Car", accepted?.snapshot?.driver?.make)
        assertEquals(-8.84, accepted!!.snapshot.driverLat!!, 0.0001)
        assertEquals("Dev Car  ·  · LD-0000-XX", keptVehicle("", accepted.snapshot.driver))
        assertEquals("Dev Driver", keptDriverName("Motorista", accepted?.snapshot?.driver))
        val arrival = RideNotices.parse(
            """{"type":"ride.state","messageId":"R-1-at_pickup","payload":{"rideId":"R-1","state":"at_pickup","driverId":"D-1"}}""",
        )
        assertEquals("Dev Driver", keptDriverName("Dev Driver", arrival?.snapshot?.driver))
        assertEquals("Dev Car  ·  · LD-0000-XX", keptVehicle("Dev Car  ·  · LD-0000-XX", arrival?.snapshot?.driver))
        val paid = RideNotices.parse("""{"type":"ride.payment","messageId":"p","payload":{"rideId":"R-100","status":"CONFIRMED","method":"VISA","amountAoa":4500}}""")
        assertEquals("CONFIRMED", paid!!.paymentStatus)
        assertEquals(RidePhase.COMPLETED, paid.snapshot.phase)
        assertTrue(RideProgress.follows(RidePhase.IN_TRIP, RidePhase.COMPLETED))
        assertFalse(RideProgress.follows(RidePhase.IN_TRIP, RidePhase.BOARDING))
    }
}
