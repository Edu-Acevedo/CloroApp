package cl.duoc.clorocontrol.data.remote

import cl.duoc.clorocontrol.data.preferences.SessionStore
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.jupiter.api.Test

class BearerTokenInterceptorTest {
    @Test
    fun `adds bearer authorization and json accept headers when token exists`() {
        val server = MockWebServer()
        server.enqueue(MockResponse().setBody("{}"))
        server.start()
        try {
            val sessionStore = mockk<SessionStore>()
            every { sessionStore.token } returns flowOf("token-de-prueba")
            val client = OkHttpClient.Builder()
                .addInterceptor(BearerTokenInterceptor(sessionStore))
                .build()

            client.newCall(Request.Builder().url(server.url("api/measurements")).build()).execute().use { response ->
                response.code shouldBe 200
            }

            val recorded = server.takeRequest()
            recorded.getHeader("Authorization") shouldBe "Bearer token-de-prueba"
            recorded.getHeader("Accept") shouldBe "application/json"
        } finally {
            server.shutdown()
        }
    }

    @Test
    fun `does not add authorization header when token is blank`() {
        val server = MockWebServer()
        server.enqueue(MockResponse().setBody("{}"))
        server.start()
        try {
            val sessionStore = mockk<SessionStore>()
            every { sessionStore.token } returns flowOf(" ")
            val client = OkHttpClient.Builder()
                .addInterceptor(BearerTokenInterceptor(sessionStore))
                .build()

            client.newCall(Request.Builder().url(server.url("api/actions")).build()).execute().use { response ->
                response.code shouldBe 200
            }
            server.takeRequest().getHeader("Authorization") shouldBe null
        } finally {
            server.shutdown()
        }
    }
}
