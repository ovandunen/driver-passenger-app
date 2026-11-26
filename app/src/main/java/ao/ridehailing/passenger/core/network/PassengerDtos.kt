package ao.ridehailing.passenger.core.network

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class SendOtpRequest(val phone: String)

@JsonClass(generateAdapter = true)
data class VerifyOtpRequest(val phone: String, val code: String)

@JsonClass(generateAdapter = true)
data class TokenResponse(
    val accessToken: String,
    val refreshToken: String,
    val passengerId: String,
    val isNew: Boolean,
)

@JsonClass(generateAdapter = true)
data class PlaceDto(val lat: Double, val lng: Double, val address: String)

@JsonClass(generateAdapter = true)
data class CreateRideRequest(
    val pickup: PlaceDto,
    val destination: PlaceDto,
    val paymentMethod: String,
    val paymentToken: String?,
)

@JsonClass(generateAdapter = true)
data class RideResponse(
    val rideId: String,
    val state: String,
    val fareMinKz: Long?,
    val fareMaxKz: Long?,
    val etaMinMinutes: Int?,
    val etaMaxMinutes: Int?,
)

@JsonClass(generateAdapter = true)
data class AddCardRequest(val type: String, val stripeToken: String)

@JsonClass(generateAdapter = true)
data class ChargeRequest(val stripeToken: String, val clientRequestId: String)

@JsonClass(generateAdapter = true)
data class CashRequest(val clientRequestId: String)

@JsonClass(generateAdapter = true)
data class RateRequest(val rating: Int, val tags: List<String>, val tipKz: Long, val feedback: String)

@JsonClass(generateAdapter = true)
data class ReportRequest(val rideId: String, val driverId: String, val category: String, val description: String)

@JsonClass(generateAdapter = true)
data class PromoRequest(val code: String)

@JsonClass(generateAdapter = true)
data class BlockRequest(val driverId: String)

@JsonClass(generateAdapter = true)
data class NameRequest(val name: String)
