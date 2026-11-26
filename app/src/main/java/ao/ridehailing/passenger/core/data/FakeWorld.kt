package ao.ridehailing.passenger.core.data

import ao.ridehailing.passenger.core.model.ChatLine
import ao.ridehailing.passenger.core.model.ProfileState
import ao.ridehailing.passenger.core.model.PromoGrant
import ao.ridehailing.passenger.core.model.RideSnapshot
import ao.ridehailing.passenger.core.model.SavedMethod
import ao.ridehailing.passenger.core.model.TripDetail

@javax.inject.Singleton
class FakeWorld @javax.inject.Inject constructor() {
    var otpCode: String = "123456"
    var otpFailureCode: String = ""
    var requestFailureCode: String = ""
    var cardFails: Boolean = false
    var offline: Boolean = false
    var profile: ProfileState = PilotData.profile()
    var ride: RideSnapshot? = null
    val methods = mutableListOf(
        SavedMethod("mx", "MULTICAIXA", "Multicaixa Express", null, false, false),
        SavedMethod("cash", "CASH", "Dinheiro", null, true, true),
    )
    val trips = mutableListOf(PilotData.past())
    val chat = mutableListOf<ChatLine>()
    val outbox = mutableListOf<String>()
    val paymentRetries = mutableListOf<String>()
    val blocked = mutableListOf<String>()
    val reports = mutableListOf<String>()
    val promos = mutableListOf<PromoGrant>()
    var lastShareSilent: Boolean? = null
    var autoShared: Boolean = false
}
