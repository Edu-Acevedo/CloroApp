@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package cl.duoc.clorocontrol.ui.viewmodel

import cl.duoc.clorocontrol.data.repository.ChlorineRepository
import cl.duoc.clorocontrol.model.UserRole
import cl.duoc.clorocontrol.model.UserSession
import cl.duoc.clorocontrol.testing.MainDispatcherExtension
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

class ActionFormViewModelTest {
    @RegisterExtension
    @JvmField
    val mainDispatcher = MainDispatcherExtension()

    private val repository = mockk<ChlorineRepository>()
    private val operator = UserSession("operario@demo.cl", UserRole.OPERARIO)

    private fun completeValidForm(viewModel: ActionFormViewModel, ppm: String = "3,50") {
        viewModel.onDescriptionChange("Se revisó el dosificador")
        viewModel.onVerifiedChange(ppm)
    }

    @Test
    fun `jefatura cannot register corrective action`() = runTest(mainDispatcher.dispatcher) {
        val viewModel = ActionFormViewModel(repository, UserSession("jefatura@demo.cl", UserRole.JEFATURA), 10L)
        completeValidForm(viewModel)

        viewModel.save()
        advanceUntilIdle()

        viewModel.uiState.value.saved shouldBe false
        viewModel.uiState.value.formMessage shouldBe "El perfil Jefatura tiene permisos de consulta, no de registro."
        coVerify(exactly = 0) { repository.registerCorrectiveAction(any(), any(), any(), any(), any(), any(), any()) }
    }

    @Test
    fun `invalid description and verification block submission`() = runTest(mainDispatcher.dispatcher) {
        val viewModel = ActionFormViewModel(repository, operator, 10L)
        viewModel.onDescriptionChange("cambio")
        viewModel.onVerifiedChange("abc")

        viewModel.save()
        advanceUntilIdle()

        viewModel.uiState.value.descriptionError shouldBe "Escribe al menos 8 caracteres para describir la acción."
        viewModel.uiState.value.verifiedError shouldBe "Usa un número válido, por ejemplo 3,50."
        coVerify(exactly = 0) { repository.registerCorrectiveAction(any(), any(), any(), any(), any(), any(), any()) }
    }

    @Test
    fun `successful normal verification saves action pending supervisor validation`() = runTest(mainDispatcher.dispatcher) {
        coEvery { repository.registerCorrectiveAction(any(), any(), any(), any(), any(), any(), any()) } returns true
        val viewModel = ActionFormViewModel(repository, operator, 10L)
        completeValidForm(viewModel, "3,50")

        viewModel.save()
        advanceUntilIdle()

        viewModel.uiState.value.saved shouldBe true
        viewModel.uiState.value.isSaving shouldBe false
        viewModel.uiState.value.formMessage?.contains("pendiente de validación") shouldBe true
        viewModel.uiState.value.alertNotificationTitle shouldBe null
        coVerify { repository.registerCorrectiveAction(10L, "Se revisó el dosificador", operator.email, 3.5, "Sin evidencia", null, UserRole.OPERARIO) }
    }

    @Test
    fun `verification outside normal range returns notification data`() = runTest(mainDispatcher.dispatcher) {
        coEvery { repository.registerCorrectiveAction(any(), any(), any(), any(), any(), any(), any()) } returns true
        val viewModel = ActionFormViewModel(repository, operator, 11L)
        completeValidForm(viewModel, "2,50")

        viewModel.save()
        advanceUntilIdle()

        viewModel.uiState.value.saved shouldBe true
        viewModel.uiState.value.alertNotificationTitle shouldBe "Nueva alerta ADVERTENCIA de cloro"
        viewModel.uiState.value.alertNotificationMessage?.contains("Cloro insuficiente") shouldBe true
    }

    @Test
    fun `missing alert is reported without marking action saved`() = runTest(mainDispatcher.dispatcher) {
        coEvery { repository.registerCorrectiveAction(any(), any(), any(), any(), any(), any(), any()) } returns false
        val viewModel = ActionFormViewModel(repository, operator, 99L)
        completeValidForm(viewModel)

        viewModel.save()
        advanceUntilIdle()

        viewModel.uiState.value.saved shouldBe false
        viewModel.uiState.value.formMessage shouldBe "No se encontró la alerta asociada."
    }

    @Test
    fun `repository failure is exposed to user`() = runTest(mainDispatcher.dispatcher) {
        coEvery { repository.registerCorrectiveAction(any(), any(), any(), any(), any(), any(), any()) } throws IllegalStateException("No se pudo guardar")
        val viewModel = ActionFormViewModel(repository, operator, 10L)
        completeValidForm(viewModel)

        viewModel.save()
        advanceUntilIdle()

        viewModel.uiState.value.saved shouldBe false
        viewModel.uiState.value.isSaving shouldBe false
        viewModel.uiState.value.formMessage shouldBe "No se pudo guardar"
    }
}
