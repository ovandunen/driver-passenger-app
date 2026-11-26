package ao.ridehailing.passenger.dev

import ao.ridehailing.passenger.BuildConfig
import ao.ridehailing.passenger.MemoryTokens
import ao.ridehailing.passenger.core.network.AuthInterceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class DevBypassLoginReleaseTest {
    @Test
    fun releaseBuildRejectsDevToken() {
        assertFalse(BuildConfig.DEV_BYPASS_LOGIN)
        val tokens = MemoryTokens()
        tokens.save("real-jwt", "P-9", "2099-01-01T00:00:00Z")
        val server = MockWebServer()
        server.enqueue(MockResponse().setResponseCode(200))
        server.start()
        val client = OkHttpClient.Builder().addInterceptor(AuthInterceptor(tokens)).build()
        client.newCall(Request.Builder().url(server.url("/rides")).build()).execute().close()
        val recorded = server.takeRequest()
        assertEquals("Bearer real-jwt", recorded.getHeader("Authorization"))
        assertNull(recorded.getHeader("X-Dev-Passenger-Id"))
        server.shutdown()
    }
}
