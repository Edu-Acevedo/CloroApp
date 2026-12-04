package cl.duoc.clorocontrol.ui.viewmodel

import io.kotest.matchers.collections.shouldContainExactly
import org.junit.jupiter.api.Test

class PointsForFarmTest {
    @Test fun `north farm returns its four points`() {
        pointsForFarm("Granja Norte").shouldContainExactly("N-01", "N-02", "N-03", "N-04")
    }
    @Test fun `central farm returns its four points`() {
        pointsForFarm("Granja Central").shouldContainExactly("C-01", "C-02", "C-03", "C-04")
    }
    @Test fun `south farm returns its four points`() {
        pointsForFarm("Granja Sur").shouldContainExactly("S-01", "S-02", "S-03", "S-04")
    }
    @Test fun `unknown farm returns no points`() {
        pointsForFarm("Otra granja").shouldContainExactly(emptyList())
    }
}
