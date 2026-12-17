package cl.duoc.clorocontrol.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RolePolicyTest {
    @Test
    fun `operario puede registrar pero no validar acciones`() {
        val policy = RolePolicy.forRole(UserRole.OPERARIO)

        assertTrue(policy.canRegisterMeasurements)
        assertTrue(policy.canRegisterActions)
        assertFalse(policy.canValidateActions)
        assertEquals(setOf("Granja Norte"), policy.defaultAssignedFarms)
    }

    @Test
    fun `supervisor puede registrar y validar acciones`() {
        val policy = RolePolicy.forRole(UserRole.SUPERVISOR)

        assertTrue(policy.canRegisterMeasurements)
        assertTrue(policy.canRegisterActions)
        assertTrue(policy.canValidateActions)
    }

    @Test
    fun `jefatura no registra y tiene acceso predeterminado a todas las granjas`() {
        val policy = RolePolicy.forRole(UserRole.JEFATURA)

        assertFalse(policy.canRegisterMeasurements)
        assertFalse(policy.canRegisterActions)
        assertFalse(policy.canValidateActions)
        assertEquals(
            setOf("Granja Norte", "Granja Central", "Granja Sur"),
            policy.defaultAssignedFarms
        )
    }

    @Test
    fun `auditor solo consulta y tiene acceso predeterminado a todas las granjas`() {
        val policy = RolePolicy.forRole(UserRole.AUDITOR)

        assertFalse(policy.canRegisterMeasurements)
        assertFalse(policy.canRegisterActions)
        assertFalse(policy.canValidateActions)
        assertEquals(
            setOf("Granja Norte", "Granja Central", "Granja Sur"),
            policy.defaultAssignedFarms
        )
    }

    @Test
    fun `sesion conserva permisos definidos por la politica del rol`() {
        val operario = UserSession(email = "nuevo@demo.cl", role = UserRole.OPERARIO)
        val supervisor = UserSession(email = "nuevo2@demo.cl", role = UserRole.SUPERVISOR)
        val jefatura = UserSession(email = "nuevo3@demo.cl", role = UserRole.JEFATURA)
        val auditor = UserSession(email = "nuevo4@demo.cl", role = UserRole.AUDITOR)

        assertTrue(operario.canRegisterMeasurements)
        assertFalse(operario.canValidateActions)
        assertTrue(supervisor.canValidateActions)
        assertFalse(jefatura.canRegisterActions)
        assertFalse(auditor.canRegisterMeasurements)
        assertFalse(auditor.canRegisterActions)
        assertFalse(auditor.canValidateActions)
    }
}
