package cl.duoc.clorocontrol.model

/**
 * Define las capacidades asociadas a cada rol del sistema, incluido el acceso de solo lectura del Auditor.
 * Mantiene las reglas de permisos fuera de la interfaz y de los repositorios.
 * La resolución devuelve una implementación concreta, permitiendo polimorfismo
 * sin cambiar los nombres de roles que ya utiliza el backend.
 */
abstract class RolePolicy {
    abstract val defaultAssignedFarms: Set<String>
    abstract val canRegisterMeasurements: Boolean
    abstract val canRegisterActions: Boolean
    abstract val canValidateActions: Boolean

    protected val allFarms: Set<String>
        get() = setOf("Granja Norte", "Granja Central", "Granja Sur")

    private class OperarioPolicy : RolePolicy() {
        override val defaultAssignedFarms = setOf("Granja Norte")
        override val canRegisterMeasurements = true
        override val canRegisterActions = true
        override val canValidateActions = false
    }

    private class SupervisorPolicy : RolePolicy() {
        override val defaultAssignedFarms = setOf("Granja Norte")
        override val canRegisterMeasurements = true
        override val canRegisterActions = true
        override val canValidateActions = true
    }

    private class AuditorPolicy : RolePolicy() {
        override val defaultAssignedFarms: Set<String>
            get() = allFarms
        override val canRegisterMeasurements = false
        override val canRegisterActions = false
        override val canValidateActions = false
    }

    private class JefaturaPolicy : RolePolicy() {
        override val defaultAssignedFarms: Set<String>
            get() = allFarms
        override val canRegisterMeasurements = false
        override val canRegisterActions = false
        override val canValidateActions = false
    }

    companion object {
        private val operario = OperarioPolicy()
        private val supervisor = SupervisorPolicy()
        private val jefatura = JefaturaPolicy()
        private val auditor = AuditorPolicy()

        /** Selecciona la política concreta según el rol autenticado. */
        fun forRole(role: UserRole): RolePolicy = when (role) {
            UserRole.OPERARIO -> operario
            UserRole.SUPERVISOR -> supervisor
            UserRole.JEFATURA -> jefatura
            UserRole.AUDITOR -> auditor
        }
    }
}
