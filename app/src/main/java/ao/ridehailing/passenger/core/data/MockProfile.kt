package ao.ridehailing.passenger.core.data

import ao.ridehailing.passenger.core.model.HistoryFilter
import ao.ridehailing.passenger.core.model.ProfileState
import ao.ridehailing.passenger.core.model.PromoGrant
import ao.ridehailing.passenger.core.model.TripDetail
import ao.ridehailing.passenger.core.network.NetworkResult
import ao.ridehailing.passenger.core.ride.ReferralTerms
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockProfile @Inject constructor(private val world: FakeWorld) : ProfileRepository {
    override suspend fun load(): ProfileState = world.profile

    override suspend fun save(next: ProfileState): ProfileState {
        world.profile = next
        return next
    }
}

@Singleton
class MockHistory @Inject constructor(private val world: FakeWorld) : HistoryRepository {
    override suspend fun list(filter: HistoryFilter): List<TripDetail> = world.trips.toList()

    override suspend fun detail(id: String): TripDetail? = world.trips.find { it.rideId == id }

    override suspend fun receipt(id: String, invoice: Boolean): ByteArray {
        val trip = detail(id) ?: world.trips.first()
        val kind = if (invoice) "fatura" else "recibo simplificado"
        val body = "%PDF-1.4 $kind ${trip.rideId} ${trip.passengerName} ${trip.totalKz} ${trip.invoiceNumber}"
        return body.toByteArray()
    }
}

@Singleton
class MockPromo @Inject constructor(private val world: FakeWorld) : PromoRepository {
    override suspend fun invite(name: String): String {
        val code = world.profile.inviteCode
        return "Use o meu código $code e ganhe Kz 500 na primeira viagem. https://ride.example.ao/r/ABC123"
    }

    override suspend fun apply(code: String): NetworkResult<PromoGrant> {
        if (code == "EXPIRADO") return NetworkResult.Failure("expirado", "EXPIRED")
        if (code != "OLA-OK") return NetworkResult.Failure("inválido", "INVALID")
        val grant = PromoGrant(code, ReferralTerms.CREDIT_KZ, ReferralTerms.EXPIRE_DAYS)
        world.promos += grant
        return NetworkResult.Success(grant)
    }

    override suspend fun active(): List<PromoGrant> = world.promos.toList()
}
