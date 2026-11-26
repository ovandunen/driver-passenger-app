package ao.ridehailing.passenger.feature.profile

import ao.ridehailing.passenger.MemoryTokens
import ao.ridehailing.passenger.MemoryWork
import ao.ridehailing.passenger.core.data.FakeWorld
import ao.ridehailing.passenger.core.data.MockAuth
import ao.ridehailing.passenger.core.data.MockProfile
import ao.ridehailing.passenger.core.data.MockPromo
import ao.ridehailing.passenger.core.data.PilotData
import ao.ridehailing.passenger.core.model.EmergencyContact
import ao.ridehailing.passenger.core.ride.ReferralTerms
import ao.ridehailing.passenger.feature.promo.PromotionsViewModel
import ao.ridehailing.passenger.vmTest
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ProfileViewModelTest {
    @Test
    fun editsNameNifAndAutoShare() = vmTest {
        val model = profile()
        model.load()
        advanceUntilIdle()
        model.update(name = "Ana")
        advanceUntilIdle()
        model.update(nif = "5412345678")
        advanceUntilIdle()
        model.update(autoShare = true)
        advanceUntilIdle()
        assertEquals("Ana", model.state.value.profile?.name)
        assertEquals("5412345678", model.state.value.profile?.nif)
        assertTrue(model.state.value.profile?.autoShare == true)
    }

    @Test
    fun savedPlacesCrud() = vmTest {
        val model = profile()
        model.load()
        advanceUntilIdle()
        model.changePlace(PilotData.aeroporto, null)
        advanceUntilIdle()
        assertTrue(model.state.value.profile!!.saved.any { it.id == "aeroporto" })
        model.changePlace(null, "aeroporto")
        advanceUntilIdle()
        assertTrue(model.state.value.profile!!.saved.none { it.id == "aeroporto" })
    }

    @Test
    fun emergencyContactsCrud() = vmTest {
        val model = profile()
        model.load()
        advanceUntilIdle()
        model.changeContact(EmergencyContact("c1", "Mãe", "923111222"), null)
        advanceUntilIdle()
        assertEquals("+244923111222", model.state.value.profile!!.contacts.first().phone)
        model.changeContact(null, "c1")
        advanceUntilIdle()
        assertTrue(model.state.value.profile!!.contacts.isEmpty())
    }

    @Test
    fun logoutClearsToken() = vmTest {
        val tokens = MemoryTokens()
        tokens.save("tok", "P-1", "2099")
        val world = FakeWorld()
        val model = ProfileViewModel(MockProfile(world), tokens, MockAuth(world))
        model.load()
        advanceUntilIdle()
        model.logout()
        assertTrue(model.state.value.loggedOut)
        assertNull(tokens.token())
    }

    private fun profile(): ProfileViewModel {
        val world = FakeWorld()
        return ProfileViewModel(MockProfile(world), MemoryTokens(), MockAuth(world))
    }
}

class PromotionsViewModelTest {
    @Test
    fun inviteAndPromoCodes() = vmTest {
        val world = FakeWorld()
        val work = MemoryWork()
        val model = PromotionsViewModel(MockPromo(world), work)
        model.load()
        advanceUntilIdle()
        assertTrue(model.state.value.shareText.contains("OLA-ABC123"))
        assertTrue(model.state.value.shareText.contains("Kz 500"))
        assertEquals(1, work.referrals)
        model.apply("OLA-OK")
        advanceUntilIdle()
        assertEquals(ReferralTerms.CREDIT_KZ, model.state.value.grants.first().remainingKz)
        assertEquals(ReferralTerms.EXPIRE_DAYS, model.state.value.grants.first().expiresInDays)
        model.apply("NOPE")
        advanceUntilIdle()
        assertEquals("INVALID", model.state.value.error)
        model.apply("EXPIRADO")
        advanceUntilIdle()
        assertEquals("EXPIRED", model.state.value.error)
    }
}
