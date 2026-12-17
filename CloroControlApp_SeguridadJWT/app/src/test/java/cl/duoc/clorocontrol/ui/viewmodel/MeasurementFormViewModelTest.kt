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

class MeasurementFormViewModelTest {
    @RegisterExtension
    @JvmField
    val mainDispatcher = MainDispatcherExtension()

    private val repository = mockk<ChlorineRepository>()

    private fun operatorSession(farms: Set<String> = setOf("Granja Norte", "Granja Sur")) =
        UserSession("operario@demo.cl", UserRole.OPERARIO, assignedFarms = farms)

    private fun completeValidForm(viewModel: MeasurementFormViewModel, ppm: String = "3,50") {
        viewModel.onFarmChange("Granja Norte")
        viewModel.onShedChange("Galpón 1")
        viewModel.onPointChange("N-01")
        viewModel.onLocationChange("Entrada principal")
        viewModel.onChlorineChange(ppm)
    }

    @Test
    fun `initial farm and points are restricted to session assignments`() = runTest(mainDispatcher.dispatcher) {
        val viewModel = MeasurementFormViewModel(repository, operatorSession(setOf("Granja Sur")))

        viewModel.availableFarms shouldBe listOf("Granja Sur")
        viewModel.uiState.value.farm shouldBe "Granja Sur"
        viewModel.uiState.value.pointCode shouldBe "S-01"
    }

    @Test
    fun `changing farm resets point to first point of selected farm`() = runTest(mainDispatcher.dispatcher) {
        val viewModel = MeasurementFormViewModel(repository, operatorSession())

        viewModel.onFarmChange("Granja Sur")

        viewModel.uiState.value.farm shouldBe "Granja Sur"
        viewModel.uiState.value.pointCode shouldBe "S-01"
        viewModel.uiState.value.farmError shouldBe null
    }

    @Test
    fun `farm outside session assignments is rejected`() = runTest(mainDispatcher.dispatcher) {
        val viewModel = MeasurementFormViewModel(repository, operatorSession(setOf("Granja Norte")))

        viewModel.onFarmChange("Granja Sur")

        viewModel.uiState.value.farmError shouldBe "Selecciona una granja asignada."
        viewModel.uiState.value.farm shouldBe "Granja Sur"
    }

    @Test
    fun `invalid form reports field errors and does not call repository`() = runTest(mainDispatcher.dispatcher) {
        val viewModel = MeasurementFormViewModel(repository, operatorSession())
        viewModel.onLocationChange("")
        viewModel.onChlorineChange("abc")

        viewModel.save()
        advanceUntilIdle()

        viewModel.uiState.value.saved shouldBe false
        viewModel.uiState.value.locationError shouldBe "Ingresa u obtén la ubicación del punto."
        viewModel.uiState.value.chlorineError shouldBe "Usa un número válido, por ejemplo 3,50."
        coVerify(exactly = 0) { repository.saveMeasurement(any(), any(), any(), any(), any(), any(), any(), any(), any()) }
    }

    @Test
    fun `jefatura cannot save measurements`() = runTest(mainDispatcher.dispatcher) {
        val session = UserSession("jefatura@demo.cl", UserRole.JEFATURA)
        val viewModel = MeasurementFormViewModel(repository, session)
        completeValidForm(viewModel)

        viewModel.save()
        advanceUntilIdle()

        viewModel.uiState.value.saved shouldBe false
        viewModel.uiState.value.formMessage shouldBe "El perfil Jefatura tiene permisos de consulta, no de registro."
        coVerify(exactly = 0) { repository.saveMeasurement(any(), any(), any(), any(), any(), any(), any(), any(), any()) }
    }

    @Test
    fun `normal measurement is saved without alert notification`() = runTest(mainDispatcher.dispatcher) {
        coEvery { repository.saveMeasurement(any(), any(), any(), any(), any(), any(), any(), any(), any()) } returns 41L
        val viewModel = MeasurementFormViewModel(repository, operatorSession())
        completeValidForm(viewModel, "3,50")

        viewModel.save()
        advanceUntilIdle()

        viewModel.uiState.value.saved shouldBe true
        viewModel.uiState.value.isSaving shouldBe false
        viewModel.uiState.value.alertNotificationTitle shouldBe null
        viewModel.uiState.value.formMessage?.contains("Normal") shouldBe true
        coVerify(exactly = 1) { repository.saveMeasurement(any(), any(), any(), any(), 3.5, "operario@demo.cl", any(), any(), any()) }
    }

    @Test
    fun `critical measurement is saved with alert notification data`() = runTest(mainDispatcher.dispatcher) {
        coEvery { repository.saveMeasurement(any(), any(), any(), any(), any(), any(), any(), any(), any()) } returns 42L
        val viewModel = MeasurementFormViewModel(repository, operatorSession())
        completeValidForm(viewModel, "1,50")

        viewModel.save()
        advanceUntilIdle()

        viewModel.uiState.value.saved shouldBe true
        viewModel.uiState.value.alertNotificationTitle shouldBe "Alerta CRÍTICA de cloro"
        viewModel.uiState.value.alertNotificationMessage?.contains("Cloro insuficiente") shouldBe true
        (viewModel.uiState.value.alertNotificationEventId > 0L) shouldBe true
    }

    @Test
    fun `repository error is reflected in form state`() = runTest(mainDispatcher.dispatcher) {
        coEvery { repository.saveMeasurement(any(), any(), any(), any(), any(), any(), any(), any(), any()) } throws IllegalStateException("Room no disponible")
        val viewModel = MeasurementFormViewModel(repository, operatorSession())
        completeValidForm(viewModel)

        viewModel.save()
        advanceUntilIdle()

        viewModel.uiState.value.saved shouldBe false
        viewModel.uiState.value.isSaving shouldBe false
        viewModel.uiState.value.formMessage shouldBe "Room no disponible"
    }
}
