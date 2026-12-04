package cl.duoc.clorocontrol.data.repository

import cl.duoc.clorocontrol.data.remote.CorrectiveActionApi
import cl.duoc.clorocontrol.data.remote.MeasurementApi
import cl.duoc.clorocontrol.data.remote.dto.CorrectiveActionRequestDto
import cl.duoc.clorocontrol.data.remote.dto.CorrectiveActionResponseDto
import cl.duoc.clorocontrol.data.remote.dto.MeasurementRequestDto
import cl.duoc.clorocontrol.data.remote.dto.MeasurementResponseDto

/** Aísla las llamadas Retrofit que utiliza WorkManager para sincronizar Room. */
class RemoteSyncRepository(
    private val measurementApi: MeasurementApi,
    private val actionApi: CorrectiveActionApi
) {
    suspend fun createMeasurement(request: MeasurementRequestDto) = measurementApi.create(request)
    suspend fun getMeasurements(): List<MeasurementResponseDto> = measurementApi.getAll()

    suspend fun createAction(request: CorrectiveActionRequestDto) = actionApi.create(request)
    suspend fun getActions(): List<CorrectiveActionResponseDto> = actionApi.getAll()

    suspend fun updateAction(clientId: String, request: CorrectiveActionRequestDto) {
        // En el evento de validación, Room no duplica este identificador: se conserva el que ya existe en servidor.
        val verificationId = request.verificationMeasurementClientId
            ?: actionApi.getByClientId(clientId).verificationMeasurementClientId
        actionApi.update(clientId, request.copy(verificationMeasurementClientId = verificationId))
    }
}
