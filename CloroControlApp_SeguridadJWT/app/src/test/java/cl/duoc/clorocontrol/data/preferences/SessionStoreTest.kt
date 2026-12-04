package cl.duoc.clorocontrol.data.preferences

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import cl.duoc.clorocontrol.model.UserRole
import cl.duoc.clorocontrol.model.UserSession
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Comprueba que el JWT y los permisos de sesión persisten mediante DataStore. */
@RunWith(RobolectricTestRunner::class)
@Config(application = SessionStoreTest.TestApplication::class, sdk = [34])
class SessionStoreTest {
    class TestApplication : Application()

    private lateinit var context: Context
    private lateinit var store: SessionStore

    @Before
    fun setUp() = runBlocking {
        context = ApplicationProvider.getApplicationContext()
        store = SessionStore(context)
        store.clearSession()
    }

    @After
    fun tearDown() = runBlocking {
        store.clearSession()
    }

    @Test
    fun `save session persists token role farms and permissions`(): Unit = runBlocking {
        val session = UserSession(
            email = "supervisor@demo.cl",
            role = UserRole.SUPERVISOR,
            token = "jwt-session-test",
            assignedFarms = setOf("Granja Norte", "Granja Sur"),
            canRegisterMeasurements = true,
            canRegisterActions = true,
            canValidateActions = true
        )

        store.saveSession(session)

        store.session.first() shouldBe session
        store.token.first() shouldBe "jwt-session-test"
    }

    @Test
    fun `clear session removes token and user data`(): Unit = runBlocking {
        store.saveSession(
            UserSession(
                email = "operario@demo.cl",
                role = UserRole.OPERARIO,
                token = "jwt-to-clear",
                assignedFarms = setOf("Granja Norte")
            )
        )

        store.clearSession()

        store.session.first() shouldBe null
        store.token.first() shouldBe null
    }

    @Test
    fun `session without token cannot be persisted`():Unit = runBlocking {
        val error = runCatching {
            store.saveSession(UserSession("operario@demo.cl", UserRole.OPERARIO))
        }.exceptionOrNull()

        (error is IllegalArgumentException) shouldBe true
        error?.message shouldBe "El servidor no entregó un token de autenticación."
    }
}
