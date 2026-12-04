package cl.duoc.clorocontrol.ui.screen

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.onAllNodesWithText
import cl.duoc.clorocontrol.data.remote.ExternalApi
import cl.duoc.clorocontrol.data.remote.dto.ExternalPostDto
import cl.duoc.clorocontrol.data.repository.ExternalPostsRepository
import java.io.IOException
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals

@RunWith(AndroidJUnit4::class)
class ExternalPostsScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private class FakeExternalApi : ExternalApi {
        var calls = 0
        var failFirstCall = false
        var posts = listOf(ExternalPostDto(1, 1, "publicación de prueba", "contenido de prueba"))

        override suspend fun getPosts(): List<ExternalPostDto> {
            calls++
            if (failFirstCall && calls == 1) throw IOException("sin conexión")
            return posts
        }
    }

    @Test
    fun muestraResumenDeInformacionRecibidaDesdeServicioExterno() {
        val api = FakeExternalApi()
        composeRule.setContent {
            MaterialTheme {
                ExternalPostsScreen(ExternalPostsRepository(api))
            }
        }

        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("Registros recibidos: 1").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Información complementaria").assertIsDisplayed()
        composeRule.onNodeWithText("Consulta completada").assertIsDisplayed()
        composeRule.onNodeWithText("Registros recibidos: 1").assertIsDisplayed()
        composeRule.onNodeWithText("Información recibida correctamente").assertIsDisplayed()
    }

    @Test
    fun botonReintentarVuelveAConsultarElServicioExterno() {
        val api = FakeExternalApi().apply { failFirstCall = true }
        composeRule.setContent {
            MaterialTheme {
                ExternalPostsScreen(ExternalPostsRepository(api))
            }
        }

        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("Reintentar").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Reintentar").performClick()
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("Información recibida correctamente").fetchSemanticsNodes().isNotEmpty()
        }
        assertEquals("El servicio debe consultarse una vez al cargar y otra al reintentar", 2, api.calls)
    }
}
