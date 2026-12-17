package cl.duoc.clorocontrol.data.repository

import cl.duoc.clorocontrol.data.remote.CorrectiveActionApi
import cl.duoc.clorocontrol.data.remote.MeasurementApi
import cl.duoc.clorocontrol.data.remote.dto.CorrectiveActionRequestDto
import cl.duoc.clorocontrol.data.remote.dto.CorrectiveActionResponseDto
import cl.duoc.clorocontrol.data.remote.dto.MeasurementRequestDto
import cl.duoc.clorocontrol.data.remote.dto.MeasurementResponseDto
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class RemoteSyncRepositoryTest {
    private val measurementApi = mockk<MeasurementApi>()
    private val actionApi = mockk<CorrectiveActionApi>()
    private val repository = RemoteSyncRepository(measurementApi, actionApi)

    private fun measurementRequest() = MeasurementRequestDto(
        clientId = "measurement-1", farm = "Granja Norte", shed = "Galpón 1",
        pointCode = "N-01", location = "Entrada", chlorinePpm = 3.5,
        measuredAt = 100L, status = "NORMAL", createdBy = "operario@demo.cl"
    )

    private fun measurementResponse() = MeasurementResponseDto(
        id = 1L, clientId = "measurement-1", farm = "Granja Norte", shed = "Galpón 1",
        pointCode = "N-01", location = "Entrada", chlorinePpm = 3.5,
        measuredAt = 100L, status = "NORMAL", createdBy = "operario@demo.cl"
    )

    private fun actionRequest(verificationId: String? = null) = CorrectiveActionRequestDto(
        clientId = "action-1", measurementClientId = "measurement-1",
        verificationMeasurementClientId = verificationId,
        description = "Se ajustó el dosificador", responsible = "operario@demo.cl",
        createdAt = 200L, verifiedPpm = 3.5, evidenceSource = "Sin evidencia",
        evidenceAvailable = false, status = "PENDIENTE_VALIDACION", farm = "Granja Norte"
    )

    private fun actionResponse(verificationId: String? = "verification-1") = CorrectiveActionResponseDto(
        id = 7L, clientId = "action-1", measurementClientId = "measurement-1",
        verificationMeasurementClientId = verificationId,
        description = "Se ajustó el dosificador", responsible = "operario@demo.cl",
        createdAt = 200L, verifiedPpm = 3.5, evidenceSource = "Sin evidencia",
        evidenceAvailable = false, status = "PENDIENTE_VALIDACION", farm = "Granja Norte"
    )

    @Test
    fun `create measurement delegates request to retrofit api`() = runTest {
        val request = measurementRequest()
        val expected = measurementResponse()
        coEvery { measurementApi.create(request) } returns expected

        repository.createMeasurement(request) shouldBe expected

        coVerify(exactly = 1) { measurementApi.create(request) }
    }

    @Test
    fun `get measurements returns remote list`() = runTest {
        val rows = listOf(measurementResponse())
        coEvery { measurementApi.getAll() } returns rows

        repository.getMeasurements() shouldBe rows
        coVerify(exactly = 1) { measurementApi.getAll() }
    }

    @Test
    fun `create action delegates request to retrofit api`() = runTest {
        val request = actionRequest()
        val expected = actionResponse()
        coEvery { actionApi.create(request) } returns expected

        repository.createAction(request) shouldBe expected
        coVerify(exactly = 1) { actionApi.create(request) }
    }

    @Test
    fun `get actions returns remote list`() = runTest {
        val rows = listOf(actionResponse())
        coEvery { actionApi.getAll() } returns rows

        repository.getActions() shouldBe rows
        coVerify(exactly = 1) { actionApi.getAll() }
    }

    @Test
    fun `update action reuses verification id already present in request`() = runTest {
        val request = actionRequest("verification-from-room")
        coEvery { actionApi.update("action-1", any()) } returns actionResponse("verification-from-room")

        repository.updateAction("action-1", request)

        coVerify(exactly = 0) { actionApi.getByClientId(any()) }
        coVerify {
            actionApi.update("action-1", match { it.verificationMeasurementClientId == "verification-from-room" })
        }
    }

    @Test
    fun `update action retrieves original verification id when request does not contain it`() = runTest {
        val request = actionRequest(null)
        coEvery { actionApi.getByClientId("action-1") } returns actionResponse("verification-from-server")
        coEvery { actionApi.update("action-1", any()) } returns actionResponse("verification-from-server")

        repository.updateAction("action-1", request)

        coVerify(exactly = 1) { actionApi.getByClientId("action-1") }
        coVerify {
            actionApi.update("action-1", match { it.verificationMeasurementClientId == "verification-from-server" })
        }
    }
}
