package com.example.info_ciudadana.domain.chat

import com.example.info_ciudadana.data.entidad.Categoria

object SeguimientoPorCategoria {

    private const val GENERICO = "Cuéntame un poco más para darte la respuesta correcta."

    private val POR_NOMBRE = mapOf(
        "Trámites y documentos" to "¿Es la primera vez que haces este trámite?",
        "Transporte" to "¿La consulta es para ti o para un vehículo?",
        "Salud" to "¿Es una urgencia o una cita programada?",
        "Impuestos y pagos" to "¿El trámite es para una persona natural o para una empresa?",
        "Servicios públicos" to "¿El problema es dentro de tu vivienda o en la calle?"
    )

    fun textoPara(categoriaId: Long, categorias: List<Categoria>): String {
        val nombre = categorias.firstOrNull { it.id == categoriaId }?.nombre ?: return GENERICO
        return POR_NOMBRE[nombre] ?: GENERICO
    }
}
