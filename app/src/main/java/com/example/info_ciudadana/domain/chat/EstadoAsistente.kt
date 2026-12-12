package com.example.info_ciudadana.domain.chat

enum class EtapaConversacion {
    SALUDO,
    IDENTIFICAR_NECESIDAD,
    SEGUIMIENTO,
    RECOMENDACION
}

data class EstadoAsistente(
    val etapa: EtapaConversacion = EtapaConversacion.SALUDO,
    val preguntaPendienteId: Long? = null
)

data class RespuestaAsistente(
    val texto: String,
    val estado: EstadoAsistente,
    val sugerencias: List<String> = emptyList()
)
