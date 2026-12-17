package cl.duoc.clorocontrol.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import cl.duoc.clorocontrol.model.RolePolicy
import cl.duoc.clorocontrol.model.UserRole
import cl.duoc.clorocontrol.model.UserSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore by preferencesDataStore(name = "clorocontrol_session")

class SessionStore(private val context: Context) {
    private val emailKey = stringPreferencesKey("email")
    private val roleKey = stringPreferencesKey("role")
    private val tokenKey = stringPreferencesKey("access_token")
    private val assignedFarmsKey = stringPreferencesKey("assigned_farms")
    private val canRegisterMeasurementsKey = booleanPreferencesKey("can_register_measurements")
    private val canRegisterActionsKey = booleanPreferencesKey("can_register_actions")
    private val canValidateActionsKey = booleanPreferencesKey("can_validate_actions")

    /** Expuesto para el interceptor de OkHttp; nunca se guarda el token en código fuente. */
    val token: Flow<String?> = context.sessionDataStore.data.map { it[tokenKey] }

    val session: Flow<UserSession?> = context.sessionDataStore.data.map { preferences ->
        val email = preferences[emailKey]
        val role = UserRole.fromName(preferences[roleKey])
        val token = preferences[tokenKey]
        if (email != null && role != null && !token.isNullOrBlank()) {
            val farms = preferences[assignedFarmsKey]?.let { storedFarms ->
                storedFarms.split('|')
                    .map(String::trim)
                    .filter(String::isNotBlank)
                    .toSet()
            } ?: RolePolicy.forRole(role).defaultAssignedFarms
            UserSession(
                email = email,
                role = role,
                token = token,
                assignedFarms = farms,
                canRegisterMeasurements = preferences[canRegisterMeasurementsKey] ?: RolePolicy.forRole(role).canRegisterMeasurements,
                canRegisterActions = preferences[canRegisterActionsKey] ?: RolePolicy.forRole(role).canRegisterActions,
                canValidateActions = preferences[canValidateActionsKey] ?: RolePolicy.forRole(role).canValidateActions
            )
        } else null
    }

    suspend fun saveSession(session: UserSession) {
        require(session.token.isNotBlank()) { "El servidor no entregó un token de autenticación." }
        context.sessionDataStore.edit { preferences ->
            preferences[emailKey] = session.email
            preferences[roleKey] = session.role.name
            preferences[tokenKey] = session.token
            preferences[assignedFarmsKey] = session.assignedFarms.joinToString("|")
            preferences[canRegisterMeasurementsKey] = session.canRegisterMeasurements
            preferences[canRegisterActionsKey] = session.canRegisterActions
            preferences[canValidateActionsKey] = session.canValidateActions
        }
    }

    suspend fun clearSession() {
        context.sessionDataStore.edit { preferences ->
            preferences.remove(emailKey)
            preferences.remove(roleKey)
            preferences.remove(tokenKey)
            preferences.remove(assignedFarmsKey)
            preferences.remove(canRegisterMeasurementsKey)
            preferences.remove(canRegisterActionsKey)
            preferences.remove(canValidateActionsKey)
        }
    }
}
