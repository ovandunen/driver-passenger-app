package ao.ridehailing.passenger.feature.auth

import ao.ridehailing.passenger.MemoryTokens
import ao.ridehailing.passenger.core.copy.Copy
import ao.ridehailing.passenger.core.data.AuthRepository
import ao.ridehailing.passenger.core.data.Clock
import ao.ridehailing.passenger.core.model.Session
import ao.ridehailing.passenger.core.network.NetworkResult
import ao.ridehailing.passenger.vmTest
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class AuthViewModelTest {
    @Test
    fun sendOtp_acceptsInternationalNumber() = vmTest {
        val auth = ScriptedAuth()
        val tokens = MemoryTokens()
        val model = AuthViewModel(auth, tokens, Clock { 1_000 })
        model.onLocalChanged("+244 923 000 111")
        model.sendOtp()
        advanceUntilIdle()
        assertEquals("+244923000111", model.state.value.phone)
        assertEquals("otp", model.state.value.step)
        assertNull(model.state.value.error)
    }

    @Test
    fun sendOtp_acceptsForeignCountryCode() = vmTest {
        val model = AuthViewModel(ScriptedAuth(), MemoryTokens(), Clock { 1_000 })
        model.onLocalChanged("+351912345678")
        model.sendOtp()
        advanceUntilIdle()
        assertEquals("+351912345678", model.state.value.phone)
        assertEquals("otp", model.state.value.step)
        assertNull(model.state.value.error)
    }

    @Test
    fun sendOtp_rejectsNationalOnlyNumber() = vmTest {
        val model = AuthViewModel(ScriptedAuth(), MemoryTokens(), Clock { 1_000 })
        model.onLocalChanged("923000111")
        model.sendOtp()
        advanceUntilIdle()
        assertEquals(Copy.InvalidPhone, model.state.value.error)
    }

    @Test
    fun sendOtp_rejectsShortNumber() = vmTest {
        val model = AuthViewModel(ScriptedAuth(), MemoryTokens(), Clock { 1_000 })
        model.onLocalChanged("+1234567")
        model.sendOtp()
        advanceUntilIdle()
        assertEquals(Copy.InvalidPhone, model.state.value.error)
    }

    @Test
    fun sendOtp_rejectsEmptyNumber() = vmTest {
        val model = AuthViewModel(ScriptedAuth(), MemoryTokens(), Clock { 1_000 })
        model.onLocalChanged("")
        model.sendOtp()
        advanceUntilIdle()
        assertEquals(Copy.InvalidPhone, model.state.value.error)
    }

    @Test
    fun verifyOtp_successStoresToken() = vmTest {
        val tokens = MemoryTokens()
        val model = AuthViewModel(ScriptedAuth(), tokens, Clock { 1_000 })
        model.onLocalChanged("+244923000111")
        model.sendOtp()
        advanceUntilIdle()
        model.onCodeChanged("1234")
        advanceUntilIdle()
        assertEquals("done", model.state.value.step)
        assertEquals("tok", tokens.token())
    }

    @Test
    fun verifyOtp_failureStaysOnCode() = vmTest {
        val model = AuthViewModel(ScriptedAuth(), MemoryTokens(), Clock { 1_000 })
        model.onLocalChanged("+244923000111")
        model.sendOtp()
        advanceUntilIdle()
        model.onCodeChanged("0000")
        advanceUntilIdle()
        assertEquals("otp", model.state.value.step)
        assertEquals("Código inválido", model.state.value.error)
    }

    @Test
    fun resend_respectsCooldown() = vmTest {
        val auth = ScriptedAuth()
        var now = 10_000L
        val model = AuthViewModel(auth, MemoryTokens(), Clock { now })
        model.onLocalChanged("+244923000111")
        model.sendOtp()
        advanceUntilIdle()
        model.resend(now)
        assertEquals("cooldown", model.state.value.error)
        assertEquals(1, auth.sends)
        now = 80_000L
        model.resend(now)
        advanceUntilIdle()
        assertEquals(2, auth.sends)
    }
}

private class ScriptedAuth : AuthRepository {
    var sends = 0

    override suspend fun sendOtp(phone: String): NetworkResult<Unit> {
        sends += 1
        return NetworkResult.Success(Unit)
    }

    override suspend fun verifyOtp(phone: String, code: String): NetworkResult<Session> {
        if (code != "1234") return NetworkResult.Failure("Código inválido")
        return NetworkResult.Success(Session("tok", "P-1", "2099-01-01T00:00:00Z", false))
    }

    override suspend fun uploadPhoto(bytes: ByteArray): NetworkResult<String> = NetworkResult.Success("url")
}
