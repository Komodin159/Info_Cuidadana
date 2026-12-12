package com.example.info_ciudadana.domain.modelo

import com.example.info_ciudadana.data.entidad.Pregunta
import com.example.info_ciudadana.data.entidad.Respuesta

data class PreguntaConRespuesta(
    val pregunta: Pregunta,
    val respuestas: List<Respuesta>
)
