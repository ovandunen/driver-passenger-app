package ao.ridehailing.passenger.core.data

import ao.ridehailing.passenger.core.model.ChatLine
import ao.ridehailing.passenger.core.model.EmergencyContact
import ao.ridehailing.passenger.core.model.FareQuote
import ao.ridehailing.passenger.core.model.HistoryFilter
import ao.ridehailing.passenger.core.model.HomeSeed
import ao.ridehailing.passenger.core.model.Place
import ao.ridehailing.passenger.core.model.ProfileState
import ao.ridehailing.passenger.core.model.PromoGrant
import ao.ridehailing.passenger.core.model.RideRequest
import ao.ridehailing.passenger.core.model.RideSnapshot
import ao.ridehailing.passenger.core.model.SavedMethod
import ao.ridehailing.passenger.core.model.Session
import ao.ridehailing.passenger.core.model.TripDetail
import ao.ridehailing.passenger.core.network.NetworkResult

interface AuthRepository {
    suspend fun sendOtp(phone: String): NetworkResult<Unit>
    suspend fun verifyOtp(phone: String, code: String): NetworkResult<Session>
    suspend fun uploadPhoto(bytes: ByteArray): NetworkResult<String>
}

interface HomeRepository {
    suspend fun load(): HomeSeed
    suspend fun search(query: String): List<Place>
    fun pickup(): Place
}

interface RideRepository {
    suspend fun estimate(pickup: Place, destination: Place): NetworkResult<FareQuote>
    suspend fun request(body: RideRequest): NetworkResult<RideSnapshot>
    suspend fun cancel(rideId: String, now: Long): NetworkResult<RideSnapshot>
    suspend fun fetch(rideId: String): NetworkResult<RideSnapshot>
    suspend fun share(rideId: String): NetworkResult<String>
    suspend fun rate(rideId: String, stars: Int, tags: List<String>, tipKz: Long, feedback: String): NetworkResult<Unit>
    suspend fun locations(rideId: String, since: Long): NetworkResult<List<Place>>
}

interface PayRepository {
    suspend fun charge(rideId: String, token: String, requestId: String, amountKz: Long = 0): NetworkResult<String>
    suspend fun confirmCash(rideId: String, requestId: String): NetworkResult<String>
    suspend fun methods(): List<SavedMethod>
    suspend fun addCard(token: String): NetworkResult<SavedMethod>
    suspend fun remove(id: String): NetworkResult<Unit>
    suspend fun setDefault(id: String): NetworkResult<Unit>
    suspend fun linkMulticaixa(): NetworkResult<Unit>
    suspend fun retryPending(): Int
}

interface ChatRepository {
    suspend fun history(rideId: String): List<ChatLine>
    suspend fun send(rideId: String, text: String, imageUrl: String?): NetworkResult<ChatLine>
    suspend fun flush(rideId: String): Int
}

interface ProfileRepository {
    suspend fun load(): ProfileState
    suspend fun save(next: ProfileState): ProfileState
}

interface HistoryRepository {
    suspend fun list(filter: HistoryFilter): List<TripDetail>
    suspend fun detail(id: String): TripDetail?
    suspend fun receipt(id: String, invoice: Boolean): ByteArray
}

interface PromoRepository {
    suspend fun invite(name: String): String
    suspend fun apply(code: String): NetworkResult<PromoGrant>
    suspend fun active(): List<PromoGrant>
}

interface SafetyRepository {
    suspend fun share(rideId: String, silent: Boolean): NetworkResult<String>
    suspend fun block(driverId: String): NetworkResult<Unit>
    suspend fun unblock(driverId: String): NetworkResult<Unit>
    suspend fun report(rideId: String, driverId: String, category: String, description: String): NetworkResult<Unit>
}

fun interface Clock {
    fun now(): Long
}

fun interface ImageCompressor {
    fun underLimit(bytes: ByteArray): ByteArray
}

interface Dialer {
    fun dial(number: String)
    fun sms(to: String, body: String)
    fun open(uri: String)
}

interface WorkScheduler {
    fun syncReceipt(rideId: String)
    fun syncReferral()
}

interface ChatMirror {
    suspend fun add(line: ChatLine)
}
