package ao.ridehailing.passenger.feature.ride

import ao.ridehailing.passenger.core.copy.Copy
import ao.ridehailing.passenger.core.data.Clock
import ao.ridehailing.passenger.core.data.FakeWorld
import ao.ridehailing.passenger.core.data.MockRides
import ao.ridehailing.passenger.core.data.PilotData
import ao.ridehailing.passenger.core.mqtt.RideHail
import ao.ridehailing.passenger.core.data.TripDraft
import ao.ridehailing.passenger.core.model.DriverCard
import ao.ridehailing.passenger.core.model.RidePhase
import ao.ridehailing.passenger.vmTest
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class RideRequestViewModelTest {
    @Test
    fun showsFareEstimate() = vmTest {
        val model = readyRide()
        model.prepare()
        advanceUntilIdle()
        assertTrue(model.state.value.quoteLabel.contains("Kz"))
        assertTrue(model.state.value.etaLabel.contains("min"))
    }

    @Test
    fun selectsPaymentMethod() = vmTest {
        val model = readyRide()
        model.selectMethod("CARD")
        assertEquals("CARD", model.state.value.method)
    }

    @Test
    fun requestSuccessSearches() = vmTest {
        val model = readyRide()
        model.request()
        advanceUntilIdle()
        assertEquals(RidePhase.REQUESTED, model.state.value.phase)
        assertTrue(model.state.value.searching)
        assertTrue(model.state.value.cancelVisible)
    }

    @Test
    fun requestFailureWhenNoDrivers() = vmTest {
        val world = FakeWorld()
        val draft = TripDraft().also { it.destination = PilotData.talatona }
        val model = RideRequestViewModel(MockRides(world), draft, Clock { 1_000_000L }, object : RideHail {
            override suspend fun announced(snapshot: ao.ridehailing.passenger.core.model.RideSnapshot) = false
        }, quietSync())
        model.request()
        advanceUntilIdle()
        assertEquals(Copy.NoDrivers, model.state.value.error)
    }

    @Test
    fun cancelWhileRequestedIsFree() = vmTest {
        val model = readyRide()
        model.request()
        advanceUntilIdle()
        model.cancel()
        advanceUntilIdle()
        assertEquals(RidePhase.CANCELLED, model.state.value.phase)
        assertEquals(0L, model.state.value.feeKz)
    }

    @Test
    fun cancelBeforeArrivalNotifiesTheDriver() = vmTest {
        val cancelled = mutableListOf<String>()
        val world = FakeWorld()
        val draft = TripDraft().also { it.destination = PilotData.talatona }
        val model = RideRequestViewModel(MockRides(world), draft, Clock { 1_000_000L }, object : RideHail {
            override suspend fun announced(snapshot: ao.ridehailing.passenger.core.model.RideSnapshot) = true
            override suspend fun cancelled(rideId: String) {
                cancelled += rideId
            }
        }, quietSync())
        model.request()
        advanceUntilIdle()
        val id = model.state.value.rideId!!
        model.apply(sample(world).copy(id = id, phase = RidePhase.EN_ROUTE))
        model.cancel()
        advanceUntilIdle()
        assertEquals(RidePhase.CANCELLED, model.state.value.phase)
        assertEquals(listOf(id), cancelled)
    }

    @Test
    fun cancelAfterMatchIsFree() = vmTest {
        val harness = rideHarness()
        harness.model.request()
        advanceUntilIdle()
        val matched = sample(harness.world).copy(
            id = harness.model.state.value.rideId!!,
            phase = RidePhase.MATCHED,
            driver = PilotData.driver(),
        )
        harness.world.ride = matched
        harness.model.apply(matched)
        harness.model.cancel()
        advanceUntilIdle()
        assertEquals(0L, harness.model.state.value.feeKz)
        assertEquals(RidePhase.CANCELLED, harness.model.state.value.phase)
    }

    @Test
    fun cancelAfterBoardingWindowChargesNoShow() = vmTest {
        var now = 1_000_000L
        val harness = rideHarness(Clock { now })
        harness.model.request()
        advanceUntilIdle()
        val arrived = sample(harness.world).copy(
            id = harness.model.state.value.rideId!!,
            phase = RidePhase.ARRIVED,
            arrivedAtMs = now - 6 * 60 * 1000,
        )
        harness.world.ride = arrived
        harness.model.apply(arrived)
        harness.model.cancel()
        advanceUntilIdle()
        assertEquals(1_000L, harness.model.state.value.feeKz)
    }

    @Test
    fun cancelHiddenDuringTrip() = vmTest {
        val harness = rideHarness()
        harness.model.request()
        advanceUntilIdle()
        val trip = sample(harness.world).copy(id = harness.model.state.value.rideId!!, phase = RidePhase.IN_TRIP)
        harness.world.ride = trip
        harness.model.apply(trip)
        assertFalse(harness.model.state.value.cancelVisible)
        harness.model.cancel()
        advanceUntilIdle()
        assertEquals(RidePhase.IN_TRIP, harness.world.ride?.phase)
    }

    @Test
    fun rideProceedsWhenDriverIsNotValidated() = vmTest {
        val harness = rideHarness()
        harness.model.request()
        advanceUntilIdle()
        val id = harness.model.state.value.rideId!!
        val driver = DriverCard(
            id = "D-OPEN",
            name = "Motorista",
            rating = 0.0,
            make = "",
            model = "",
            color = "",
            plate = "",
            maskedPhone = "",
            nif = null,
        )
        assertFalse(driverIdentified(driver))
        for (phase in listOf(RidePhase.EN_ROUTE, RidePhase.ARRIVED, RidePhase.IN_TRIP)) {
            harness.model.apply(sample(harness.world).copy(id = id, phase = phase, driver = driver))
            assertEquals(phase, harness.model.state.value.phase)
        }
        assertEquals(id, harness.model.state.value.rideId)
    }

    @Test
    fun confirmedRideDoesNotReturnWhenANewDestinationIsChosen() = vmTest {
        val sync = quietSync()
        val draft = TripDraft().also { it.destination = PilotData.talatona }
        val model = RideRequestViewModel(MockRides(FakeWorld()), draft, Clock { 1_000_000L }, RideHail.None, sync)
        model.request()
        advanceUntilIdle()
        val paidRide = model.state.value.rideId!!
        model.apply(sample(FakeWorld()).copy(id = paidRide, phase = RidePhase.COMPLETED))
        assertEquals(RidePhase.COMPLETED, model.state.value.phase)
        sync.passengerConfirmed(paidRide)
        advanceUntilIdle()
        assertEquals(RidePhase.IDLE, model.state.value.phase)
        assertEquals(null, model.state.value.rideId)
        draft.destination = PilotData.aeroporto
        draft.armRequest = true
        model.prepare()
        advanceUntilIdle()
        assertEquals(RidePhase.REQUESTED, model.state.value.phase)
        assertTrue(model.state.value.rideId != paidRide)
        val nextRide = model.state.value.rideId
        model.apply(sample(FakeWorld()).copy(id = paidRide, phase = RidePhase.COMPLETED))
        assertEquals(RidePhase.REQUESTED, model.state.value.phase)
        assertEquals(nextRide, model.state.value.rideId)
    }

}

private fun readyRide(): RideRequestViewModel = rideHarness().model

private fun rideHarness(clock: Clock = Clock { 1_000_000L }): RideHarness {
    val world = FakeWorld()
    val draft = TripDraft().also { it.destination = PilotData.talatona }
    return RideHarness(world, RideRequestViewModel(MockRides(world), draft, clock, RideHail.None, quietSync()))
}

private fun quietSync() = RideSync(
    ao.ridehailing.passenger.core.mqtt.MqttMessageBus(),
    kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob()),
)

private class RideHarness(val world: FakeWorld, val model: RideRequestViewModel)

class DriverAssignedViewModelTest {
    @Test
    fun showsDriverAndCancel() = vmTest {
        val world = FakeWorld()
        val model = DriverAssignedViewModel(MockRides(world), Clock { 1_000 })
        val ride = sample(world).copy(phase = RidePhase.MATCHED, driver = PilotData.driver(), etaMin = 4)
        world.ride = ride
        model.show(ride)
        assertEquals("João M.", model.state.value.name)
        assertEquals("4.8 ★", model.state.value.rating)
        assertTrue(model.state.value.vehicle.contains("LD-1234-A"))
        assertEquals("Chega em 4 min", model.state.value.eta)
        assertTrue(model.state.value.cancelVisible)
    }
}

class TrackingViewModelTest {
    @Test
    fun locationEtaAndArrival() = vmTest {
        val model = TrackingViewModel()
        model.onLocation(0.0, 0.0, PilotData.luanda.lat, PilotData.luanda.lng)
        assertFalse(model.state.value.arriving)
        model.onLocation(PilotData.luanda.lat, PilotData.luanda.lng, PilotData.luanda.lat, PilotData.luanda.lng)
        assertTrue(model.state.value.arriving)
        model.onEta(6)
        assertEquals(6, model.state.value.eta)
        model.onPhase(RidePhase.ARRIVED)
        assertTrue(model.state.value.arrived)
    }
}

class DriverArrivedViewModelTest {
    @Test
    fun countdownNoShowAndBoarding() = vmTest {
        val model = DriverArrivedViewModel()
        val arrivedAt = 1_000_000L
        model.onArrived("LD-1234-A", arrivedAt, arrivedAt)
        assertEquals("LD-1234-A", model.state.value.plate)
        assertEquals(300, model.state.value.remainingSec)
        model.tick(arrivedAt, arrivedAt + 60_000)
        assertEquals(240, model.state.value.remainingSec)
        model.onPhase(RidePhase.NO_SHOW)
        assertTrue(model.state.value.noShow)
        model.onPhase(RidePhase.BOARDING)
        assertTrue(model.state.value.boarding)
    }
}

class InTripViewModelTest {
    @Test
    fun hidesCancelAndSharesLink() = vmTest {
        val world = FakeWorld()
        val model = InTripViewModel(MockRides(world))
        val ride = sample(world).copy(phase = RidePhase.IN_TRIP, shareUrl = "https://ride.example.ao/t/R-100")
        model.show(ride)
        assertFalse(model.state.value.cancelVisible)
        model.onEta(9)
        assertEquals(9, model.state.value.eta)
        model.share("R-100")
        advanceUntilIdle()
        assertTrue(model.state.value.shareUrl.contains("ride.example.ao/t/"))
    }
}

private fun sample(world: FakeWorld) = ao.ridehailing.passenger.core.model.RideSnapshot(
    id = "R-100",
    phase = RidePhase.REQUESTED,
    pickup = PilotData.luanda,
    destination = PilotData.talatona,
    fareMinKz = 2500,
    fareMaxKz = 3100,
    etaMin = 12,
    etaMax = 15,
    driver = null,
    arrivedAtMs = null,
    paymentMethod = "CASH",
    paymentToken = null,
    noShowFeeKz = 0,
    driverLat = null,
    driverLng = null,
    shareUrl = null,
)
