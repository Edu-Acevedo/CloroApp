package cl.duoc.clorocontrol.data.sync

import android.content.Context
import androidx.room.withTransaction
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import cl.duoc.clorocontrol.data.local.AlertEntity
import cl.duoc.clorocontrol.data.local.CloroControlDatabase
import cl.duoc.clorocontrol.data.local.CorrectiveActionEntity
import cl.duoc.clorocontrol.data.local.MeasurementEntity
import cl.duoc.clorocontrol.data.preferences.SessionStore
import cl.duoc.clorocontrol.data.remote.CloroApiServicesFactory
import cl.duoc.clorocontrol.data.remote.dto.CorrectiveActionRequestDto
import cl.duoc.clorocontrol.data.remote.dto.MeasurementRequestDto
import cl.duoc.clorocontrol.data.repository.ChlorineRepository
import cl.duoc.clorocontrol.data.repository.RemoteSyncRepository
import cl.duoc.clorocontrol.domain.ChlorineRules
import cl.duoc.clorocontrol.domain.ChlorineStatus
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

/**
 * Sincroniza la cola local de Room con los microservicios Retrofit.
 * La UI continúa leyendo desde Room, por lo que el modo offline se mantiene.
 */
class MeasurementSyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    private val gson = Gson()

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val database = CloroControlDatabase.getInstance(applicationContext)
        val queueDao = database.syncQueueDao()
        val apis = CloroApiServicesFactory.create(SessionStore(applicationContext))
        val remoteRepository = RemoteSyncRepository(apis.measurements, apis.actions)

        try {
            // 1. Enviar eventos locales en orden de creación para respetar dependencias.
            for (event in queueDao.pending()) {
                try {
                    when (event.eventType) {
                        ChlorineRepository.EVENT_MEASUREMENT -> {
                            val request = gson.fromJson(event.payloadJson, MeasurementRequestDto::class.java)
                            remoteRepository.createMeasurement(request)
                            database.measurementDao().markSyncedByClientId(event.eventClientId)
                        }

                        ChlorineRepository.EVENT_ACTION -> {
                            val queued = gson.fromJson(event.payloadJson, CorrectiveActionRequestDto::class.java)
                            val request = withResolvedFarm(queued, database)
                            remoteRepository.createAction(request)
                            database.correctiveActionDao().markSyncedByClientId(event.eventClientId)
                        }

                        ChlorineRepository.EVENT_ACTION_UPDATE -> {
                            val queued = gson.fromJson(event.payloadJson, CorrectiveActionRequestDto::class.java)
                            // Las colas antiguas pueden no incluir farm; se recupera desde la medición local.
                            val request = withResolvedFarm(queued, database)
                            remoteRepository.updateAction(event.eventClientId, request)
                            database.correctiveActionDao().markSyncedByClientId(event.eventClientId)
                        }

                        else -> throw IOException("Tipo de evento de sincronización desconocido: ${event.eventType}")
                    }
                    queueDao.delete(event.id)
                } catch (error: HttpException) {
                    queueDao.recordFailure(event.id, "HTTP ${error.code()}: ${error.message()}")
                    return@withContext if (shouldRetry(error.code())) Result.retry() else Result.failure()
                } catch (error: IOException) {
                    queueDao.recordFailure(event.id, error.message ?: "Error de conexión")
                    return@withContext Result.retry()
                } catch (error: Exception) {
                    queueDao.recordFailure(event.id, error.message ?: "Error al sincronizar")
                    return@withContext Result.retry()
                }
            }

            // 2. Descargar los datos compartidos y fusionarlos en Room.
            pullMeasurements(remoteRepository.getMeasurements(), database)
            pullActions(remoteRepository.getActions(), database)
            Result.success()
        } catch (error: HttpException) {
            if (shouldRetry(error.code())) Result.retry() else Result.failure()
        } catch (error: IOException) {
            Result.retry()
        } catch (error: Exception) {
            Result.retry()
        }
    }


    private suspend fun withResolvedFarm(
        request: CorrectiveActionRequestDto,
        database: CloroControlDatabase
    ): CorrectiveActionRequestDto {
        val farm = request.farm?.takeIf { it.isNotBlank() }
            ?: database.measurementDao().findByClientId(request.measurementClientId)?.farm
            ?: throw IOException("No se pudo determinar la granja de la acción correctiva.")
        return request.copy(farm = farm)
    }

    private suspend fun pullMeasurements(
        rows: List<cl.duoc.clorocontrol.data.remote.dto.MeasurementResponseDto>,
        database: CloroControlDatabase
    ) {
        for (item in rows) {
            val clientId = item.clientId
            if (clientId.isBlank()) continue
            val existing = database.measurementDao().findByClientId(clientId)
            if (existing != null) {
                database.measurementDao().markSyncedByClientId(clientId)
                continue
            }

            val status = item.status.ifBlank { ChlorineRules.status(item.chlorinePpm).name }
            val measurement = MeasurementEntity(
                clientId = clientId,
                farm = item.farm,
                shed = item.shed,
                pointCode = item.pointCode,
                location = item.location,
                chlorinePpm = item.chlorinePpm,
                measuredAt = item.measuredAt,
                status = status,
                createdBy = item.createdBy,
                synced = true
            )

            database.withTransaction {
                val localId = database.measurementDao().insertRemote(measurement)
                if (localId > 0 && status != ChlorineStatus.NORMAL.name) {
                    database.alertDao().insert(
                        AlertEntity(
                            measurementId = localId,
                            farm = measurement.farm,
                            pointCode = measurement.pointCode,
                            chlorinePpm = measurement.chlorinePpm,
                            issue = ChlorineRules.issue(measurement.chlorinePpm),
                            severity = ChlorineRules.severity(measurement.chlorinePpm),
                            createdAt = measurement.measuredAt
                        )
                    )
                }
            }
        }
    }

    private suspend fun pullActions(
        rows: List<cl.duoc.clorocontrol.data.remote.dto.CorrectiveActionResponseDto>,
        database: CloroControlDatabase
    ) {
        for (item in rows) {
            val clientId = item.clientId
            val measurementClientId = item.measurementClientId
            if (clientId.isBlank() || measurementClientId.isBlank()) continue

            val alertId = database.alertDao().findAlertIdByMeasurementClientId(measurementClientId) ?: continue
            val existing = database.correctiveActionDao().findByClientId(clientId)
            val action = CorrectiveActionEntity(
                id = existing?.id ?: 0L,
                clientId = clientId,
                alertId = alertId,
                description = item.description,
                responsible = item.responsible,
                createdAt = item.createdAt,
                verifiedPpm = item.verifiedPpm,
                evidenceSource = item.evidenceSource,
                // La URI de evidencia de otro teléfono no es accesible localmente.
                evidenceUri = existing?.evidenceUri,
                status = item.status,
                validatedBy = item.validatedBy,
                synced = true
            )
            database.withTransaction {
                if (existing == null) {
                    database.correctiveActionDao().insertRemote(action)
                } else {
                    // Refleja las validaciones realizadas desde otro dispositivo.
                    database.correctiveActionDao().update(action)
                }
                if (action.status == "VALIDADA") {
                    database.alertDao().findById(alertId)?.let { alert ->
                        database.alertDao().update(alert.copy(status = "CERRADA"))
                    }
                }
            }
        }
    }

    private fun shouldRetry(code: Int): Boolean =
        code == 401 || code == 408 || code == 429 || code >= 500
}
