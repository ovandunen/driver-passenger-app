package ao.ridehailing.passenger.core.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface PassengerApi {
    @POST("auth/otp/send")
    suspend fun sendOtp(@Body body: SendOtpRequest): SendOtpResponse

    @POST("auth/otp/verify")
    suspend fun verifyOtp(@Body body: VerifyOtpRequest): TokenResponse

    @GET("fares/quote")
    suspend fun quote(
        @Query("pickupLat") pickupLat: Double,
        @Query("pickupLng") pickupLng: Double,
        @Query("destLat") destLat: Double,
        @Query("destLng") destLng: Double,
    ): FareQuoteDto

    @GET("places")
    suspend fun place(@Query("q") query: String): PlaceHitDto

    @GET("passengers/{id}")
    suspend fun profile(@Path("id") id: String): ProfileDto

    @PATCH("passengers/{id}")
    suspend fun saveProfile(@Path("id") id: String, @Body body: NameRequest): ProfileDto

    @GET("passengers/{id}/rides")
    suspend fun rides(@Path("id") id: String): List<TripDto>

    @POST("rides/{id}/rate")
    suspend fun rate(@Path("id") id: String, @Body body: RateRequest): Response<Unit>

    @POST("payments/card")
    suspend fun chargeCard(@Body body: CardPayRequest): CardPayResponse

    @POST("rides/{id}/payments/multicaixa")
    suspend fun openMulticaixa(@Path("id") id: String, @Body body: AmountBody): Response<Unit>
}
