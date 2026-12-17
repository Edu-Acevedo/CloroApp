@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package cl.duoc.clorocontrol.ui.viewmodel

import cl.duoc.clorocontrol.data.preferences.SessionStore
import cl.duoc.clorocontrol.data.repository.AuthRepository
import cl.duoc.clorocontrol.model.UserRole
import cl.duoc.clorocontrol.model.UserSession
import cl.duoc.clorocontrol.testing.MainDispatcherExtension
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.Runs
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension
import java.io.IOException

class AuthViewModelTest {
    @RegisterExtension
    @JvmField
    val mainDispatcher = MainDispatcherExtension()

    private val sessionStore = mockk<SessionStore>()
    private val authRepository = mockk<AuthRepository>()

    private fun createViewModel(): AuthViewModel {
        every { sessionStore.session } returns flowOf(null)
        coEvery { sessionStore.saveSession(any()) } just Runs
        coEvery { sessionStore.clearSession() } just Runs
        return AuthViewModel(sessionStore, authRepository)
    }

    private fun validSession() = UserSession(
        email = "operario@demo.cl",
        role = UserRole.OPERARIO,
        token = "jwt-token",
        assignedFarms = setOf("Granja Norte"),
        canRegisterMeasurements = true,
        canRegisterActions = true,
        canValidateActions = false
    )

    @Test
    fun `initial session flow is observed`() = runTest(mainDispatcher.dispatcher) {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.uiState.value.hasLoadedSession shouldBe true
        viewModel.uiState.value.session shouldBe null
    }

    @Test
    fun `invalid credentials format blocks network request`() = runTest(mainDispatcher.dispatcher) {
        val viewModel = createViewModel()
        advanceUntilIdle()
        viewModel.onEmailChange("correo-invalido")
        viewModel.onPasswordChange("123")

        viewModel.signIn()
        advanceUntilIdle()

        viewModel.uiState.value.emailError shouldBe "Ingresa un correo válido."
        viewModel.uiState.value.passwordError shouldBe "Debe contener al menos 6 caracteres."
        viewModel.uiState.value.isLoading shouldBe false
        coVerify(exactly = 0) { authRepository.signIn(any(), any()) }
    }

    @Test
    fun `successful sign in persists session and clears password`() = runTest(mainDispatcher.dispatcher) {
        val session = validSession()
        coEvery { authRepository.signIn("operario@demo.cl", "Demo123") } returns session
        val viewModel = createViewModel()
        advanceUntilIdle()
        viewModel.onEmailChange(" OPERARIO@DEMO.CL ")
        viewModel.onPasswordChange("Demo123")

        viewModel.signIn()
        advanceUntilIdle()

        viewModel.uiState.value.isLoading shouldBe false
        viewModel.uiState.value.password shouldBe ""
        viewModel.uiState.value.formMessage shouldBe null
        coVerify(exactly = 1) { sessionStore.saveSession(session) }
    }

    @Test
    fun `login failure displays readable message and does not save session`() = runTest(mainDispatcher.dispatcher) {
        coEvery { authRepository.signIn(any(), any()) } throws IOException("network down")
        val viewModel = createViewModel()
        advanceUntilIdle()
        viewModel.onEmailChange("operario@demo.cl")
        viewModel.onPasswordChange("Demo123")

        viewModel.signIn()
        advanceUntilIdle()

        viewModel.uiState.value.isLoading shouldBe false
        viewModel.uiState.value.formMessage?.contains("No se pudo conectar con User Service") shouldBe true
        coVerify(exactly = 0) { sessionStore.saveSession(any()) }
    }

    @Test
    fun `sign out clears persisted session`() = runTest(mainDispatcher.dispatcher) {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.signOut()
        advanceUntilIdle()

        coVerify(exactly = 1) { sessionStore.clearSession() }
    }
}
