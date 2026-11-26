package ao.ridehailing.passenger.core.model

data class Session(
    val token: String,
    val passengerId: String,
    val expiresAt: String,
    val isNew: Boolean,
)

data class EmergencyContact(
    val id: String,
    val name: String,
    val phone: String,
)

data class ProfileState(
    val id: String,
    val name: String,
    val phone: String,
    val nif: String?,
    val autoShare: Boolean,
    val saved: List<Place>,
    val contacts: List<EmergencyContact>,
    val inviteCode: String,
)

data class HomeSeed(
    val name: String,
    val saved: List<Place>,
    val recent: List<Place>,
    val pastLabel: String,
)

data class SavedMethod(
    val id: String,
    val type: String,
    val label: String,
    val token: String?,
    val defaultMethod: Boolean,
    val linked: Boolean,
)

data class TripDetail(
    val rideId: String,
    val day: String,
    val summary: String,
    val totalKz: Long,
    val method: String,
    val rating: Int,
    val passengerName: String,
    val passengerNif: String?,
    val pickup: String,
    val destination: String,
    val driverName: String,
    val driverNif: String?,
    val invoiceNumber: String,
)

data class ChatLine(
    val id: String,
    val rideId: String,
    val sender: String,
    val text: String,
    val imageUrl: String?,
    val sentAt: Long,
)

data class PromoGrant(
    val code: String,
    val remainingKz: Long,
    val expiresInDays: Int,
)

enum class HistoryFilter { WEEK, MONTH, YEAR }
