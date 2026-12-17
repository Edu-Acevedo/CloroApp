package cl.duoc.clorocontrol.data.remote.dto

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class ApiDtosTest {
    @Test fun `login request preserves credentials exactly`() {
        LoginRequestDto("persona@demo.cl", "clave123") shouldBe LoginRequestDto("persona@demo.cl", "clave123")
    }

    @Test fun `remote user defaults optional permissions and farms safely`() {
        val user = RemoteUserDto(id = 7, email = "u@demo.cl", role = "OPERARIO")
        user.assignedFarms shouldBe null
        user.canRegisterMeasurements shouldBe null
        user.canRegisterActions shouldBe null
        user.canValidateActions shouldBe null
        user.active shouldBe true
        user.createdAt shouldBe null
        user.updatedAt shouldBe null
    }

    @Test fun `auth response defaults bearer token type`() {
        val user = RemoteUserDto(1, "u@demo.cl", "SUPERVISOR")
        AuthResponseDto("jwt", expiresInSeconds = 3600, user = user).tokenType shouldBe "Bearer"
    }

    @Test fun `measurement response permits absent server timestamps`() {
        val dto = MeasurementResponseDto(1, "c1", "Granja Norte", "Galpón 1", "N-01", "Bebedero", 4.0, 10, "NORMAL", "u@demo.cl")
        dto.receivedAt shouldBe null
        dto.updatedAt shouldBe null
        dto.chlorinePpm shouldBe 4.0
    }

    @Test fun `corrective action request supports optional verification and farm`() {
        val dto = CorrectiveActionRequestDto("a1", "m1", description = "Ajuste de dosificación", responsible = "Operario", createdAt = 1, verifiedPpm = 4.0, evidenceSource = "CAMARA", evidenceAvailable = true, status = "PENDIENTE")
        dto.verificationMeasurementClientId shouldBe null
        dto.validatedBy shouldBe null
        dto.farm shouldBe null
    }

    @Test fun `external post dto retains api fields`() {
        ExternalPostDto(2, 9, "Título", "Contenido").let {
            it.userId shouldBe 2
            it.id shouldBe 9
            it.title shouldBe "Título"
            it.body shouldBe "Contenido"
        }
    }
}
