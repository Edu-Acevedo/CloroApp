package cl.duoc.clorocontrol.model

import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class UserSessionTest {
    @Test
    fun `operator can access assigned farm and can register but cannot validate`() {
        val session = UserSession("operario03@demo.cl", UserRole.OPERARIO)
        session.canAccessFarm("Granja Norte") shouldBe true
        session.canAccessFarm("Granja Sur") shouldBe false
        session.canRegisterMeasurements shouldBe true
        session.canRegisterActions shouldBe true
        session.canValidateActions shouldBe false
    }

    @Test
    fun `supervisor can validate and uses assigned demo farms`() {
        val session = UserSession("supervisor@demo.cl", UserRole.SUPERVISOR)
        session.assignedFarms shouldBe setOf("Granja Norte", "Granja Central", "Granja Sur")
        session.canValidateActions shouldBe true
    }

    @Test
    fun `demo dataset has twenty accounts distributed across four roles`() {
        DemoAccounts.accounts.size shouldBe 20
        DemoAccounts.accounts.count { it.role == UserRole.OPERARIO } shouldBe 5
        DemoAccounts.accounts.count { it.role == UserRole.SUPERVISOR } shouldBe 5
        DemoAccounts.accounts.count { it.role == UserRole.JEFATURA } shouldBe 5
        DemoAccounts.accounts.count { it.role == UserRole.AUDITOR } shouldBe 5
        UserRole.fromDemoEmail("operario03@demo.cl") shouldBe UserRole.OPERARIO
        DemoAccounts.find(" OPERARIO03@DEMO.CL ")?.email shouldBe "operario03@demo.cl"
    }

    @Test
    fun `jefatura has read only permissions`() {
        val session = UserSession("jefatura@demo.cl", UserRole.JEFATURA)
        session.canRegisterMeasurements shouldBe false
        session.canRegisterActions shouldBe false
        session.canValidateActions shouldBe false
        session.assignedFarms shouldContain "Granja Sur"
    }

    @Test
    fun `auditor has read only permissions and assigned farms`() {
        val session = UserSession("auditor@demo.cl", UserRole.AUDITOR)
        session.canRegisterMeasurements shouldBe false
        session.canRegisterActions shouldBe false
        session.canValidateActions shouldBe false
        session.assignedFarms shouldContain "Granja Sur"
        UserRole.fromDemoEmail("auditor@demo.cl") shouldBe UserRole.AUDITOR
    }

    @Test
    fun `unknown role name returns null`() {
        UserRole.fromName("ADMIN") shouldBe null
        UserRole.fromName(null) shouldBe null
    }
}
