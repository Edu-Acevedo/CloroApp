@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package cl.duoc.clorocontrol.ui.viewmodel

import cl.duoc.clorocontrol.data.remote.dto.ExternalPostDto
import cl.duoc.clorocontrol.data.repository.ExternalPostsRepository
import cl.duoc.clorocontrol.testing.MainDispatcherExtension
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

class ExternalPostsViewModelTest {
    @RegisterExtension
    @JvmField
    val mainDispatcher = MainDispatcherExtension()

    private val repository = mockk<ExternalPostsRepository>()

    @Test
    fun `loads external posts when viewmodel is created`() = runTest(mainDispatcher.dispatcher) {
        val posts = listOf(ExternalPostDto(1, 10, "Título de prueba", "Contenido"))
        coEvery { repository.getPosts() } returns posts

        val viewModel = ExternalPostsViewModel(repository)
        advanceUntilIdle()

        viewModel.uiState.value.posts shouldBe posts
        viewModel.uiState.value.isLoading shouldBe false
        viewModel.uiState.value.error shouldBe null
    }

    @Test
    fun `connection error displays friendly message`() = runTest(mainDispatcher.dispatcher) {
        coEvery { repository.getPosts() } throws IOException("offline")

        val viewModel = ExternalPostsViewModel(repository)
        advanceUntilIdle()

        viewModel.uiState.value.posts shouldBe emptyList()
        viewModel.uiState.value.isLoading shouldBe false
        viewModel.uiState.value.error shouldBe "No se pudo obtener información. Verifica tu conexión a Internet."
    }

    @Test
    fun `unexpected error displays exception message`() = runTest(mainDispatcher.dispatcher) {
        coEvery { repository.getPosts() } throws IllegalStateException("Servicio externo no disponible")

        val viewModel = ExternalPostsViewModel(repository)
        advanceUntilIdle()

        viewModel.uiState.value.isLoading shouldBe false
        viewModel.uiState.value.error shouldBe "Servicio externo no disponible"
    }

    @Test
    fun `manual reload replaces posts with latest response`() = runTest(mainDispatcher.dispatcher) {
        val first = listOf(ExternalPostDto(1, 1, "Primera", "Uno"))
        val second = listOf(ExternalPostDto(1, 2, "Segunda", "Dos"))
        coEvery { repository.getPosts() } returnsMany listOf(first, second)

        val viewModel = ExternalPostsViewModel(repository)
        advanceUntilIdle()
        viewModel.uiState.value.posts shouldBe first

        viewModel.loadPosts()
        advanceUntilIdle()

        viewModel.uiState.value.posts shouldBe second
        viewModel.uiState.value.error shouldBe null
    }
}
