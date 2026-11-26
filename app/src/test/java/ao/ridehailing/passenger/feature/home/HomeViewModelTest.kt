package ao.ridehailing.passenger.feature.home

import ao.ridehailing.passenger.core.data.DevFlags
import ao.ridehailing.passenger.core.data.FakeWorld
import ao.ridehailing.passenger.core.data.MockHome
import ao.ridehailing.passenger.core.data.PilotData
import ao.ridehailing.passenger.core.data.TripDraft
import ao.ridehailing.passenger.vmTest
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class HomeViewModelTest {
    @Test
    fun loadsSavedPlaces() = vmTest {
        val model = model()
        advanceUntilIdle()
        assertEquals(listOf("Casa", "Trabalho"), model.state.value.saved.map { it.label })
    }

    @Test
    fun loadsRecentDestinations() = vmTest {
        val model = model()
        advanceUntilIdle()
        assertEquals(listOf("Aeroporto", "Talatona"), model.state.value.recent.map { it.label })
    }

    @Test
    fun pickupDefaultsToCurrentLocation() = vmTest {
        val model = model()
        advanceUntilIdle()
        assertEquals(PilotData.luanda.label, model.state.value.pickup?.label)
    }

    @Test
    fun destinationSelectionIsStored() = vmTest {
        val draft = TripDraft()
        val model = model(draft)
        advanceUntilIdle()
        model.selectSaved("casa")
        assertEquals("Casa", model.state.value.destination?.label)
        assertEquals("casa", draft.destination?.id)
    }

    @Test
    fun enterSelectsAKnownPlace() = vmTest {
        val draft = TripDraft()
        val model = model(draft)
        advanceUntilIdle()
        model.onQuery("Trabalho")
        advanceUntilIdle()
        var opened = false
        model.submit { opened = true }
        advanceUntilIdle()
        assertTrue(opened)
        assertEquals("trabalho", draft.destination?.id)
        assertTrue(draft.armRequest)
    }

    @Test
    fun devBypassShowsSeedPassenger() = vmTest {
        val model = model()
        advanceUntilIdle()
        assertEquals("Dev Passenger", model.state.value.name)
        assertTrue(model.state.value.devBanner)
        assertTrue(model.state.value.pastLabel.contains("Aeroporto"))
    }

    private fun model(draft: TripDraft = TripDraft()) = HomeViewModel(
        MockHome(FakeWorld()),
        object : DevFlags {
            override val bypassLogin = true
            override val passengerId = "P-DEV-001"
            override val passengerName = "Dev Passenger"
        },
        draft,
    )
}
