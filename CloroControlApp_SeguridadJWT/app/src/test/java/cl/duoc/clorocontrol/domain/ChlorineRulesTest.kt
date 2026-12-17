package cl.duoc.clorocontrol.domain

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class ChlorineRulesTest {
    @Test
    fun `normal range includes both limits`() {
        ChlorineRules.status(3.00) shouldBe ChlorineStatus.NORMAL
        ChlorineRules.status(5.00) shouldBe ChlorineStatus.NORMAL
    }

    @Test
    fun `warning range includes lower and upper thresholds`() {
        ChlorineRules.status(2.00) shouldBe ChlorineStatus.ADVERTENCIA
        ChlorineRules.status(2.99) shouldBe ChlorineStatus.ADVERTENCIA
        ChlorineRules.status(5.01) shouldBe ChlorineStatus.ADVERTENCIA
        ChlorineRules.status(6.00) shouldBe ChlorineStatus.ADVERTENCIA
    }

    @Test
    fun `critical range is below two or above six ppm`() {
        ChlorineRules.status(1.99) shouldBe ChlorineStatus.CRITICO
        ChlorineRules.status(6.01) shouldBe ChlorineStatus.CRITICO
        ChlorineRules.status(0.00) shouldBe ChlorineStatus.CRITICO
        ChlorineRules.status(10.00) shouldBe ChlorineStatus.CRITICO
        ChlorineRules.status(12.50) shouldBe ChlorineStatus.CRITICO
    }

    @Test
    fun `low and high deviations have different issue labels`() {
        ChlorineRules.issue(2.50) shouldBe "Cloro insuficiente"
        ChlorineRules.issue(5.50) shouldBe "Cloro excesivo"
    }

    @Test
    fun `severity maps every status`() {
        ChlorineRules.severity(3.50) shouldBe "NORMAL"
        ChlorineRules.severity(2.50) shouldBe "ADVERTENCIA"
        ChlorineRules.severity(1.50) shouldBe "CRÍTICA"
    }

    @Test
    fun `only normal verification closes an alert`() {
        ChlorineRules.canCloseAlert(3.00) shouldBe true
        ChlorineRules.canCloseAlert(4.00) shouldBe true
        ChlorineRules.canCloseAlert(5.00) shouldBe true
        ChlorineRules.canCloseAlert(2.99) shouldBe false
        ChlorineRules.canCloseAlert(5.01) shouldBe false
    }
}
