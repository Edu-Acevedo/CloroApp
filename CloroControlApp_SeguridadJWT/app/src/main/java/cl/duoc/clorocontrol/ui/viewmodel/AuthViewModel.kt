package cl.duoc.clorocontrol.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.clorocontrol.data.preferences.SessionStore
import cl.duoc.clorocontrol.data.repository.AuthRepository
import cl.duoc.clorocontrol.domain.FormValidators
import cl.duoc.clorocontrol.model.UserSession
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val formMessage: String? = null,
    val session: UserSession? = null,
    val hasLoadedSession: Boolean = false,
    val isLoading: Boolean = false
)

class AuthViewModel(
    private val sessionStore: SessionStore,
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionStore.session.collect { session ->
                _uiState.update { it.copy(session = session, hasLoadedSession = true) }
            }
        }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null, formMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null, formMessage = null) }
    }

    /** El acceso se valida en el User Service; Android ya no decide el rol localmente. */
    fun signIn() {
        val current = _uiState.value
        val email = current.email.trim().lowercase()
        val emailError = FormValidators.validateEmail(email)
        val passwordError = FormValidators.validatePassword(current.password)
        if (emailError != null || passwordError != null) {
            _uiState.update {
                it.copy(emailError = emailError, passwordError = passwordError, formMessage = null)
            }
            return
        }

        _uiState.update { it.copy(isLoading = true, formMessage = null) }
        viewModelScope.launch {
            try {
                val session = authRepository.signIn(email, current.password)
                sessionStore.saveSession(session)
                _uiState.update {
                    it.copy(isLoading = false, password = "", formMessage = null)
                }
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                _uiState.update {
                    it.copy(isLoading = false, formMessage = readableError(error))
                }
            }
        }
    }

    fun signOut() {
        viewModelScope.launch { sessionStore.clearSession() }
    }

    private fun readableError(error: Exception): String = when (error) {
        is HttpException -> when (error.code()) {
            401 -> "Correo o contraseña incorrectos. Revisa tus credenciales."
            403 -> "Tu cuenta no tiene permisos para ingresar."
            in 500..599 -> "El servidor de usuarios presenta un problema. Intenta nuevamente."
            else -> {
                val body = runCatching { error.response()?.errorBody()?.string() }.getOrNull()
                val message = runCatching { JSONObject(body.orEmpty()).optString("message") }.getOrNull()
                message?.takeIf { it.isNotBlank() }
                    ?: "No se pudo iniciar sesión (HTTP ${error.code()})."
            }
        }
        is IOException -> "No se pudo conectar con User Service. Comprueba que el servicio 8083 esté ejecutándose y que el dispositivo esté en la misma red."
        else -> error.message ?: "No se pudo iniciar sesión. Intenta nuevamente."
    }
}
