package ao.ridehailing.passenger.core.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path

interface PassengerApi {
    @POST("auth/otp/send")
    suspend fun sendOtp(@Body body: SendOtpRequest): Response<Unit>

    @POST("auth/otp/verify")
    suspend fun verifyOtp(@Body body: VerifyOtpRequest): TokenResponse

    @POST("rides")
    suspend fun createRide(@Body body: CreateRideRequest): RideResponse

    @POST("rides/{id}/charge")
    suspend fun charge(@Path("id") id: String, @Body body: ChargeRequest): Response<Unit>

    @POST("passengers/me/payment-methods")
    suspend fun addCard(@Body body: AddCardRequest): Response<Unit>

    @POST("rides/{id}/rate")
    suspend fun rate(@Path("id") id: String, @Body body: RateRequest): Response<Unit>

    @POST("reports")
    suspend fun report(@Body body: ReportRequest): Response<Unit>

    @POST("passengers/me/promo-codes")
    suspend fun promo(@Body body: PromoRequest): Response<Unit>
}
