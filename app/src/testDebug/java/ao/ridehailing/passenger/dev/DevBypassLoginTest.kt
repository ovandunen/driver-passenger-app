package ao.ridehailing.passenger.dev

import ao.ridehailing.passenger.BuildConfig
import ao.ridehailing.passenger.MemoryTokens
import ao.ridehailing.passenger.core.network.AuthInterceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class DevBypassLoginTest {
    @Test
    fun debugBuildBypassesLogin() {
        assertTrue(BuildConfig.DEV_BYPASS_LOGIN)
        assertEquals("P-DEV-001", BuildConfig.DEV_PASSENGER_ID)
        val server = MockWebServer()
        server.enqueue(MockResponse().setResponseCode(200))
        server.start()
        val client = OkHttpClient.Builder().addInterceptor(AuthInterceptor(MemoryTokens())).build()
        client.newCall(Request.Builder().url(server.url("/rides")).build()).execute().close()
        val recorded = server.takeRequest()
        assertEquals("Bearer dev-bypass-token", recorded.getHeader("Authorization"))
        assertEquals("P-DEV-001", recorded.getHeader("X-Dev-Passenger-Id"))
        server.shutdown()
    }
}
