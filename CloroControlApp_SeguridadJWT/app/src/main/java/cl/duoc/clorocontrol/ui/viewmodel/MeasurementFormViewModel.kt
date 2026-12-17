package cl.duoc.clorocontrol.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.clorocontrol.data.repository.ChlorineRepository
import cl.duoc.clorocontrol.domain.ChlorineRules
import cl.duoc.clorocontrol.domain.FormValidators
import cl.duoc.clorocontrol.model.UserSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private val allFarms = listOf("Granja Norte", "Granja Central", "Granja Sur")
fun pointsForFarm(farm: String): List<String> = when (farm) {
    "Granja Norte" -> listOf("N-01", "N-02", "N-03", "N-04")
    "Granja Central" -> listOf("C-01", "C-02", "C-03", "C-04")
    "Granja Sur" -> listOf("S-01", "S-02", "S-03", "S-04")
    else -> emptyList()
}

data class MeasurementFormUiState(
    val farm: String = "Granja Norte",
    val shed: String = "Galpón 1",
    val pointCode: String = "N-01",
    val location: String = "",
    val chlorineValue: String = "",
    val farmError: String? = null,
    val shedError: String? = null,
    val pointError: String? = null,
    val locationError: String? = null,
    val locationMessage: String? = null,
    val locationMessageIsError: Boolean = false,
    val chlorineError: String? = null,
    val formMessage: String? = null,
    val saved: Boolean = false,
    val isSaving: Boolean = false,
    val alertNotificationTitle: String? = null,
    val alertNotificationMessage: String? = null,
    val alertNotificationEventId: Long = 0L
)

class MeasurementFormViewModel(
    private val repository: ChlorineRepository,
    private val session: UserSession
) : ViewModel() {
    val availableFarms: List<String> = allFarms.filter { session.canAccessFarm(it) }

    private val _uiState = MutableStateFlow(
        MeasurementFormUiState(
            farm = availableFarms.firstOrNull() ?: "Granja Norte",
            pointCode = pointsForFarm(availableFarms.firstOrNull() ?: "Granja Norte").first()
        )
    )
    val uiState: StateFlow<MeasurementFormUiState> = _uiState.asStateFlow()

    fun onFarmChange(value: String) {
        val error = FormValidators.validateFarm(value, availableFarms)
        if (error != null) {
            _uiState.update { it.copy(farm = value, farmError = error, saved = false) }
            return
        }
        _uiState.update {
            it.copy(
                farm = value,
                pointCode = pointsForFarm(value).first(),
                farmError = null,
                pointError = null,
                saved = false,
                alertNotificationTitle = null,
                alertNotificationMessage = null,
                alertNotificationEventId = 0L
            )
        }
    }

    fun onShedChange(value: String) = _uiState.update { it.copy(shed = value, shedError = null, saved = false) }
    fun onPointChange(value: String) = _uiState.update { it.copy(pointCode = value, pointError = null, saved = false) }
    fun onLocationChange(value: String) = _uiState.update {
        it.copy(
            location = value,
            locationError = null,
            locationMessage = null,
            locationMessageIsError = false,
            saved = false
        )
    }

    fun onDeviceLocationReceived(latitude: Double, longitude: Double, provider: String?) {
        val source = if (provider.equals("gps", ignoreCase = true)) "GPS" else "Ubicación de red"
        val coordinates = "$source: %.6f, %.6f".format(java.util.Locale.US, latitude, longitude)
        _uiState.update {
            it.copy(
                location = coordinates,
                locationError = null,
                locationMessage = "Ubicación obtenida desde el dispositivo (GPS o red).",
                locationMessageIsError = false,
                saved = false
            )
        }
    }

    fun onLocationError(message: String) = _uiState.update {
        it.copy(locationMessage = message, locationMessageIsError = true, saved = false)
    }
    fun onChlorineChange(value: String) = _uiState.update {
        it.copy(chlorineValue = value, chlorineError = null, formMessage = null, saved = false)
    }

    fun save() {
        if (!session.canRegisterMeasurements) {
            _uiState.update { it.copy(formMessage = "El perfil ${session.role.label} tiene permisos de consulta, no de registro.", saved = false) }
            return
        }
        val state = _uiState.value
        val farmError = FormValidators.validateFarm(state.farm, availableFarms)
        val shedError = FormValidators.validateShed(state.shed)
        val pointError = FormValidators.validatePoint(state.pointCode, pointsForFarm(state.farm))
        val locationError = FormValidators.validateLocation(state.location)
        val chlorineError = FormValidators.validatePpm(state.chlorineValue)

        if (farmError != null || shedError != null || pointError != null || locationError != null || chlorineError != null) {
            _uiState.update {
                it.copy(
                    farmError = farmError,
                    shedError = shedError,
                    pointError = pointError,
                    locationError = locationError,
                    chlorineError = chlorineError,
                    formMessage = null,
                    saved = false
                )
            }
            return
        }

        val chlorine = requireNotNull(FormValidators.parsePpm(state.chlorineValue))
        _uiState.update { it.copy(isSaving = true, formMessage = null, saved = false) }
        viewModelScope.launch {
            runCatching {
                repository.saveMeasurement(
                    farm = state.farm,
                    shed = state.shed,
                    pointCode = state.pointCode,
                    location = state.location,
                    chlorinePpm = chlorine,
                    createdBy = session.email
                )
            }.onSuccess {
                val status = ChlorineRules.status(chlorine)
                val isAlert = status != cl.duoc.clorocontrol.domain.ChlorineStatus.NORMAL
                val notificationTitle = if (isAlert) {
                    "Alerta ${ChlorineRules.severity(chlorine)} de cloro"
                } else null
                val notificationMessage = if (isAlert) {
                    "${ChlorineRules.issue(chlorine)} en ${state.farm} · ${state.pointCode}: " +
                        "${"%.2f".format(java.util.Locale.US, chlorine)} ppm"
                } else null
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        saved = true,
                        formMessage = "Medición guardada localmente. Estado: ${status.label}. Se sincronizará cuando haya conexión.",
                        alertNotificationTitle = notificationTitle,
                        alertNotificationMessage = notificationMessage,
                        alertNotificationEventId = if (isAlert) System.currentTimeMillis() else 0L
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(isSaving = false, saved = false, formMessage = error.message ?: "No se pudo guardar la medición.")
                }
            }
        }
    }
}
