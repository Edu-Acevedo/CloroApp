package cl.duoc.clorocontrol.data.repository

import cl.duoc.clorocontrol.data.remote.ExternalApi
import cl.duoc.clorocontrol.data.remote.dto.ExternalPostDto
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class ExternalPostsRepositoryTest {
    private val api = mockk<ExternalApi>()
    private val repository = ExternalPostsRepository(api)

    @Test
    fun `repository returns posts supplied by external api`() = runTest {
        val posts = listOf(ExternalPostDto(1, 10, "Título", "Contenido"))
        coEvery { api.getPosts() } returns posts

        repository.getPosts() shouldBe posts
        coVerify(exactly = 1) { api.getPosts() }
    }

    @Test
    fun `repository returns empty list when external api has no posts`() = runTest {
        coEvery { api.getPosts() } returns emptyList()

        repository.getPosts() shouldBe emptyList()
    }

    @Test
    fun `repository propagates remote exceptions`() = runTest {
        coEvery { api.getPosts() } throws IllegalStateException("External API unavailable")

        val error = runCatching { repository.getPosts() }.exceptionOrNull()
        error?.message shouldBe "External API unavailable"
    }
}
