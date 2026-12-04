
package cl.duoc.clorocontrol.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.duoc.clorocontrol.model.UserSession

@Composable
fun ProfileScreen(session: UserSession) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Mi perfil",
            style = MaterialTheme.typography.headlineMedium
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    text = "Información del usuario",
                    style = MaterialTheme.typography.titleLarge
                )

                Text("Correo electrónico:")
                Text(
                    text = session.email,
                    style = MaterialTheme.typography.bodyLarge
                )

                Text("Rol:")
                Text(
                    text = session.role.label,
                    style = MaterialTheme.typography.bodyLarge
                )

                Text("Granjas asignadas:")
                Text(
                    text = session.assignedFarms.joinToString(),
                    style = MaterialTheme.typography.bodyLarge
                )

            }
        }

        Text(
            text = "Bienvenido a CloroControl",
            style = MaterialTheme.typography.titleMedium
        )
    }
}