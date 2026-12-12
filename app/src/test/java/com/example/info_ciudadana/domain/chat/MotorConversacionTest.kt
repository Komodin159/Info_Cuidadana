package com.example.info_ciudadana.domain.chat

import com.example.info_ciudadana.data.entidad.Pregunta
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MotorConversacionTest {

    private val preguntas = listOf(
        Pregunta(
            id = 1,
            categoriaId = 1,
            texto = "¿Cómo pago el impuesto predial?",
            palabrasClave = "predial, impuesto, vivienda"
        ),
        Pregunta(
            id = 2,
            categoriaId = 2,
            texto = "¿Dónde pido un certificado de residencia?",
            palabrasClave = "residencia, certificado, vivienda"
        ),
        Pregunta(
            id = 3,
            categoriaId = 3,
            texto = "¿Cómo reporto una fuga de agua?",
            palabrasClave = "fuga, agua, acueducto"
        ),
        Pregunta(
            id = 4,
            categoriaId = 3,
            texto = "¿Qué hago si huelo gas?",
            palabrasClave = "gas, olor, fuga"
        ),
        Pregunta(
            id = 5,
            categoriaId = 1,
            texto = "¿Cómo saco la cédula por primera vez?",
            palabrasClave = "cedula, primera vez"
        ),
        Pregunta(
            id = 6,
            categoriaId = 4,
            texto = "¿Dónde consulto mis deudas pendientes?",
            palabrasClave = "deuda, paz y salvo"
        )
    )

    @Test
    fun `encuentra por palabra clave completa`() {
        val resultado = MotorConversacion.buscar("quiero pagar el predial", preguntas)
        assertEquals(1L, resultado?.pregunta?.id ?: -1L)
    }

    @Test
    fun `no coincide por subcadena`() {
        assertNull(MotorConversacion.buscar("gaseosa", preguntas))
        assertNull(MotorConversacion.buscar("paraguas", preguntas))
    }

    @Test
    fun `ignora palabras vacias`() {
        assertNull(MotorConversacion.buscar("como", preguntas))
        assertNull(MotorConversacion.buscar("donde esta el hospital", preguntas))
    }

    @Test
    fun `mantiene frases de palabras clave`() {
        assertEquals(5L, MotorConversacion.buscar("primera vez", preguntas)?.pregunta?.id)
        assertEquals(6L, MotorConversacion.buscar("paz y salvo", preguntas)?.pregunta?.id)
    }

    @Test
    fun `expone candidatas cuando hay empate`() {
        val candidatas = MotorConversacion.buscarCandidatas("vivienda", preguntas)
        assertTrue(candidatas.size >= 2)
        assertEquals(setOf(1L, 2L), candidatas.map { it.pregunta.id }.toSet())

        val fugas = MotorConversacion.buscarCandidatas("fuga", preguntas)
        assertEquals(setOf(3L, 4L), fugas.map { it.pregunta.id }.toSet())
    }
}
