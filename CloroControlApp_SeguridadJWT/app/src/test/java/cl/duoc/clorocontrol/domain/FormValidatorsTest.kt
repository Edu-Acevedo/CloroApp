package cl.duoc.clorocontrol.domain

import io.kotest.matchers.shouldBe
import io.kotest.matchers.nulls.shouldBeNull
import org.junit.jupiter.api.Test

class FormValidatorsTest {
    @Test
    fun `ppm accepts decimal comma and decimal point`() {
        FormValidators.parsePpm("3,50") shouldBe 3.5
        FormValidators.parsePpm("3.50") shouldBe 3.5
    }

    @Test
    fun `ppm validation accepts allowed values and decimal formats`() {
        listOf("0,00", "3,50", "10,00", "12,50", "3.5").forEach {
            FormValidators.validatePpm(it).shouldBeNull()
        }
    }

    @Test
    fun `ppm validation rejects empty nonnumeric negative and excessive decimals`() {
        FormValidators.validatePpm(" ") shouldBe "Ingresa el nivel de cloro libre."
        FormValidators.validatePpm("abc") shouldBe "Usa un número válido, por ejemplo 3,50."
        FormValidators.validatePpm("-0,01") shouldBe "El valor debe ser un número mayor o igual a 0,00 ppm."
        FormValidators.validatePpm("3,555") shouldBe "Registra el cloro con un máximo de dos decimales."
        FormValidators.validatePpm("NaN") shouldBe "Usa un número válido, por ejemplo 3,50."
        FormValidators.validatePpm("Infinity") shouldBe "Usa un número válido, por ejemplo 3,50."
    }

    @Test
    fun `email validates required field and basic format`() {
        FormValidators.validateEmail(" ") shouldBe "Ingresa tu correo electrónico."
        FormValidators.validateEmail("operario@demo.cl").shouldBeNull()
        FormValidators.validateEmail("operario-demo") shouldBe "Ingresa un correo válido."
    }

    @Test
    fun `password validates required field and minimum length`() {
        FormValidators.validatePassword(" ") shouldBe "Ingresa tu contraseña."
        FormValidators.validatePassword("12345") shouldBe "Debe contener al menos 6 caracteres."
        FormValidators.validatePassword("Demo123").shouldBeNull()
    }

    @Test
    fun `farm must belong to assigned farms`() {
        val farms = listOf("Granja Norte", "Granja Sur")
        FormValidators.validateFarm("", farms) shouldBe "Selecciona una granja."
        FormValidators.validateFarm("Granja Norte", farms).shouldBeNull()
        FormValidators.validateFarm(" Granja Norte ", farms).shouldBeNull()
        FormValidators.validateFarm("Granja Central", farms) shouldBe "Selecciona una granja asignada."
    }

    @Test
    fun `shed validates required field and maximum length`() {
        FormValidators.validateShed(" ") shouldBe "Ingresa el galpón."
        FormValidators.validateShed("Galpón 1").shouldBeNull()
        FormValidators.validateShed("G".repeat(41)) shouldBe "El galpón no puede superar 40 caracteres."
    }

    @Test
    fun `point must belong to selected farm`() {
        val points = listOf("N-01", "N-02", "N-03", "N-04")
        FormValidators.validatePoint("", points) shouldBe "Selecciona un punto de medición."
        FormValidators.validatePoint("N-01", points).shouldBeNull()
        FormValidators.validatePoint("C-01", points) shouldBe "Selecciona un punto válido para la granja."
    }

    @Test
    fun `location validates required field and maximum length`() {
        FormValidators.validateLocation(" ") shouldBe "Ingresa u obtén la ubicación del punto."
        FormValidators.validateLocation("GPS: -33.123456, -70.123456").shouldBeNull()
        FormValidators.validateLocation("L".repeat(81)) shouldBe "La ubicación no puede superar 80 caracteres."
    }

    @Test
    fun `description requires eight to five hundred characters`() {
        FormValidators.validateDescription("  ") shouldBe "Describe la acción realizada."
        FormValidators.validateDescription("cambio") shouldBe "Escribe al menos 8 caracteres para describir la acción."
        FormValidators.validateDescription("Se revisó el dosificador").shouldBeNull()
        FormValidators.validateDescription("x".repeat(501)) shouldBe "La descripción no puede superar 500 caracteres."
    }
}
