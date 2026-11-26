package ao.ridehailing.passenger.core.model

enum class RidePhase {
    IDLE,
    REQUESTED,
    MATCHED,
    EN_ROUTE,
    ARRIVED,
    BOARDING,
    IN_TRIP,
    COMPLETED,
    RATED,
    NO_SHOW,
    CANCELLED,
    PAYMENT_DISPUTE,
}

data class Place(
    val id: String,
    val label: String,
    val lat: Double,
    val lng: Double,
)

data class DriverCard(
    val id: String,
    val name: String,
    val rating: Double,
    val make: String,
    val model: String,
    val color: String,
    val plate: String,
    val maskedPhone: String,
    val nif: String?,
)

data class RideSnapshot(
    val id: String,
    val phase: RidePhase,
    val pickup: Place,
    val destination: Place,
    val fareMinKz: Long,
    val fareMaxKz: Long,
    val etaMin: Int,
    val etaMax: Int,
    val driver: DriverCard?,
    val arrivedAtMs: Long?,
    val paymentMethod: String,
    val paymentToken: String?,
    val noShowFeeKz: Long,
    val driverLat: Double?,
    val driverLng: Double?,
    val shareUrl: String?,
)

data class FareQuote(
    val minKz: Long,
    val maxKz: Long,
    val etaMin: Int,
    val etaMax: Int,
)

data class RideRequest(
    val pickup: Place,
    val destination: Place,
    val paymentMethod: String,
    val paymentToken: String?,
)
