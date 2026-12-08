package com.example.info_ciudadana.domain.validacion

object ValidadorUsuario {
    private val formatoCorreo = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun validarNombre(nombre: String): String? = when {
        nombre.isBlank() -> "El nombre es obligatorio"
        nombre.trim().length < 3 -> "El nombre debe tener al menos 3 caracteres"
        else -> null
    }

    fun validarCorreo(correo: String): String? = when {
        correo.isBlank() -> "El correo es obligatorio"
        !formatoCorreo.matches(correo.trim()) -> "El correo no tiene un formato válido"
        else -> null
    }

    fun validarContrasena(contrasena: String): String? = when {
        contrasena.isBlank() -> "La contraseña es obligatoria"
        contrasena.length < 8 -> "La contraseña debe tener al menos 8 caracteres"
        else -> null
    }
}
