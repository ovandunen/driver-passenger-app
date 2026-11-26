package ao.ridehailing.passenger.di

import ao.ridehailing.passenger.BuildConfig
import ao.ridehailing.passenger.core.network.ApiHost
import ao.ridehailing.passenger.core.network.ApiPin
import ao.ridehailing.passenger.core.network.AuthInterceptor
import ao.ridehailing.passenger.core.network.PassengerApi
import com.squareup.moshi.Moshi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun moshi(): Moshi = Moshi.Builder().build()

    @Provides
    @Singleton
    fun okHttp(authInterceptor: AuthInterceptor): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
        val host = ApiHost.of(BuildConfig.BACKEND_BASE_URL)
        ApiPin.pinner(host, BuildConfig.API_CERT_PIN)?.let(builder::certificatePinner)
        return builder.build()
    }

    @Provides
    @Singleton
    fun retrofit(client: OkHttpClient, moshi: Moshi): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl())
        .client(client)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    @Provides
    @Singleton
    fun api(retrofit: Retrofit): PassengerApi = retrofit.create(PassengerApi::class.java)

    private fun baseUrl(): String {
        val raw = BuildConfig.BACKEND_BASE_URL
        return if (raw.endsWith("/")) raw else "$raw/"
    }
}
