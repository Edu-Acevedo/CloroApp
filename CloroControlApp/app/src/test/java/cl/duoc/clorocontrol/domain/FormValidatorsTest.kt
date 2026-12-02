package cl.duoc.clorocontrol.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FormValidatorsTest {
    @Test
    fun `ppm accepts decimal comma and decimal point`() {
        assertEquals(3.5, FormValidators.parsePpm("3,50")!!, 0.0001)
        assertEquals(3.5, FormValidators.parsePpm("3.50")!!, 0.0001)
    }

    @Test
    fun `ppm validation accepts values inside allowed input range`() {
        assertNull(FormValidators.validatePpm("0,00"))
        assertNull(FormValidators.validatePpm("3,50"))
        assertNull(FormValidators.validatePpm("10,00"))
        assertNull(FormValidators.validatePpm("12,50"))
        assertNull(FormValidators.validatePpm("3,5"))
    }

    @Test
    fun `ppm validation rejects empty nonnumeric and invalid decimals`() {
        assertEquals("Ingresa el nivel de cloro libre.", FormValidators.validatePpm(" "))
        assertEquals("Usa un número válido, por ejemplo 3,50.", FormValidators.validatePpm("abc"))
        assertEquals("El valor debe ser un número mayor o igual a 0,00 ppm.", FormValidators.validatePpm("-0,01"))
        assertEquals("Registra el cloro con un máximo de dos decimales.", FormValidators.validatePpm("3,555"))
    }

    @Test
    fun `email validates required field and basic format`() {
        assertEquals("Ingresa tu correo electrónico.", FormValidators.validateEmail(" "))
        assertNull(FormValidators.validateEmail("operario@demo.cl"))
        assertEquals("Ingresa un correo válido.", FormValidators.validateEmail("operario-demo"))
    }

    @Test
    fun `password validates required field and minimum length`() {
        assertEquals("Ingresa tu contraseña.", FormValidators.validatePassword(" "))
        assertEquals("Debe contener al menos 6 caracteres.", FormValidators.validatePassword("12345"))
        assertNull(FormValidators.validatePassword("Demo123"))
    }

    @Test
    fun `farm must belong to the assigned farms`() {
        val farms = listOf("Granja Norte", "Granja Sur")
        assertEquals("Selecciona una granja.", FormValidators.validateFarm("", farms))
        assertNull(FormValidators.validateFarm("Granja Norte", farms))
        assertNull(FormValidators.validateFarm(" Granja Norte ", farms))
        assertEquals("Selecciona una granja asignada.", FormValidators.validateFarm("Granja Central", farms))
    }

    @Test
    fun `shed validates required field and maximum length`() {
        assertEquals("Ingresa el galpón.", FormValidators.validateShed(" "))
        assertNull(FormValidators.validateShed("Galpón 1"))
        assertEquals("El galpón no puede superar 40 caracteres.", FormValidators.validateShed("G".repeat(41)))
    }

    @Test
    fun `point must belong to selected farm`() {
        val points = listOf("N-01", "N-02", "N-03", "N-04")
        assertEquals("Selecciona un punto de medición.", FormValidators.validatePoint("", points))
        assertNull(FormValidators.validatePoint("N-01", points))
        assertEquals("Selecciona un punto válido para la granja.", FormValidators.validatePoint("C-01", points))
    }

    @Test
    fun `location validates required field and maximum length`() {
        assertEquals("Ingresa u obtén la ubicación del punto.", FormValidators.validateLocation(" "))
        assertNull(FormValidators.validateLocation("GPS: -33.123456, -70.123456"))
        assertEquals("La ubicación no puede superar 80 caracteres.", FormValidators.validateLocation("L".repeat(81)))
    }

    @Test
    fun `description requires 8 to 500 characters`() {
        assertEquals("Describe la acción realizada.", FormValidators.validateDescription("  "))
        assertEquals("Escribe al menos 8 caracteres para describir la acción.", FormValidators.validateDescription("cambio"))
        assertNull(FormValidators.validateDescription("Se revisó el dosificador"))
        assertEquals("La descripción no puede superar 500 caracteres.", FormValidators.validateDescription("x".repeat(501)))
    }
}
