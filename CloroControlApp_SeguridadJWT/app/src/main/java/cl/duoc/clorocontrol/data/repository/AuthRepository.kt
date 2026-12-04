package cl.duoc.clorocontrol.data.repository

import cl.duoc.clorocontrol.data.remote.UserApi
import cl.duoc.clorocontrol.data.remote.dto.LoginRequestDto
import cl.duoc.clorocontrol.model.UserRole
import cl.duoc.clorocontrol.model.UserSession

/** Encapsula el acceso remoto de autenticación y adapta la respuesta a la sesión Android. */
class AuthRepository(
    private val userApi: UserApi
) {
    suspend fun signIn(email: String, password: String): UserSession {
        val response = userApi.login(LoginRequestDto(email = email, password = password))
        val remoteUser = response.user
        val role = UserRole.fromName(remoteUser.role)
            ?: throw IllegalStateException("El servidor devolvió un rol no reconocido: ${remoteUser.role}.")
        if (!remoteUser.active) {
            throw IllegalStateException("La cuenta se encuentra desactivada. Contacta a Jefatura.")
        }
        if (response.token.isBlank()) {
            throw IllegalStateException("El servidor no entregó un token de autenticación.")
        }
        return UserSession(
            email = remoteUser.email,
            role = role,
            token = response.token,
            assignedFarms = remoteUser.assignedFarms,
            canRegisterMeasurements = remoteUser.canRegisterMeasurements,
            canRegisterActions = remoteUser.canRegisterActions,
            canValidateActions = remoteUser.canValidateActions
        )
    }
}
