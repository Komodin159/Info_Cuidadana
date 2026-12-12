package com.example.info_ciudadana.domain.chat

import com.example.info_ciudadana.data.entidad.Categoria
import com.example.info_ciudadana.data.entidad.Pregunta
import com.example.info_ciudadana.data.entidad.Respuesta

object AsistenteConversacional {

    const val BIENVENIDA = "¡Hola! Soy tu asistente de información ciudadana de Bogotá. " +
        "¿Qué necesitas consultar? Escribe tu pregunta o toca una de las opciones."

    private const val SIN_RESULTADO = "No encontré una respuesta para eso. " +
        "Intenta con otras palabras o elige una categoría."

    private const val CIERRE = "Con gusto. Si tienes otra duda, escríbela cuando quieras."

    private const val PREGUNTA_FINAL = "¿Necesitas algo más?"

    private val DESPEDIDAS = setOf(
        "no", "nada", "gracias", "muchas gracias", "no gracias",
        "eso es todo", "listo", "ya", "ninguna"
    )

    private val SALUDOS = setOf(
        "hola", "buenas", "buenos dias", "buenas tardes",
        "buenas noches", "hey", "que tal"
    )

    fun iniciar(categorias: List<Categoria>): RespuestaAsistente =
        RespuestaAsistente(
            texto = BIENVENIDA,
            estado = EstadoAsistente(EtapaConversacion.IDENTIFICAR_NECESIDAD),
            sugerencias = categorias.map { it.nombre }
        )

    fun responder(
        entrada: String,
        estado: EstadoAsistente,
        preguntas: List<Pregunta>,
        respuestas: Map<Long, List<Respuesta>>,
        categorias: List<Categoria>
    ): RespuestaAsistente {
        val texto = MotorConversacion.normalizar(entrada)
        if (texto.isBlank()) {
            return RespuestaAsistente(
                texto = "Escribe tu pregunta para poder ayudarte.",
                estado = estado,
                sugerencias = categorias.map { it.nombre }
            )
        }

        if (texto in SALUDOS) {
            return iniciar(categorias)
        }

        if (texto in DESPEDIDAS && estado.etapa != EtapaConversacion.SEGUIMIENTO) {
            return RespuestaAsistente(
                texto = CIERRE,
                estado = EstadoAsistente(EtapaConversacion.IDENTIFICAR_NECESIDAD),
                sugerencias = categorias.map { it.nombre }
            )
        }

        if (estado.etapa == EtapaConversacion.SEGUIMIENTO) {
            val pregunta = preguntas.firstOrNull { it.id == estado.preguntaPendienteId }
            if (pregunta != null) {
                return recomendar(pregunta, respuestas, categorias)
            }
        }

        return identificar(entrada, preguntas, respuestas, categorias)
    }

    fun recomendar(
        pregunta: Pregunta,
        respuestas: Map<Long, List<Respuesta>>,
        categorias: List<Categoria> = emptyList()
    ): RespuestaAsistente {
        val textos = respuestas[pregunta.id].orEmpty().map { it.texto }
        val cuerpo = if (textos.isEmpty()) {
            "Todavía no hay una respuesta registrada para esta pregunta."
        } else {
            textos.joinToString("\n\n")
        }
        return RespuestaAsistente(
            texto = "$cuerpo\n\n$PREGUNTA_FINAL\nSi tu consulta era otra, elige una categoría.",
            estado = EstadoAsistente(EtapaConversacion.RECOMENDACION),
            sugerencias = categorias.map { it.nombre }
        )
    }

    private fun identificar(
        entrada: String,
        preguntas: List<Pregunta>,
        respuestas: Map<Long, List<Respuesta>>,
        categorias: List<Categoria>
    ): RespuestaAsistente {
        val normalizada = MotorConversacion.normalizar(entrada)

        val preguntaExacta = preguntas.firstOrNull {
            MotorConversacion.normalizar(it.texto) == normalizada
        }
        if (preguntaExacta != null) {
            return recomendar(preguntaExacta, respuestas, categorias)
        }

        val categoriaExacta = categorias.firstOrNull {
            MotorConversacion.normalizar(it.nombre) == normalizada
        }
        if (categoriaExacta != null) {
            val textos = preguntas
                .filter { it.categoriaId == categoriaExacta.id }
                .map { it.texto }
            return RespuestaAsistente(
                texto = "Estas son las preguntas frecuentes de ${categoriaExacta.nombre}. Elige una:",
                estado = EstadoAsistente(EtapaConversacion.IDENTIFICAR_NECESIDAD),
                sugerencias = textos
            )
        }

        val candidatas = MotorConversacion.buscarCandidatas(entrada, preguntas)
        if (candidatas.isEmpty()) {
            return RespuestaAsistente(
                texto = SIN_RESULTADO,
                estado = EstadoAsistente(EtapaConversacion.IDENTIFICAR_NECESIDAD),
                sugerencias = categorias.map { it.nombre }
            )
        }

        val primera = candidatas.first()
        val segunda = candidatas.getOrNull(1)
        val ambigua = segunda != null && primera.puntaje - segunda.puntaje < 2
        if (ambigua) {
            return RespuestaAsistente(
                texto = "Encontré varias opciones parecidas. ¿Cuál te sirve?",
                estado = EstadoAsistente(EtapaConversacion.IDENTIFICAR_NECESIDAD),
                sugerencias = candidatas.map { it.pregunta.texto }
            )
        }

        val seguimiento = SeguimientoPorCategoria.textoPara(
            primera.pregunta.categoriaId,
            categorias
        )
        return RespuestaAsistente(
            texto = seguimiento,
            estado = EstadoAsistente(
                etapa = EtapaConversacion.SEGUIMIENTO,
                preguntaPendienteId = primera.pregunta.id
            )
        )
    }
}
