package cl.duoc.clorocontrol.model

enum class UserRole(val label: String) {
    OPERARIO("Operario"),
    SUPERVISOR("Supervisor"),
    JEFATURA("Jefatura"),
    AUDITOR("Auditor");

    companion object {
        fun fromName(value: String?): UserRole? = entries.firstOrNull { it.name == value }

        fun fromDemoEmail(email: String): UserRole? = DemoAccounts.find(email)?.role
    }
}

data class DemoAccount(
    val email: String,
    val role: UserRole,
    val assignedFarms: Set<String>
)

/** 20 cuentas ficticias de referencia: cinco por cada uno de los cuatro roles. */
object DemoAccounts {
    private val allFarms = setOf("Granja Norte", "Granja Central", "Granja Sur")

    val accounts: List<DemoAccount> = listOf(
        DemoAccount("operario@demo.cl", UserRole.OPERARIO, allFarms),
        DemoAccount("operario02@demo.cl", UserRole.OPERARIO, allFarms),
        DemoAccount("operario03@demo.cl", UserRole.OPERARIO, setOf("Granja Norte")),
        DemoAccount("operario04@demo.cl", UserRole.OPERARIO, setOf("Granja Sur")),
        DemoAccount("operario05@demo.cl", UserRole.OPERARIO, setOf("Granja Central")),

        DemoAccount("supervisor@demo.cl", UserRole.SUPERVISOR, allFarms),
        DemoAccount("supervisor02@demo.cl", UserRole.SUPERVISOR, setOf("Granja Central")),
        DemoAccount("supervisor03@demo.cl", UserRole.SUPERVISOR, setOf("Granja Sur")),
        DemoAccount("supervisor04@demo.cl", UserRole.SUPERVISOR, setOf("Granja Norte")),
        DemoAccount("supervisor05@demo.cl", UserRole.SUPERVISOR, setOf("Granja Central", "Granja Sur")),

        DemoAccount("jefatura@demo.cl", UserRole.JEFATURA, allFarms),
        DemoAccount("jefatura02@demo.cl", UserRole.JEFATURA, allFarms),
        DemoAccount("jefatura03@demo.cl", UserRole.JEFATURA, allFarms),
        DemoAccount("jefatura04@demo.cl", UserRole.JEFATURA, allFarms),
        DemoAccount("jefatura05@demo.cl", UserRole.JEFATURA, allFarms),

        DemoAccount("auditor@demo.cl", UserRole.AUDITOR, allFarms),
        DemoAccount("auditor02@demo.cl", UserRole.AUDITOR, setOf("Granja Norte")),
        DemoAccount("auditor03@demo.cl", UserRole.AUDITOR, setOf("Granja Central")),
        DemoAccount("auditor04@demo.cl", UserRole.AUDITOR, setOf("Granja Sur")),
        DemoAccount("auditor05@demo.cl", UserRole.AUDITOR, allFarms)
    )

    fun find(email: String): DemoAccount? =
        accounts.firstOrNull { it.email == email.trim().lowercase() }
}

/** Sesión emitida por User Service y persistida en DataStore. */
data class UserSession(
    val email: String,
    val role: UserRole,
    val token: String = "",
    val assignedFarms: Set<String> = DemoAccounts.find(email)?.assignedFarms
        ?: RolePolicy.forRole(role).defaultAssignedFarms,
    val canRegisterMeasurements: Boolean = RolePolicy.forRole(role).canRegisterMeasurements,
    val canRegisterActions: Boolean = RolePolicy.forRole(role).canRegisterActions,
    val canValidateActions: Boolean = RolePolicy.forRole(role).canValidateActions
) {
    fun canAccessFarm(farm: String): Boolean = farm in assignedFarms
}
