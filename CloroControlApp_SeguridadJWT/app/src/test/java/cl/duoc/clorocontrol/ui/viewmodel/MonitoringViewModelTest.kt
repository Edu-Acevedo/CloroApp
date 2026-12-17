@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package cl.duoc.clorocontrol.ui.viewmodel

import android.content.Context
import cl.duoc.clorocontrol.data.local.AlertEntity
import cl.duoc.clorocontrol.data.local.CorrectiveActionEntity
import cl.duoc.clorocontrol.data.local.MeasurementEntity
import cl.duoc.clorocontrol.data.network.ConnectivityObserver
import cl.duoc.clorocontrol.data.repository.ChlorineRepository
import cl.duoc.clorocontrol.data.repository.ValidationResult
import cl.duoc.clorocontrol.testing.MainDispatcherExtension
import cl.duoc.clorocontrol.data.sync.SyncScheduler
import cl.duoc.clorocontrol.model.UserRole
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.Runs
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.extension.RegisterExtension
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test

class MonitoringViewModelTest {
    @RegisterExtension
    @JvmField
    val mainDispatcher = MainDispatcherExtension()

    private val repository = mockk<ChlorineRepository>()
    private val connectivity = mockk<ConnectivityObserver>()
    private val context = mockk<Context>(relaxed = true)
    private var schedulerMocked = false

    private fun sampleMeasurement() = MeasurementEntity(
        id = 1L, clientId = "measurement-test", farm = "Granja Norte", shed = "Galpón 1",
        pointCode = "N-01", location = "Entrada", chlorinePpm = 2.5,
        measuredAt = 100L, status = "ADVERTENCIA", createdBy = "operario@demo.cl", synced = false
    )

    @AfterEach
    fun tearDown() {
        if (schedulerMocked) unmockkObject(SyncScheduler)
    }

    @Test
    fun `exposes room streams and connection state`() = runTest(mainDispatcher.dispatcher) {
        val measurements = listOf(sampleMeasurement())
        val alerts = listOf(
            AlertEntity(
                id = 3L, measurementId = 1L, farm = "Granja Norte", pointCode = "N-01",
                chlorinePpm = 2.5, issue = "Cloro insuficiente", severity = "ADVERTENCIA",
                status = "ABIERTA", createdAt = 100L
            )
        )
        val actions = listOf(
            CorrectiveActionEntity(
                id = 4L, clientId = "action-test", alertId = 3L,
                description = "Se revisó el dosificador", responsible = "operario@demo.cl",
                createdAt = 110L, verifiedPpm = 3.5, status = "PENDIENTE_VALIDACION", synced = false
            )
        )
        every { repository.measurements } returns MutableStateFlow(measurements)
        every { repository.alerts } returns MutableStateFlow(alerts)
        every { repository.actions } returns MutableStateFlow(actions)
        every { repository.pendingSyncCount } returns MutableStateFlow(2)
        every { connectivity.isOnline } returns MutableStateFlow(true)
        coEvery { repository.ensureSeedData() } just Runs

        val viewModel = MonitoringViewModel(repository, connectivity, context)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.measurements.collect {} }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.alerts.collect {} }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.actions.collect {} }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.pendingCount.collect {} }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.isOnline.collect {} }
        advanceUntilIdle()

        viewModel.measurements.value shouldBe measurements
        viewModel.alerts.value shouldBe alerts
        viewModel.actions.value shouldBe actions
        viewModel.pendingCount.value shouldBe 2
        viewModel.isOnline.value shouldBe true
        coVerify(exactly = 1) { repository.ensureSeedData() }
    }

    @Test
    fun `synchronize now schedules work manager`() = runTest(mainDispatcher.dispatcher) {
        every { repository.measurements } returns MutableStateFlow(emptyList())
        every { repository.alerts } returns MutableStateFlow(emptyList())
        every { repository.actions } returns MutableStateFlow(emptyList())
        every { repository.pendingSyncCount } returns MutableStateFlow(0)
        every { connectivity.isOnline } returns MutableStateFlow(false)
        coEvery { repository.ensureSeedData() } just Runs
        mockkObject(SyncScheduler)
        schedulerMocked = true
        every { SyncScheduler.enqueue(context) } just Runs

        val viewModel = MonitoringViewModel(repository, connectivity, context)
        advanceUntilIdle()
        viewModel.synchronizeNow()

        verify(exactly = 1) { SyncScheduler.enqueue(context) }
    }

    @Test
    fun `validate latest action delegates result to repository`() = runTest(mainDispatcher.dispatcher) {
        every { repository.measurements } returns MutableStateFlow(emptyList())
        every { repository.alerts } returns MutableStateFlow(emptyList())
        every { repository.actions } returns MutableStateFlow(emptyList())
        every { repository.pendingSyncCount } returns MutableStateFlow(0)
        every { connectivity.isOnline } returns MutableStateFlow(true)
        coEvery { repository.ensureSeedData() } just Runs
        val expected = ValidationResult(true, "Acción validada y alerta cerrada.")
        coEvery { repository.validateLatestAction(7L, "supervisor@demo.cl", UserRole.SUPERVISOR) } returns expected

        val viewModel = MonitoringViewModel(repository, connectivity, context)
        advanceUntilIdle()
        var actual: ValidationResult? = null

        viewModel.validateLatestAction(7L, "supervisor@demo.cl", UserRole.SUPERVISOR) { actual = it }
        advanceUntilIdle()

        actual shouldBe expected
        coVerify(exactly = 1) {
            repository.validateLatestAction(7L, "supervisor@demo.cl", UserRole.SUPERVISOR)
        }
    }
}
