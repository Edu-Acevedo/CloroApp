package cl.duoc.clorocontrol.data.remote

import cl.duoc.clorocontrol.data.remote.dto.ExternalPostDto
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import org.junit.jupiter.api.Test

class ExternalApiRetrofitTest {
    @Test
    fun `retrofit converts external JSON response into Kotlin DTO list`() = runTest {
        val server = MockWebServer()
        server.enqueue(
            MockResponse().setHeader("Content-Type", "application/json")
                .setBody("""[{"userId":2,"id":15,"title":"demo title","body":"demo body"}]""")
        )
        server.start()
        try {
            val api = Retrofit.Builder()
                .baseUrl(server.url("/").toString())
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ExternalApi::class.java)

            val posts: List<ExternalPostDto> = api.getPosts()

            posts.size shouldBe 1
            posts.first().userId shouldBe 2
            posts.first().id shouldBe 15
            posts.first().title shouldBe "demo title"
            posts.first().body shouldBe "demo body"
            server.takeRequest().path shouldBe "/posts"
        } finally {
            server.shutdown()
        }
    }
}
