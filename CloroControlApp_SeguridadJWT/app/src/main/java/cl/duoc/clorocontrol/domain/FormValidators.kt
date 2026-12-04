package cl.duoc.clorocontrol.domain

object FormValidators {
    fun parsePpm(raw: String): Double? = raw.trim().replace(',', '.').toDoubleOrNull()

    fun validatePpm(raw: String): String? {
        val value = parsePpm(raw)
        return when {
            raw.isBlank() -> "Ingresa el nivel de cloro libre."
            value == null || !value.isFinite() -> "Usa un número válido, por ejemplo 3,50."
            value < 0.0 -> "El valor debe ser un número mayor o igual a 0,00 ppm."
            !Regex("^[0-9]+([.,][0-9]{1,2})?$").matches(raw.trim()) ->
                "Registra el cloro con un máximo de dos decimales."
            else -> null
        }
    }

    fun validateEmail(raw: String): String? {
        val email = raw.trim()
        val pattern = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        return when {
            email.isBlank() -> "Ingresa tu correo electrónico."
            !pattern.matches(email) -> "Ingresa un correo válido."
            else -> null
        }
    }

    fun validatePassword(raw: String): String? = when {
        raw.isBlank() -> "Ingresa tu contraseña."
        raw.length < 6 -> "Debe contener al menos 6 caracteres."
        else -> null
    }

    fun validateFarm(raw: String, availableFarms: Collection<String>): String? = when {
        raw.isBlank() -> "Selecciona una granja."
        raw.trim() !in availableFarms -> "Selecciona una granja asignada."
        else -> null
    }

    fun validateShed(raw: String): String? = when {
        raw.isBlank() -> "Ingresa el galpón."
        raw.trim().length > 40 -> "El galpón no puede superar 40 caracteres."
        else -> null
    }

    fun validatePoint(raw: String, availablePoints: Collection<String>): String? = when {
        raw.isBlank() -> "Selecciona un punto de medición."
        raw.trim() !in availablePoints -> "Selecciona un punto válido para la granja."
        else -> null
    }

    fun validateLocation(raw: String): String? = when {
        raw.isBlank() -> "Ingresa u obtén la ubicación del punto."
        raw.trim().length > 80 -> "La ubicación no puede superar 80 caracteres."
        else -> null
    }

    fun validateDescription(raw: String): String? = when {
        raw.isBlank() -> "Describe la acción realizada."
        raw.trim().length < 8 -> "Escribe al menos 8 caracteres para describir la acción."
        raw.trim().length > 500 -> "La descripción no puede superar 500 caracteres."
        else -> null
    }
}
