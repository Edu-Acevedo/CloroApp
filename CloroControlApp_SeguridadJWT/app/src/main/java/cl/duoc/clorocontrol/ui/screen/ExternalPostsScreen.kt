package cl.duoc.clorocontrol.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.clorocontrol.data.repository.ExternalPostsRepository
import cl.duoc.clorocontrol.ui.viewmodel.ExternalPostsViewModel
import cl.duoc.clorocontrol.ui.viewmodel.viewModelFactory

/**
 * Pantalla de información complementaria.
 * Mantiene la consulta Retrofit a la fuente externa, pero presenta un resumen
 * limpio en lugar de exponer las publicaciones de demostración de JSONPlaceholder.
 */
@Composable
fun ExternalPostsScreen(repository: ExternalPostsRepository) {
    val viewModel: ExternalPostsViewModel = viewModel(
        factory = viewModelFactory { ExternalPostsViewModel(repository) }
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Información complementaria",
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            text = "Consulta de información de referencia para comprobar la conectividad de CloroControl. " +
                "Estos datos son demostrativos y no modifican las mediciones ni las acciones correctivas.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Estado de la consulta",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = when {
                        state.error != null -> "No fue posible obtener información"
                        state.isLoading -> "Consultando información..."
                        state.posts.isNotEmpty() -> "Consulta completada"
                        else -> "Esperando información"
                    },
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Registros recibidos: ${state.posts.size}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "La información se obtiene desde un servicio de referencia independiente de las bases de datos de CloroControl.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = viewModel::loadPosts,
                enabled = !state.isLoading
            ) {
                Text("Actualizar información")
            }
        }

        when {
            state.isLoading && state.posts.isEmpty() -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                    Text(
                        text = "Consultando fuente de información...",
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            }

            state.error != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    state.error?.let { errorMessage ->
                        Text(
                            text = errorMessage,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Button(
                        onClick = viewModel::loadPosts,
                        modifier = Modifier.padding(top = 12.dp)
                    ) {
                        Text("Reintentar")
                    }
                }
            }

            state.posts.isNotEmpty() -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Información recibida correctamente",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "CloroControl recibió ${state.posts.size} registros desde la fuente externa.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            else -> {
                Text(
                    text = "Aún no hay información disponible. Pulsa actualizar para realizar la consulta.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
