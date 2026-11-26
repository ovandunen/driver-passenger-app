package ao.ridehailing.passenger.feature.auth

import ao.ridehailing.passenger.core.data.FakeWorld
import kotlinx.coroutines.ExperimentalCoroutinesApi
import ao.ridehailing.passenger.core.data.MockAuth
import ao.ridehailing.passenger.core.data.MockProfile
import ao.ridehailing.passenger.vmTest
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModelTest {
    @Test
    fun nameIsRequired() = vmTest {
        val world = FakeWorld()
        val model = OnboardingViewModel(MockProfile(world), MockAuth(world))
        model.onName("   ")
        model.submit()
        advanceUntilIdle()
        assertEquals("Nome obrigatório", model.state.value.error)
        assertFalse(model.state.value.done)
    }

    @Test
    fun savesNameWithoutPhoto() = vmTest {
        val world = FakeWorld()
        val model = OnboardingViewModel(MockProfile(world), MockAuth(world))
        model.onName("Ana")
        model.submit()
        advanceUntilIdle()
        assertTrue(model.state.value.done)
        assertEquals("Ana", world.profile.name)
    }
}
