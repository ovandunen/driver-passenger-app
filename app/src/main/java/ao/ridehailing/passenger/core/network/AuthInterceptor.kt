package ao.ridehailing.passenger.core.network

import ao.ridehailing.passenger.BuildConfig
import ao.ridehailing.passenger.core.storage.TokenStore
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(
    private val tokenStore: TokenStore,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        if (BuildConfig.DEV_BYPASS_LOGIN) {
            val bypassed = chain.request().newBuilder()
                .header("Authorization", "Bearer dev-bypass-token")
                .header("X-Dev-Passenger-Id", BuildConfig.DEV_PASSENGER_ID)
                .build()
            return chain.proceed(bypassed)
        }
        val token = tokenStore.token()
        val request = if (token.isNullOrBlank()) {
            chain.request()
        } else {
            chain.request().newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        }
        return chain.proceed(request)
    }
}
