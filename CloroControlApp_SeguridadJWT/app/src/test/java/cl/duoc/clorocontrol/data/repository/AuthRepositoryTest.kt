package cl.duoc.clorocontrol.data.repository

import cl.duoc.clorocontrol.data.remote.UserApi
import cl.duoc.clorocontrol.data.remote.dto.AuthResponseDto
import cl.duoc.clorocontrol.data.remote.dto.LoginRequestDto
import cl.duoc.clorocontrol.data.remote.dto.RemoteUserDto
import cl.duoc.clorocontrol.model.UserRole
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class AuthRepositoryTest {
    private val api = mockk<UserApi>()
    private val repository = AuthRepository(api)

    private fun response(
        role: String = "OPERARIO",
        active: Boolean = true,
        token: String = "jwt-test",
        farms: Set<String> = setOf("Granja Norte"),
        canMeasurements: Boolean = true,
        canActions: Boolean = true,
        canValidate: Boolean = false
    ) = AuthResponseDto(
        token = token,
        expiresInSeconds = 28_800,
        user = RemoteUserDto(
            id = 12,
            email = "operario@demo.cl",
            role = role,
            assignedFarms = farms,
            canRegisterMeasurements = canMeasurements,
            canRegisterActions = canActions,
            canValidateActions = canValidate,
            active = active
        )
    )

    @Test
    fun `sign in maps server user and token into app session`() = runTest {
        coEvery { api.login(any()) } returns response()

        val session = repository.signIn("operario@demo.cl", "Demo123")

        session.email shouldBe "operario@demo.cl"
        session.role shouldBe UserRole.OPERARIO
        session.token shouldBe "jwt-test"
        session.assignedFarms shouldBe setOf("Granja Norte")
        session.canRegisterMeasurements shouldBe true
        session.canRegisterActions shouldBe true
        session.canValidateActions shouldBe false
        coVerify { api.login(LoginRequestDto("operario@demo.cl", "Demo123")) }
    }

    @Test
    fun `sign in respects supervisor permissions returned by server`() = runTest {
        coEvery { api.login(any()) } returns response(
            role = "SUPERVISOR",
            farms = setOf("Granja Sur", "Granja Central"),
            canMeasurements = true,
            canActions = true,
            canValidate = true
        )

        val session = repository.signIn("supervisor@demo.cl", "Demo123")

        session.role shouldBe UserRole.SUPERVISOR
        session.assignedFarms shouldBe setOf("Granja Sur", "Granja Central")
        session.canValidateActions shouldBe true
    }

    @Test
    fun `sign in uses role policy when backend omits optional permissions`() = runTest {
        coEvery { api.login(any()) } returns AuthResponseDto(
            token = "jwt-auditor",
            expiresInSeconds = 28_800,
            user = RemoteUserDto(
                id = 18,
                email = "auditor@demo.cl",
                role = "AUDITOR"
            )
        )

        val session = repository.signIn("auditor@demo.cl", "Demo123")

        session.role shouldBe UserRole.AUDITOR
        session.assignedFarms shouldBe setOf("Granja Norte", "Granja Central", "Granja Sur")
        session.canRegisterMeasurements shouldBe false
        session.canRegisterActions shouldBe false
        session.canValidateActions shouldBe false
    }

    @Test
    fun `explicit server permission values remain authoritative`() = runTest {
        coEvery { api.login(any()) } returns response(
            role = "SUPERVISOR",
            canMeasurements = false,
            canActions = false,
            canValidate = false
        )

        val session = repository.signIn("supervisor@demo.cl", "Demo123")

        session.canRegisterMeasurements shouldBe false
        session.canRegisterActions shouldBe false
        session.canValidateActions shouldBe false
    }

    @Test
    fun `inactive account is rejected`() = runTest {
        coEvery { api.login(any()) } returns response(active = false)

        val error = runCatching { repository.signIn("operario@demo.cl", "Demo123") }.exceptionOrNull()

        error.shouldBeInstanceOf<IllegalStateException>()
        error?.message shouldBe "La cuenta se encuentra desactivada. Contacta a Jefatura."
    }

    @Test
    fun `unknown role returned by server is rejected`() = runTest {
        coEvery { api.login(any()) } returns response(role = "ADMIN")

        val error = runCatching { repository.signIn("admin@demo.cl", "Demo123") }.exceptionOrNull()

        error.shouldBeInstanceOf<IllegalStateException>()
        error?.message shouldBe "El servidor devolvió un rol no reconocido: ADMIN."
    }

    @Test
    fun `blank token returned by server is rejected`() = runTest {
        coEvery { api.login(any()) } returns response(token = " ")

        val error = runCatching { repository.signIn("operario@demo.cl", "Demo123") }.exceptionOrNull()

        error.shouldBeInstanceOf<IllegalStateException>()
        error?.message shouldBe "El servidor no entregó un token de autenticación."
    }

    @Test
    fun `remote login errors are propagated to caller`() = runTest {
        coEvery { api.login(any()) } throws IllegalStateException("Credenciales incorrectas")

        val error = runCatching { repository.signIn("operario@demo.cl", "incorrecta") }.exceptionOrNull()

        error?.message shouldBe "Credenciales incorrectas"
    }
}
