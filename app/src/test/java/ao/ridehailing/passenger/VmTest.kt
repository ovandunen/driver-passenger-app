package ao.ridehailing.passenger

import ao.ridehailing.passenger.core.data.ChatMirror
import ao.ridehailing.passenger.core.data.WorkScheduler
import ao.ridehailing.passenger.core.model.ChatLine
import ao.ridehailing.passenger.core.storage.TokenStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

fun vmTest(body: suspend TestScope.() -> Unit) = runTest {
    Dispatchers.setMain(StandardTestDispatcher(testScheduler))
    try {
        body()
    } finally {
        Dispatchers.resetMain()
    }
}

class MemoryTokens : TokenStore {
    private var saved: String? = null
    private var id: String? = null

    override fun save(token: String, passengerId: String, expiresAt: String) {
        saved = token
        id = passengerId
    }

    override fun token(): String? = saved

    override fun passengerId(): String? = id

    override fun clear() {
        saved = null
        id = null
    }
}

class MemoryWork : WorkScheduler {
    val receipts = mutableListOf<String>()
    var referrals = 0

    override fun syncReceipt(rideId: String) {
        receipts += rideId
    }

    override fun syncReferral() {
        referrals += 1
    }
}

class MemoryMirror : ChatMirror {
    val saved = mutableListOf<ChatLine>()

    override suspend fun add(line: ChatLine) {
        saved += line
    }
}
