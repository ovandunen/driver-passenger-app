package ao.ridehailing.passenger.core.data

import ao.ridehailing.passenger.core.copy.Copy
import ao.ridehailing.passenger.core.model.SavedMethod
import ao.ridehailing.passenger.core.network.NetworkResult
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockPay @Inject constructor(private val world: FakeWorld) : PayRepository {
    override suspend fun charge(rideId: String, token: String, requestId: String, amountKz: Long): NetworkResult<String> {
        if (world.offline) {
            world.paymentRetries += requestId
            return NetworkResult.Failure("offline")
        }
        if (world.cardFails) return NetworkResult.Failure(Copy.CardDeclined, "CARD_DECLINED")
        return NetworkResult.Success("CONFIRMED")
    }

    override suspend fun confirmCash(rideId: String, requestId: String): NetworkResult<String> {
        if (world.offline) {
            world.paymentRetries += requestId
            return NetworkResult.Failure("offline")
        }
        return NetworkResult.Success("CONFIRMED")
    }

    override suspend fun methods(): List<SavedMethod> = world.methods.toList()

    override suspend fun addCard(token: String): NetworkResult<SavedMethod> {
        val method = SavedMethod("card-${world.methods.size}", "CARD", "Cartão •••• 4242", token, false, true)
        world.methods += method
        return NetworkResult.Success(method)
    }

    override suspend fun remove(id: String): NetworkResult<Unit> {
        world.methods.removeAll { it.id == id }
        return NetworkResult.Success(Unit)
    }

    override suspend fun setDefault(id: String): NetworkResult<Unit> {
        val next = world.methods.map { it.copy(defaultMethod = it.id == id) }
        world.methods.clear()
        world.methods += next
        return NetworkResult.Success(Unit)
    }

    override suspend fun linkMulticaixa(): NetworkResult<Unit> {
        val next = world.methods.map {
            if (it.type == "MULTICAIXA") it.copy(linked = true) else it
        }
        world.methods.clear()
        world.methods += next
        return NetworkResult.Success(Unit)
    }

    override suspend fun retryPending(): Int {
        val count = world.paymentRetries.size
        world.paymentRetries.clear()
        return count
    }
}
