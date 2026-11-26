package ao.ridehailing.passenger.feature.ride

import ao.ridehailing.passenger.core.model.RidePhase
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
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
        val notice = RideNotices.parse(
            """{"type":"ride.state","messageId":"m","payload":{"rideId":"R-100","state":"en_route_to_pickup","driverName":"Dev Driver","plate":"LD-0000-XX","pickupAddress":"Largo do Kinaxixi","destinationAddress":"Talatona","fareAoa":4500,"paymentMethod":"CASH","etaMin":12}}""",
        )
        assertEquals("R-100", notice!!.snapshot.id)
        assertEquals(RidePhase.EN_ROUTE, notice.snapshot.phase)
        assertEquals("Largo do Kinaxixi", notice.snapshot.pickup.label)
        assertEquals("Dev Driver", notice.snapshot.driver!!.name)
        val paid = RideNotices.parse("""{"type":"ride.payment","messageId":"p","payload":{"rideId":"R-100","status":"CONFIRMED","method":"VISA","amountAoa":4500}}""")
        assertEquals("CONFIRMED", paid!!.paymentStatus)
        assertEquals(RidePhase.COMPLETED, paid.snapshot.phase)
    }
}
