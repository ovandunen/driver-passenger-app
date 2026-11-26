package ao.ridehailing.passenger.feature.safety

import ao.ridehailing.passenger.core.copy.Copy
import ao.ridehailing.passenger.core.data.FakeWorld
import ao.ridehailing.passenger.core.data.MockChat
import ao.ridehailing.passenger.core.data.MockPay
import ao.ridehailing.passenger.core.data.MockRides
import ao.ridehailing.passenger.core.data.MockSafety
import ao.ridehailing.passenger.core.ride.EmergencyNumbers
import ao.ridehailing.passenger.feature.offline.OfflineRecoveryViewModel
import ao.ridehailing.passenger.vmTest
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class SosViewModelTest {
    @Test
    fun shareSilentAndAutoShare() = vmTest {
        val world = FakeWorld()
        val model = SosViewModel(MockSafety(world))
        model.share("R-100", silent = false)
        advanceUntilIdle()
        assertTrue(model.state.value.revealed)
        assertTrue(model.state.value.link!!.contains("ride.example.ao"))
        model.share("R-100", silent = true)
        advanceUntilIdle()
        assertFalse(model.state.value.revealed)
        assertTrue(model.state.value.silentSent)
        val fresh = SosViewModel(MockSafety(world))
        fresh.onTripStarted("R-100", autoShare = false)
        advanceUntilIdle()
        assertNull(fresh.state.value.link)
        fresh.onTripStarted("R-100", autoShare = true)
        advanceUntilIdle()
        assertTrue(fresh.state.value.silentSent)
        assertEquals("110", EmergencyNumbers.POLICE)
        assertEquals("112", EmergencyNumbers.SERVICES)
    }
}

class ReportDriverViewModelTest {
    @Test
    fun blockUnblockAndReportCategories() = vmTest {
        val world = FakeWorld()
        val model = ReportDriverViewModel(MockSafety(world))
        model.block("D-22")
        advanceUntilIdle()
        assertTrue(world.blocked.contains("D-22"))
        model.unblock("D-22")
        advanceUntilIdle()
        assertFalse(world.blocked.contains("D-22"))
        Copy.reportCategories.forEach { category ->
            model.submit("R-100", "D-22", category, "texto")
            advanceUntilIdle()
        }
        assertEquals(Copy.reportCategories.size, world.reports.size)
        model.submit("R-100", "D-22", "Nope", "texto")
        assertEquals("invalid", model.state.value.error)
        model.submit("R-100", "D-22", Copy.Other, "x".repeat(1001))
        assertEquals("invalid", model.state.value.error)
    }
}

class OfflineRecoveryViewModelTest {
    @Test
    fun reconnectFlushesAndLongOutageShares() = vmTest {
        val world = FakeWorld()
        world.outbox += "queued"
        world.paymentRetries += "req-1"
        world.offline = true
        val model = OfflineRecoveryViewModel(
            MockRides(world),
            MockChat(world, { 1L }),
            MockPay(world),
            MockSafety(world),
        )
        model.onLost(0L)
        assertEquals("Sem rede — a viagem continua, a tentar reconectar...", model.state.value.banner)
        model.tick(4 * 60 * 1000L, "R-100", active = true)
        advanceUntilIdle()
        assertFalse(model.state.value.sosSent)
        model.tick(6 * 60 * 1000L, "R-100", active = true)
        advanceUntilIdle()
        assertTrue(model.state.value.sosSent)
        assertEquals(true, world.lastShareSilent)
        model.onRestored("R-100")
        advanceUntilIdle()
        assertTrue(model.state.value.resynced)
        assertNull(model.state.value.banner)
        assertEquals(1, model.state.value.flushed)
        assertEquals(1, model.state.value.retried)
    }
}

class RateViewModelTest {
    @Test
    fun submitsRatingTipAndFeedback() = vmTest {
        val world = FakeWorld()
        val model = ao.ridehailing.passenger.feature.pay.RateViewModel(MockRides(world))
        model.bind("R-100")
        model.setStars(5)
        model.toggleTag(Copy.SafeDrive)
        model.toggleTag(Copy.SafeDrive)
        model.toggleTag(Copy.CleanCar)
        model.setTip(500)
        model.setFeedback("x".repeat(600))
        assertEquals(500, model.state.value.feedback.length)
        assertTrue(model.state.value.feedbackError)
        model.submit()
        advanceUntilIdle()
        assertTrue(model.state.value.done)
        assertEquals(setOf(Copy.CleanCar), model.state.value.tags)
    }
}
