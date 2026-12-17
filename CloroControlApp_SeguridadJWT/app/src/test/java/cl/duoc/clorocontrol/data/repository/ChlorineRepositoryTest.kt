package cl.duoc.clorocontrol.data.repository

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import cl.duoc.clorocontrol.data.local.CloroControlDatabase
import cl.duoc.clorocontrol.data.sync.SyncScheduler
import cl.duoc.clorocontrol.model.UserRole
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.just
import io.mockk.Runs
import io.mockk.mockkObject
import io.mockk.unmockkObject
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Pruebas de persistencia local y reglas del repositorio usando Room en memoria. */
@RunWith(RobolectricTestRunner::class)
@Config(application = ChlorineRepositoryTest.TestApplication::class, sdk = [34])
class ChlorineRepositoryTest {
    class TestApplication : Application()
    private lateinit var context: Context
    private lateinit var database: CloroControlDatabase
    private lateinit var repository: ChlorineRepository

    @Before
    fun setUp() {
        mockkObject(SyncScheduler)
        every { SyncScheduler.enqueue(any()) } just Runs
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(
            context,
            CloroControlDatabase::class.java
        ).allowMainThreadQueries().build()
        repository = ChlorineRepository(database, context)
    }

    @After
    fun tearDown() {
        database.close()
        unmockkObject(SyncScheduler)
    }

    @Test
    fun `saving normal measurement stores row and pending sync event without alert`() = runBlocking {
        val id = repository.saveMeasurement(
            farm = " Granja Norte ", shed = " Galpón 1 ", pointCode = " N-01 ",
            location = " Entrada ", chlorinePpm = 3.5, createdBy = "operario@demo.cl",
            clientId = "normal-test", measuredAt = 100L
        )

        val saved = database.measurementDao().findById(id)
        saved?.farm shouldBe "Granja Norte"
        saved?.shed shouldBe "Galpón 1"
        saved?.status shouldBe "NORMAL"
        saved?.synced shouldBe false
        database.alertDao().findByMeasurementId(id) shouldBe null
        val queue = database.syncQueueDao().pending()
        queue.size shouldBe 1
        queue.first().eventType shouldBe ChlorineRepository.EVENT_MEASUREMENT
        queue.first().eventClientId shouldBe "normal-test"
        verify(exactly = 1) { SyncScheduler.enqueue(context) }
    }

    @Test
    fun `critical measurement creates an open alert`(): Unit = runBlocking {
        val id = repository.saveMeasurement(
            farm = "Granja Sur", shed = "Galpón 2", pointCode = "S-02",
            location = "Bebedero", chlorinePpm = 1.5, createdBy = "operario@demo.cl",
            clientId = "critical-test", measuredAt = 200L
        )

        val alert = database.alertDao().findByMeasurementId(id)
        alert?.status shouldBe "ABIERTA"
        alert?.issue shouldBe "Cloro insuficiente"
        alert?.severity shouldBe "CRÍTICA"
    }

    @Test
    fun `seed measurement is marked synced and does not enter sync queue`() = runBlocking {
        repository.saveMeasurement(
            farm = "Granja Norte", shed = "Galpón 1", pointCode = "N-04",
            location = "Bebedero", chlorinePpm = 3.5, createdBy = "demo",
            clientId = "seed-test", measuredAt = 300L, queueForSync = false
        )

        val row = database.measurementDao().findByClientId("seed-test")
        row?.synced shouldBe true
        database.syncQueueDao().pending().size shouldBe 0
        verify(exactly = 0) { SyncScheduler.enqueue(context) }
    }

    @Test
    fun `ensure seed data inserts initial demo rows only once`(): Unit = runBlocking {
        repository.ensureSeedData()
        val firstCount = database.measurementDao().count()
        (firstCount > 0) shouldBe true

        repository.ensureSeedData()

        database.measurementDao().count() shouldBe firstCount
        database.syncQueueDao().pending().size shouldBe 0
    }

    @Test
    fun `jefatura cannot register corrective action`(): Unit = runBlocking {
        repository.registerCorrectiveAction(
            alertId = 999L, description = "Acción de prueba", responsible = "jefatura@demo.cl",
            verifiedPpm = 3.5, evidenceSource = "Sin evidencia", evidenceUri = null,
            role = UserRole.JEFATURA
        ) shouldBe false
        database.correctiveActionDao().observeAll().first().size shouldBe 0
    }

    @Test
    fun `registering corrective action creates verification measurement and pending action`(): Unit = runBlocking {
        val originalId = repository.saveMeasurement(
            farm = "Granja Norte", shed = "Galpón 1", pointCode = "N-01",
            location = "Entrada", chlorinePpm = 2.5, createdBy = "operario@demo.cl",
            clientId = "original-alert", measuredAt = 400L
        )
        val alert = database.alertDao().findByMeasurementId(originalId)!!

        val saved = repository.registerCorrectiveAction(
            alertId = alert.id, description = "Se ajustó el dosificador",
            responsible = "operario@demo.cl", verifiedPpm = 3.5,
            evidenceSource = "Sin evidencia", evidenceUri = null, role = UserRole.OPERARIO
        )

        saved shouldBe true
        val actions = database.correctiveActionDao().observeAll().first()
        actions.size shouldBe 1
        actions.first().status shouldBe "PENDIENTE_VALIDACION"
        actions.first().verifiedPpm shouldBe 3.5
        val measurements = database.measurementDao().observeAll().first()
        measurements.size shouldBe 2
        measurements.any { it.clientId != "original-alert" && it.chlorinePpm == 3.5 } shouldBe true
        val eventTypes = database.syncQueueDao().pending().map { it.eventType }
        eventTypes shouldBe listOf(
            ChlorineRepository.EVENT_MEASUREMENT,
            ChlorineRepository.EVENT_MEASUREMENT,
            ChlorineRepository.EVENT_ACTION
        )
    }

    @Test
    fun `register action returns false when alert does not exist`(): Unit = runBlocking {
        repository.registerCorrectiveAction(
            alertId = 999L, description = "Se revisó el sistema",
            responsible = "operario@demo.cl", verifiedPpm = 3.5,
            evidenceSource = "Sin evidencia", evidenceUri = null, role = UserRole.OPERARIO
        ) shouldBe false
        database.measurementDao().count() shouldBe 0
    }

    @Test
    fun `only supervisor can validate corrective action`(): Unit = runBlocking {
        val originalId = repository.saveMeasurement(
            farm = "Granja Norte", shed = "Galpón 1", pointCode = "N-01",
            location = "Entrada", chlorinePpm = 2.5, createdBy = "operario@demo.cl",
            clientId = "role-alert", measuredAt = 500L
        )
        val alert = database.alertDao().findByMeasurementId(originalId)!!
        repository.registerCorrectiveAction(
            alertId = alert.id, description = "Se revisó el dosificador",
            responsible = "operario@demo.cl", verifiedPpm = 3.5,
            evidenceSource = "Sin evidencia", evidenceUri = null, role = UserRole.OPERARIO
        ) shouldBe true

        val result = repository.validateLatestAction(alert.id, "operario@demo.cl", UserRole.OPERARIO)

        result.success shouldBe false
        result.message shouldBe "Solo un Supervisor puede validar y cerrar alertas."
        database.alertDao().findById(alert.id)?.status shouldBe "ABIERTA"
    }

    @Test
    fun `supervisor cannot close alert when verification is outside normal range`(): Unit = runBlocking {
        val originalId = repository.saveMeasurement(
            farm = "Granja Norte", shed = "Galpón 1", pointCode = "N-01",
            location = "Entrada", chlorinePpm = 2.5, createdBy = "operario@demo.cl",
            clientId = "ppm-alert", measuredAt = 600L
        )
        val alert = database.alertDao().findByMeasurementId(originalId)!!
        repository.registerCorrectiveAction(
            alertId = alert.id, description = "Se ajustó el dosificador",
            responsible = "operario@demo.cl", verifiedPpm = 2.5,
            evidenceSource = "Sin evidencia", evidenceUri = null, role = UserRole.OPERARIO
        ) shouldBe true

        val result = repository.validateLatestAction(alert.id, "supervisor@demo.cl", UserRole.SUPERVISOR)

        result.success shouldBe false
        result.message shouldBe "La verificación debe quedar entre 3,00 y 5,00 ppm para cerrar la alerta."
        database.alertDao().findById(alert.id)?.status shouldBe "ABIERTA"
    }

    @Test
    fun `supervisor validates normal corrective action and closes alert`(): Unit = runBlocking {
        val originalId = repository.saveMeasurement(
            farm = "Granja Norte", shed = "Galpón 1", pointCode = "N-01",
            location = "Entrada", chlorinePpm = 2.5, createdBy = "operario@demo.cl",
            clientId = "close-alert", measuredAt = 700L
        )
        val alert = database.alertDao().findByMeasurementId(originalId)!!
        repository.registerCorrectiveAction(
            alertId = alert.id, description = "Se revisó y ajustó el dosificador",
            responsible = "operario@demo.cl", verifiedPpm = 3.5,
            evidenceSource = "Cámara", evidenceUri = null, role = UserRole.OPERARIO
        ) shouldBe true

        val result = repository.validateLatestAction(alert.id, "supervisor@demo.cl", UserRole.SUPERVISOR)

        result.success shouldBe true
        result.message shouldBe "Acción validada y alerta cerrada."
        database.alertDao().findById(alert.id)?.status shouldBe "CERRADA"
        database.correctiveActionDao().latestForAlert(alert.id)?.status shouldBe "VALIDADA"
        database.correctiveActionDao().latestForAlert(alert.id)?.validatedBy shouldBe "supervisor@demo.cl"
        database.syncQueueDao().pending().any { it.eventType == ChlorineRepository.EVENT_ACTION_UPDATE } shouldBe true
    }

    @Test
    fun `closed alert cannot be validated twice`(): Unit = runBlocking {
        val originalId = repository.saveMeasurement(
            farm = "Granja Sur", shed = "Galpón 2", pointCode = "S-02",
            location = "Bebedero", chlorinePpm = 2.0, createdBy = "operario@demo.cl",
            clientId = "already-closed", measuredAt = 800L
        )
        val alert = database.alertDao().findByMeasurementId(originalId)!!
        repository.registerCorrectiveAction(
            alertId = alert.id, description = "Se corrigió la dosificación",
            responsible = "operario@demo.cl", verifiedPpm = 4.0,
            evidenceSource = "Sin evidencia", evidenceUri = null, role = UserRole.OPERARIO
        ) shouldBe true
        repository.validateLatestAction(alert.id, "supervisor@demo.cl", UserRole.SUPERVISOR).success shouldBe true

        val secondAttempt = repository.validateLatestAction(alert.id, "supervisor@demo.cl", UserRole.SUPERVISOR)

        secondAttempt.success shouldBe false
        secondAttempt.message shouldBe "La alerta ya está cerrada."
    }

    @Test
    fun `high chlorine measurement creates excessive critical alert`() = runBlocking {
        val id = repository.saveMeasurement(
            farm = "Granja Sur", shed = "Galpón 3", pointCode = "S-03",
            location = "Salida", chlorinePpm = 6.5, createdBy = "operario@demo.cl",
            clientId = "high-critical", measuredAt = 900L
        )

        val alert = database.alertDao().findByMeasurementId(id)
        alert?.issue shouldBe "Cloro excesivo"
        alert?.severity shouldBe "CRÍTICA"
        alert?.status shouldBe "ABIERTA"
    }

    @Test
    fun `registering action with abnormal verification stores second alert and evidence`() = runBlocking {
        val originalId = repository.saveMeasurement(
            farm = "Granja Norte", shed = "Galpón 1", pointCode = "N-01",
            location = "Entrada", chlorinePpm = 2.0, createdBy = "operario@demo.cl",
            clientId = "evidence-original", measuredAt = 910L
        )
        val originalAlert = database.alertDao().findByMeasurementId(originalId)!!

        repository.registerCorrectiveAction(
            alertId = originalAlert.id,
            description = "Se reemplazó el dosificador",
            responsible = "operario@demo.cl",
            verifiedPpm = 6.2,
            evidenceSource = "Fotografía",
            evidenceUri = "content://evidence/photo-1",
            role = UserRole.OPERARIO
        ) shouldBe true

        val measurements = database.measurementDao().observeAll().first()
        measurements.size shouldBe 2
        val verification = measurements.first { it.clientId != "evidence-original" }
        verification.status shouldBe "CRITICO"
        val verificationAlert = database.alertDao().findByMeasurementId(verification.id)
        verificationAlert?.issue shouldBe "Cloro excesivo"
        val action = database.correctiveActionDao().latestForAlert(originalAlert.id)!!
        action.evidenceSource shouldBe "Fotografía"
        action.evidenceUri shouldBe "content://evidence/photo-1"
        val events = database.syncQueueDao().pending()
        val actionEvent = events.first { it.eventType == ChlorineRepository.EVENT_ACTION }
        actionEvent.payloadJson.contains("\"evidenceAvailable\":true") shouldBe true
    }

    @Test
    fun `supervisor validation reports missing alert without scheduling sync`() = runBlocking {
        val result = repository.validateLatestAction(999L, "supervisor@demo.cl", UserRole.SUPERVISOR)

        result.success shouldBe false
        result.message shouldBe "No se encontró la alerta."
        verify(exactly = 0) { SyncScheduler.enqueue(context) }
    }

    @Test
    fun `supervisor validation requires a corrective action`() = runBlocking {
        val measurementId = repository.saveMeasurement(
            farm = "Granja Norte", shed = "Galpón 1", pointCode = "N-02",
            location = "Bebedero", chlorinePpm = 2.0, createdBy = "operario@demo.cl",
            clientId = "without-action", measuredAt = 920L, queueForSync = false
        )
        val alert = database.alertDao().findByMeasurementId(measurementId)!!

        val result = repository.validateLatestAction(alert.id, "supervisor@demo.cl", UserRole.SUPERVISOR)

        result.success shouldBe false
        result.message shouldBe "Primero registra una acción correctiva."
        database.alertDao().findById(alert.id)?.status shouldBe "ABIERTA"
    }

    @Test
    fun `supervisor cannot validate an action that is no longer pending`() = runBlocking {
        val measurementId = repository.saveMeasurement(
            farm = "Granja Norte", shed = "Galpón 1", pointCode = "N-03",
            location = "Bebedero", chlorinePpm = 2.0, createdBy = "operario@demo.cl",
            clientId = "action-not-pending", measuredAt = 930L, queueForSync = false
        )
        val alert = database.alertDao().findByMeasurementId(measurementId)!!
        val actionId = database.correctiveActionDao().insert(
            cl.duoc.clorocontrol.data.local.CorrectiveActionEntity(
                clientId = "already-validated-action", alertId = alert.id,
                description = "Acción ya revisada", responsible = "operario@demo.cl",
                createdAt = 930L, verifiedPpm = 3.5, status = "VALIDADA",
                validatedBy = "otro-supervisor@demo.cl"
            )
        )

        val result = repository.validateLatestAction(alert.id, "supervisor@demo.cl", UserRole.SUPERVISOR)

        result.success shouldBe false
        result.message shouldBe "La última acción ya fue validada o no está pendiente."
        database.alertDao().findById(alert.id)?.status shouldBe "ABIERTA"
        database.correctiveActionDao().latestForAlert(alert.id)?.id shouldBe actionId
    }

    @Test
    fun `ensure seed data leaves existing measurements untouched`() = runBlocking {
        repository.saveMeasurement(
            farm = "Granja Sur", shed = "Galpón 2", pointCode = "S-01",
            location = "Bebedero", chlorinePpm = 3.5, createdBy = "operario@demo.cl",
            clientId = "existing-before-seed", measuredAt = 940L, queueForSync = false
        )

        repository.ensureSeedData()

        database.measurementDao().count() shouldBe 1
        database.measurementDao().findByClientId("existing-before-seed")?.farm shouldBe "Granja Sur"
    }

    @Test
    fun `successful action validation queues update and requests sync`() = runBlocking {
        val measurementId = repository.saveMeasurement(
            farm = "Granja Norte", shed = "Galpón 1", pointCode = "N-04",
            location = "Entrada", chlorinePpm = 2.0, createdBy = "operario@demo.cl",
            clientId = "successful-validation", measuredAt = 950L
        )
        val alert = database.alertDao().findByMeasurementId(measurementId)!!
        repository.registerCorrectiveAction(
            alertId = alert.id, description = "Se normalizó el nivel de cloro",
            responsible = "operario@demo.cl", verifiedPpm = 4.0,
            evidenceSource = "Sin evidencia", evidenceUri = null, role = UserRole.OPERARIO
        )
        every { SyncScheduler.enqueue(any()) } just Runs

        val result = repository.validateLatestAction(alert.id, "supervisor@demo.cl", UserRole.SUPERVISOR)

        result.success shouldBe true
        val update = database.syncQueueDao().pending().last()
        update.eventType shouldBe ChlorineRepository.EVENT_ACTION_UPDATE
        update.payloadJson.contains("supervisor@demo.cl") shouldBe true
        verify(atLeast = 1) { SyncScheduler.enqueue(context) }
    }

}
