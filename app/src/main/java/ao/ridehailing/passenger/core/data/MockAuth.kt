package ao.ridehailing.passenger.core.data

import ao.ridehailing.passenger.core.copy.Copy
import ao.ridehailing.passenger.core.model.Session
import ao.ridehailing.passenger.core.network.NetworkResult
import ao.ridehailing.passenger.core.phone.PhoneNumber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockAuth @Inject constructor(private val world: FakeWorld) : AuthRepository {
    override suspend fun sendOtp(phone: String): NetworkResult<Unit> {
        if (PhoneNumber.normalize(phone) == null) {
            return NetworkResult.Failure(Copy.InvalidPhone)
        }
        return NetworkResult.Success(Unit)
    }

    override suspend fun verifyOtp(phone: String, code: String): NetworkResult<Session> {
        if (code != world.otpCode) return NetworkResult.Failure("Código inválido")
        val isNew = world.profile.name.isBlank()
        return NetworkResult.Success(Session("access-token", world.profile.id, "2099-01-01T00:00:00Z", isNew))
    }

    override suspend fun uploadPhoto(bytes: ByteArray): NetworkResult<String> = NetworkResult.Success("https://cdn.example.ao/p.jpg")
}
