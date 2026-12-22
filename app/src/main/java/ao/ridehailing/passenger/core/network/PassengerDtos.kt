package ao.ridehailing.passenger.core.network

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class SendOtpRequest(val phone: String)

@JsonClass(generateAdapter = true)
data class VerifyOtpRequest(val phone: String, val code: String)

@JsonClass(generateAdapter = true)
data class SendOtpResponse(val otpSent: Boolean)

@JsonClass(generateAdapter = true)
data class TokenResponse(
    val token: String? = null,
    val accessToken: String? = null,
    val refreshToken: String = "",
    val passengerId: String = "",
    val driverId: String = "",
    val expiresAt: String = "",
    val isNew: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class FareQuoteDto(
    val fareAoa: Long = 0,
    val minKz: Long = 0,
    val maxKz: Long = 0,
    val etaMin: Int = 0,
    val etaMax: Int = 0,
)

@JsonClass(generateAdapter = true)
data class PlaceHitDto(val label: String = "", val lat: Double = 0.0, val lng: Double = 0.0)

@JsonClass(generateAdapter = true)
data class ProfileDto(val id: String = "", val name: String = "", val phone: String = "")

@JsonClass(generateAdapter = true)
data class TripDto(
    val rideId: String = "",
    val day: String = "",
    val summary: String = "",
    val totalKz: Long = 0,
    val method: String = "",
    val rating: Int = 0,
    val pickup: String = "",
    val destination: String = "",
    val driverName: String = "",
)

@JsonClass(generateAdapter = true)
data class CardPayRequest(val accountId: String, val amount: String, val token: String)

@JsonClass(generateAdapter = true)
data class CardPayResponse(val result: String = "")

@JsonClass(generateAdapter = true)
data class AmountBody(val amount: String, val code: String = "")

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
