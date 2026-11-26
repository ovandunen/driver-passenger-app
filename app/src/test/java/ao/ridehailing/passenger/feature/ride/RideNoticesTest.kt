package ao.ridehailing.passenger.feature.ride

import ao.ridehailing.passenger.core.model.RidePhase
import ao.ridehailing.passenger.core.mqtt.paymentBody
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
        assertEquals(RidePhase.RATED, paid.snapshot.phase)
        assertFalse(RideNotices.promptsPay(paid.snapshot.phase))
        assertTrue(RideProgress.follows(RidePhase.IN_TRIP, RidePhase.COMPLETED))
        assertTrue(RideProgress.follows(RidePhase.COMPLETED, RidePhase.RATED))
        assertFalse(RideProgress.follows(RidePhase.RATED, RidePhase.COMPLETED))
        assertFalse(RideProgress.follows(RidePhase.IN_TRIP, RidePhase.BOARDING))
    }

    @Test
    fun passengerConfirmMarksTheRidePaid() {
        val notice = RideNotices.parse(paymentBody("R-100", "CASH", 4_500))
        assertEquals("CONFIRMED", notice!!.paymentStatus)
        assertEquals(RidePhase.RATED, notice.snapshot.phase)
        assertFalse(RideNotices.promptsPay(notice.snapshot.phase))
        assertEquals(ConfirmExit.Rate, RideNotices.confirmExit("R-100", notice))
    }

    @Test
    fun driverConfirmationDoesNotReopenPayment() {
        val messages = listOf(
            state("at_destination"),
            state("payment_pending"),
            """{"type":"ride.payment","messageId":"raw","payload":{"rideId":"R-100","method":"CASH","amountAoa":4500}}""",
            """{"type":"ride.payment","messageId":"pay","payload":{"rideId":"R-100","status":"CONFIRMED","method":"CASH","amountAoa":4500}}""",
            state("completed"),
            """{"type":"ride.payment.cash_received","messageId":"cash","payload":{"rideId":"R-100","driverId":"D-1","passengerId":"P-1","fare":"4500.00"}}""",
            state("payment_pending"),
            state("at_destination"),
            """{"type":"ride.payment","messageId":"again","payload":{"rideId":"R-100","method":"CASH","amountAoa":4500}}""",
        )
        var current: RideNotice? = null
        val accepted = mutableListOf<RidePhase>()
        for (json in messages) {
            val notice = RideNotices.parse(json) ?: continue
            if (RideNotices.reopensPay(current, notice)) continue
            val phase = current?.snapshot?.phase
            if (phase != null && !RideProgress.follows(phase, notice.snapshot.phase)) continue
            current = notice
            accepted += notice.snapshot.phase
        }
        assertEquals(
            listOf(
                RidePhase.COMPLETED,
                RidePhase.COMPLETED,
                RidePhase.COMPLETED,
                RidePhase.RATED,
                RidePhase.RATED,
                RidePhase.RATED,
            ),
            accepted,
        )
        assertEquals(RidePhase.RATED, current!!.snapshot.phase)
        assertEquals("CONFIRMED", current.paymentStatus)
        assertEquals(3, accepted.count { RideNotices.promptsPay(it) })
        assertTrue(accepted.drop(3).none { RideNotices.promptsPay(it) })
    }

    private fun state(wire: String) =
        """{"type":"ride.state","messageId":"R-100-$wire","payload":{"rideId":"R-100","state":"$wire","driverId":"D-1"}}"""
}
