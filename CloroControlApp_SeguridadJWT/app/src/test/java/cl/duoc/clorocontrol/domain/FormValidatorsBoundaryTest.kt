package cl.duoc.clorocontrol.domain

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class FormValidatorsBoundaryTest {
    @Test fun `ppm accepts zero and two decimal places`() {
        FormValidators.validatePpm("0") shouldBe null
        FormValidators.validatePpm("3,50") shouldBe null
        FormValidators.validatePpm("3.50") shouldBe null
    }

    @Test fun `ppm rejects negative infinity and excessive decimals`() {
        FormValidators.validatePpm("-0,1") shouldBe "El valor debe ser un número mayor o igual a 0,00 ppm."
        FormValidators.validatePpm("NaN") shouldBe "Usa un número válido, por ejemplo 3,50."
        FormValidators.validatePpm("Infinity") shouldBe "Usa un número válido, por ejemplo 3,50."
        FormValidators.validatePpm("3,555") shouldBe "Registra el cloro con un máximo de dos decimales."
    }

    @Test fun `email validation trims whitespace and rejects malformed addresses`() {
        FormValidators.validateEmail("  usuario@demo.cl  ") shouldBe null
        (FormValidators.validateEmail("usuario@demo") != null) shouldBe true
        (FormValidators.validateEmail("@demo.cl") != null) shouldBe true
    }

    @Test fun `password minimum length is six`() {
        FormValidators.validatePassword("12345") shouldBe "Debe contener al menos 6 caracteres."
        FormValidators.validatePassword("123456") shouldBe null
    }

    @Test fun `farm and point membership is checked after trimming`() {
        FormValidators.validateFarm(" Granja Norte ", listOf("Granja Norte")) shouldBe null
        FormValidators.validateFarm("Granja Sur", listOf("Granja Norte")) shouldBe "Selecciona una granja asignada."
        FormValidators.validatePoint(" N-01 ", listOf("N-01")) shouldBe null
    }

    @Test fun `shed and location enforce maximum lengths`() {
        FormValidators.validateShed("G".repeat(40)) shouldBe null
        FormValidators.validateShed("G".repeat(41)) shouldBe "El galpón no puede superar 40 caracteres."
        FormValidators.validateLocation("L".repeat(80)) shouldBe null
        FormValidators.validateLocation("L".repeat(81)) shouldBe "La ubicación no puede superar 80 caracteres."
    }

    @Test fun `description enforces minimum and maximum lengths`() {
        FormValidators.validateDescription("1234567") shouldBe "Escribe al menos 8 caracteres para describir la acción."
        FormValidators.validateDescription("12345678") shouldBe null
        FormValidators.validateDescription("x".repeat(500)) shouldBe null
        FormValidators.validateDescription("x".repeat(501)) shouldBe "La descripción no puede superar 500 caracteres."
    }
}
