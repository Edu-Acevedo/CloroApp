package cl.duoc.clorocontrol.data.remote.dto

/** Solicitud de autenticación enviada al User Service. */
data class LoginRequestDto(
    val email: String,
    val password: String
)

data class RemoteUserDto(
    val id: Long,
    val email: String,
    val role: String,
    val assignedFarms: Set<String> = emptySet(),
    val canRegisterMeasurements: Boolean = false,
    val canRegisterActions: Boolean = false,
    val canValidateActions: Boolean = false,
    val active: Boolean = true,
    val createdAt: Long? = null,
    val updatedAt: Long? = null
)

data class AuthResponseDto(
    val token: String,
    val tokenType: String = "Bearer",
    val expiresInSeconds: Long,
    val user: RemoteUserDto
)

/** Contrato compartido con Measurement Service. Los nombres coinciden con el DTO Java. */
data class MeasurementRequestDto(
    val clientId: String,
    val farm: String,
    val shed: String,
    val pointCode: String,
    val location: String,
    val chlorinePpm: Double,
    val measuredAt: Long,
    val status: String,
    val createdBy: String
)

data class MeasurementResponseDto(
    val id: Long,
    val clientId: String,
    val farm: String,
    val shed: String,
    val pointCode: String,
    val location: String,
    val chlorinePpm: Double,
    val measuredAt: Long,
    val status: String,
    val createdBy: String,
    val receivedAt: Long? = null,
    val updatedAt: Long? = null
)

/** Contrato compartido con Corrective Action Service. */
data class CorrectiveActionRequestDto(
    val clientId: String,
    val measurementClientId: String,
    val verificationMeasurementClientId: String? = null,
    val description: String,
    val responsible: String,
    val createdAt: Long,
    val verifiedPpm: Double,
    val evidenceSource: String,
    val evidenceAvailable: Boolean,
    val status: String,
    val validatedBy: String? = null,
    val farm: String? = null
)

data class CorrectiveActionResponseDto(
    val id: Long,
    val clientId: String,
    val measurementClientId: String,
    val verificationMeasurementClientId: String? = null,
    val description: String,
    val responsible: String,
    val createdAt: Long,
    val verifiedPpm: Double,
    val evidenceSource: String,
    val evidenceAvailable: Boolean,
    val status: String,
    val validatedBy: String? = null,
    val receivedAt: Long? = null,
    val updatedAt: Long? = null,
    val farm: String? = null
)

/** Respuesta de JSONPlaceholder; es un servicio externo usado para demostrar Retrofit. */
data class ExternalPostDto(
    val userId: Int,
    val id: Int,
    val title: String,
    val body: String
)
