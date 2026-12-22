package ao.ridehailing.passenger.core.data

import ao.ridehailing.passenger.BuildConfig
import ao.ridehailing.passenger.core.copy.Copy
import ao.ridehailing.passenger.core.model.FareQuote
import ao.ridehailing.passenger.core.model.HistoryFilter
import ao.ridehailing.passenger.core.model.HomeSeed
import ao.ridehailing.passenger.core.model.Place
import ao.ridehailing.passenger.core.model.ProfileState
import ao.ridehailing.passenger.core.model.RidePhase
import ao.ridehailing.passenger.core.model.RideRequest
import ao.ridehailing.passenger.core.model.RideSnapshot
import ao.ridehailing.passenger.core.model.SavedMethod
import ao.ridehailing.passenger.core.model.Session
import ao.ridehailing.passenger.core.model.TripDetail
import ao.ridehailing.passenger.core.network.AmountBody
import ao.ridehailing.passenger.core.network.CardPayRequest
import ao.ridehailing.passenger.core.network.NameRequest
import ao.ridehailing.passenger.core.network.NetworkResult
import ao.ridehailing.passenger.core.network.PassengerApi
import ao.ridehailing.passenger.core.network.RateRequest
import ao.ridehailing.passenger.core.network.SendOtpRequest
import ao.ridehailing.passenger.core.network.VerifyOtpRequest
import ao.ridehailing.passenger.core.ride.CancelPolicy
import ao.ridehailing.passenger.core.storage.TokenStore
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RemoteAuth @Inject constructor(private val api: PassengerApi) : AuthRepository {
    override suspend fun sendOtp(phone: String): NetworkResult<Unit> = try {
        val response = api.sendOtp(SendOtpRequest(phone))
        if (!response.otpSent) NetworkResult.Failure(Copy.InvalidPhone) else NetworkResult.Success(Unit)
    } catch (_: Exception) {
        NetworkResult.Failure("Não foi possível contactar o servidor.")
    }

    override suspend fun verifyOtp(phone: String, code: String): NetworkResult<Session> = try {
        val body = api.verifyOtp(VerifyOtpRequest(phone, code))
        val token = body.token ?: body.accessToken.orEmpty()
        if (token.isBlank() || body.passengerId.isBlank()) {
            NetworkResult.Failure("Código inválido")
        } else {
            NetworkResult.Success(Session(token, body.passengerId, body.expiresAt, body.isNew))
        }
    } catch (_: Exception) {
        NetworkResult.Failure("Código inválido")
    }

    override suspend fun uploadPhoto(bytes: ByteArray): NetworkResult<String> =
        NetworkResult.Failure("photo upload is not available")
}

@Singleton
class RemoteHome @Inject constructor(
    private val api: PassengerApi,
    private val tokens: TokenStore,
) : HomeRepository {
    override suspend fun load(): HomeSeed = HomeSeed(
        name = "",
        saved = emptyList(),
        recent = emptyList(),
        pastLabel = "",
    )

    override suspend fun search(query: String): List<Place> {
        if (query.isBlank()) return emptyList()
        return try {
            val hit = api.place(query)
            if (hit.label.isBlank()) emptyList() else listOf(Place(hit.label, hit.label, hit.lat, hit.lng))
        } catch (_: Exception) {
            emptyList()
        }
    }

    override fun pickup(): Place = PilotData.luanda
}

@Singleton
class RemoteRides @Inject constructor(
    private val api: PassengerApi,
    private val tokens: TokenStore,
    private val hail: ao.ridehailing.passenger.core.mqtt.RideHail,
) : RideRepository {
    private var current: RideSnapshot? = null

    override suspend fun estimate(pickup: Place, destination: Place): NetworkResult<FareQuote> = try {
        val quote = api.quote(pickup.lat, pickup.lng, destination.lat, destination.lng)
        val fare = if (quote.fareAoa > 0) quote.fareAoa else quote.maxKz
        NetworkResult.Success(FareQuote(fare, fare, quote.etaMin, quote.etaMax))
    } catch (_: Exception) {
        NetworkResult.Failure("Não foi possível obter a tarifa.")
    }

    override suspend fun request(body: RideRequest): NetworkResult<RideSnapshot> {
        val quote = estimate(body.pickup, body.destination)
        val fare = (quote as? NetworkResult.Success)?.value?.maxKz ?: 0L
        val snapshot = RideSnapshot(
            id = java.util.UUID.randomUUID().toString(),
            phase = RidePhase.REQUESTED,
            pickup = body.pickup,
            destination = body.destination,
            fareMinKz = fare,
            fareMaxKz = fare,
            etaMin = (quote as? NetworkResult.Success)?.value?.etaMin ?: 0,
            etaMax = (quote as? NetworkResult.Success)?.value?.etaMax ?: 0,
            driver = null,
            arrivedAtMs = null,
            paymentMethod = body.paymentMethod,
            paymentToken = body.paymentToken,
            noShowFeeKz = 0,
            driverLat = null,
            driverLng = null,
            shareUrl = null,
        )
        current = snapshot
        return if (hail.announced(snapshot)) NetworkResult.Success(snapshot) else NetworkResult.Failure(Copy.NoDrivers)
    }

    override suspend fun cancel(rideId: String, now: Long): NetworkResult<RideSnapshot> {
        val ride = current?.takeIf { it.id == rideId } ?: return NetworkResult.Failure("missing")
        if (!CancelPolicy.visible(ride.phase)) return NetworkResult.Failure("hidden")
        val next = ride.copy(phase = RidePhase.CANCELLED, noShowFeeKz = 0)
        current = next
        return NetworkResult.Success(next)
    }

    override suspend fun fetch(rideId: String): NetworkResult<RideSnapshot> {
        val ride = current ?: return NetworkResult.Failure("missing")
        return NetworkResult.Success(ride)
    }

    override suspend fun share(rideId: String): NetworkResult<String> =
        NetworkResult.Failure("share is not available")

    override suspend fun rate(
        rideId: String,
        stars: Int,
        tags: List<String>,
        tipKz: Long,
        feedback: String,
    ): NetworkResult<Unit> = try {
        api.rate(rideId, RateRequest(stars, tags, tipKz, feedback))
        NetworkResult.Success(Unit)
    } catch (_: Exception) {
        NetworkResult.Failure("rate")
    }

    override suspend fun locations(rideId: String, since: Long): NetworkResult<List<Place>> =
        NetworkResult.Success(emptyList())
}

@Singleton
class RemotePay @Inject constructor(
    private val api: PassengerApi,
    private val tokens: TokenStore,
) : PayRepository {
    override suspend fun charge(rideId: String, token: String, requestId: String, amountKz: Long): NetworkResult<String> {
        if (amountKz <= 0) return NetworkResult.Failure(Copy.CardDeclined, "CARD_DECLINED")
        return try {
            val account = tokens.passengerId() ?: BuildConfig.DEV_PASSENGER_ID
            val result = api.chargeCard(CardPayRequest(account, "$amountKz.00", token))
            if (result.result == "PAID" || result.result == "CONFIRMED") {
                NetworkResult.Success("CONFIRMED")
            } else {
                NetworkResult.Failure(Copy.CardDeclined, "CARD_DECLINED")
            }
        } catch (_: Exception) {
            NetworkResult.Failure(Copy.CardDeclined, "CARD_DECLINED")
        }
    }

    override suspend fun confirmCash(rideId: String, requestId: String): NetworkResult<String> =
        NetworkResult.Success("CONFIRMED")

    override suspend fun methods(): List<SavedMethod> = listOf(
        SavedMethod("cash", "CASH", "Dinheiro", null, true, true),
        SavedMethod("mx", "MULTICAIXA", "Multicaixa Express", null, false, false),
    )

    override suspend fun addCard(token: String): NetworkResult<SavedMethod> =
        NetworkResult.Success(SavedMethod("card", "CARD", "Cartão", token, false, true))

    override suspend fun remove(id: String): NetworkResult<Unit> = NetworkResult.Success(Unit)

    override suspend fun setDefault(id: String): NetworkResult<Unit> = NetworkResult.Success(Unit)

    override suspend fun linkMulticaixa(): NetworkResult<Unit> = NetworkResult.Success(Unit)

    override suspend fun retryPending(): Int = 0
}

@Singleton
class RemoteProfile @Inject constructor(
    private val api: PassengerApi,
    private val tokens: TokenStore,
) : ProfileRepository {
    override suspend fun load(): ProfileState {
        val id = tokens.passengerId().orEmpty()
        return try {
            val dto = api.profile(id)
            ProfileState(dto.id.ifBlank { id }, dto.name, dto.phone, null, false, emptyList(), emptyList(), "")
        } catch (_: Exception) {
            ProfileState(id, "", "", null, false, emptyList(), emptyList(), "")
        }
    }

    override suspend fun save(next: ProfileState): ProfileState {
        val id = tokens.passengerId().orEmpty()
        return try {
            val dto = api.saveProfile(id, NameRequest(next.name))
            next.copy(id = dto.id.ifBlank { id }, name = dto.name)
        } catch (_: Exception) {
            next
        }
    }
}

@Singleton
class RemoteHistory @Inject constructor(
    private val api: PassengerApi,
    private val tokens: TokenStore,
) : HistoryRepository {
    override suspend fun list(filter: HistoryFilter): List<TripDetail> = try {
        val id = tokens.passengerId().orEmpty()
        api.rides(id).map { row ->
            TripDetail(
                rideId = row.rideId,
                day = row.day,
                summary = row.summary,
                totalKz = row.totalKz,
                method = row.method,
                rating = row.rating,
                passengerName = "",
                passengerNif = null,
                pickup = row.pickup,
                destination = row.destination,
                driverName = row.driverName,
                driverNif = null,
                invoiceNumber = "",
            )
        }
    } catch (_: Exception) {
        emptyList()
    }

    override suspend fun detail(id: String): TripDetail? = list(HistoryFilter.YEAR).find { it.rideId == id }

    override suspend fun receipt(id: String, invoice: Boolean): ByteArray = ByteArray(0)
}
