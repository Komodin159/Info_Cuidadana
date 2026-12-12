package com.example.info_ciudadana.domain.chat

fun tituloConversacion(texto: String): String {
    val limpio = texto.trim().replace(Regex("\\s+"), " ")
    if (limpio.isEmpty()) return "Conversación"

    val total = limpio.codePointCount(0, limpio.length)
    val fin = limpio.offsetByCodePoints(0, minOf(40, total))
    return limpio.substring(0, fin).trim().ifBlank { "Conversación" }
}
