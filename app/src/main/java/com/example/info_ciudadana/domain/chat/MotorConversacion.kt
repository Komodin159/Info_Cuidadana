package com.example.info_ciudadana.domain.chat

import com.example.info_ciudadana.data.entidad.Pregunta
import java.text.Normalizer

object MotorConversacion {

    private const val PUNTAJE_PALABRA_CLAVE = 3
    private const val PUNTAJE_PALABRA_TEXTO = 1
    private const val PUNTAJE_MINIMO = 3

    private val PALABRAS_VACIAS = setOf(
        "de", "la", "el", "los", "las", "un", "una", "unos", "unas",
        "y", "o", "a", "al", "en", "con", "por", "para", "del",
        "que", "se", "su", "sus", "mi", "mis", "tu", "tus", "es", "son",
        "esta", "este", "estas", "estos", "como", "donde", "cuando",
        "cuanto", "cual", "cuales", "hay", "hago", "puedo", "quiero",
        "necesito", "tengo", "sobre", "mas", "muy", "ya"
    )

    data class Coincidencia(val pregunta: Pregunta, val puntaje: Int)

    fun buscar(consulta: String, preguntas: List<Pregunta>): Coincidencia? =
        buscarCandidatas(consulta, preguntas).firstOrNull()

    fun buscarCandidatas(
        consulta: String,
        preguntas: List<Pregunta>,
        max: Int = 3
    ): List<Coincidencia> {
        val tokensConsulta = tokensDe(consulta)
        if (tokensConsulta.isEmpty()) return emptyList()

        return preguntas.mapNotNull { pregunta ->
            var puntaje = 0

            clavesDe(pregunta.palabrasClave).forEach { clave ->
                if (contieneFrase(tokensConsulta, clave)) {
                    puntaje += PUNTAJE_PALABRA_CLAVE
                }
            }

            val tokensPregunta = tokensDe(pregunta.texto)
            puntaje += tokensPregunta.count { it in tokensConsulta } * PUNTAJE_PALABRA_TEXTO

            if (puntaje >= PUNTAJE_MINIMO) Coincidencia(pregunta, puntaje) else null
        }
            .sortedWith(compareByDescending<Coincidencia> { it.puntaje }.thenBy { it.pregunta.id })
            .take(max)
    }

    fun normalizar(texto: String): String {
        val sinTildes = Normalizer.normalize(texto.lowercase(), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
        return sinTildes
            .replace(Regex("[^a-z0-9]+"), " ")
            .trim()
            .replace(Regex("\\s+"), " ")
    }

    private fun tokensDe(texto: String): List<String> =
        normalizar(texto)
            .split(' ')
            .filter { it.isNotBlank() && it !in PALABRAS_VACIAS }

    private fun contieneFrase(consulta: List<String>, clave: List<String>): Boolean =
        clave.isNotEmpty() && consulta.windowed(clave.size).any { it == clave }

    private fun clavesDe(palabrasClave: String): List<List<String>> =
        palabrasClave
            .split(',')
            .map { tokensDe(it) }
            .filter { it.isNotEmpty() }
}
