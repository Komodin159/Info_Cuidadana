package com.example.info_ciudadana.domain.validacion

object ValidadorContenido {

    const val MIN_PREGUNTA = 5
    const val MIN_RESPUESTA = 10
    const val MIN_PALABRAS_CLAVE = 2
    const val MAX_TEXTO = 500

    fun validarPregunta(texto: String): String? = when {
        texto.isBlank() -> "La pregunta es obligatoria"
        texto.trim().length < MIN_PREGUNTA ->
            "La pregunta debe tener al menos $MIN_PREGUNTA caracteres"
        texto.trim().length > MAX_TEXTO ->
            "La pregunta no puede superar $MAX_TEXTO caracteres"
        else -> null
    }

    fun validarRespuesta(texto: String): String? = when {
        texto.isBlank() -> "La respuesta es obligatoria"
        texto.trim().length < MIN_RESPUESTA ->
            "La respuesta debe tener al menos $MIN_RESPUESTA caracteres"
        texto.trim().length > MAX_TEXTO ->
            "La respuesta no puede superar $MAX_TEXTO caracteres"
        else -> null
    }

    fun validarPalabrasClave(texto: String): String? {
        val claves = texto.split(',')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        return when {
            claves.isEmpty() -> "Las palabras clave son obligatorias"
            claves.size < MIN_PALABRAS_CLAVE ->
                "Escribe al menos $MIN_PALABRAS_CLAVE palabras clave separadas por coma"
            else -> null
        }
    }

    fun validarCategoria(nombre: String, descripcion: String): String? = when {
        nombre.isBlank() -> "El nombre de la categoría es obligatorio"
        nombre.trim().length < 3 ->
            "El nombre de la categoría debe tener al menos 3 caracteres"
        descripcion.isBlank() -> "La descripción es obligatoria"
        else -> null
    }
}
