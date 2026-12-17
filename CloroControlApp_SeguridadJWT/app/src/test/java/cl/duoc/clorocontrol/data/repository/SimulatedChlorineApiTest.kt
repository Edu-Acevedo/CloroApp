package cl.duoc.clorocontrol.data.repository

import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class SimulatedChlorineApiTest {
    @Test fun `initial dataset contains twelve measurements`() {
        SimulatedChlorineApi.fetchInitialMeasurements().size shouldBe 12
    }

    @Test fun `initial dataset covers three farms and four points each`() {
        val data = SimulatedChlorineApi.fetchInitialMeasurements()
        data.map { it.farm }.distinct().toSet() shouldBe setOf("Granja Norte", "Granja Central", "Granja Sur")
        data.groupBy { it.farm }.values.forEach { it.size shouldBe 4 }
    }

    @Test fun `point codes are unique and have expected farm prefixes`() {
        val data = SimulatedChlorineApi.fetchInitialMeasurements()
        data.map { it.pointCode }.distinct().size shouldBe data.size
        data.map { it.pointCode.first() }.toSet() shouldContainAll setOf('N', 'C', 'S')
    }

    @Test fun `sample values and ages are nonnegative`() {
        SimulatedChlorineApi.fetchInitialMeasurements().forEach {
            (it.chlorinePpm >= 0.0) shouldBe true
            (it.ageMinutes >= 0L) shouldBe true
            it.location.isNotBlank() shouldBe true
        }
    }

    @Test fun `sample measurements remain deterministic across calls`() {
        SimulatedChlorineApi.fetchInitialMeasurements() shouldBe SimulatedChlorineApi.fetchInitialMeasurements()
    }
}
