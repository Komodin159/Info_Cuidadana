package com.example.info_ciudadana.data.repositorio

import com.example.info_ciudadana.data.dao.CategoriaDao
import com.example.info_ciudadana.data.dao.PreguntaDao
import com.example.info_ciudadana.data.dao.RespuestaDao
import com.example.info_ciudadana.data.entidad.Categoria
import com.example.info_ciudadana.data.entidad.Pregunta
import com.example.info_ciudadana.data.entidad.Respuesta
import com.example.info_ciudadana.domain.modelo.PreguntaConRespuesta
import kotlinx.coroutines.flow.Flow

class ContenidoRepositorio(
    private val categoriaDao: CategoriaDao,
    private val preguntaDao: PreguntaDao,
    private val respuestaDao: RespuestaDao
) {

    fun observarCategorias(): Flow<List<Categoria>> = categoriaDao.observarTodas()

    suspend fun obtenerCategorias(): List<Categoria> = categoriaDao.obtenerTodas()

    fun observarPreguntas(): Flow<List<Pregunta>> = preguntaDao.observarTodas()

    suspend fun obtenerPregunta(id: Long): Pregunta? = preguntaDao.buscarPorId(id)

    suspend fun obtenerRespuestas(preguntaId: Long): List<Respuesta> =
        respuestaDao.obtenerPorPregunta(preguntaId)

    fun observarRespuestas(preguntaId: Long): Flow<List<Respuesta>> =
        respuestaDao.observarPorPregunta(preguntaId)

    suspend fun insertarRespuesta(preguntaId: Long, texto: String): Long =
        respuestaDao.insertar(Respuesta(preguntaId = preguntaId, texto = texto.trim()))

    suspend fun actualizarRespuesta(respuesta: Respuesta, texto: String) {
        respuestaDao.actualizar(respuesta.copy(texto = texto.trim()))
    }

    suspend fun eliminarRespuesta(respuesta: Respuesta) {
        respuestaDao.eliminar(respuesta)
    }

    suspend fun obtenerPreguntas(categoriaId: Long): List<PreguntaConRespuesta> =
        preguntaDao.obtenerPorCategoria(categoriaId).map { pregunta ->
            PreguntaConRespuesta(
                pregunta = pregunta,
                respuestas = respuestaDao.obtenerPorPregunta(pregunta.id)
            )
        }

    suspend fun guardarPregunta(
        preguntaId: Long?,
        categoriaId: Long,
        texto: String,
        palabrasClave: String,
        textoRespuesta: String
    ): Result<Long> {
        val textoLimpio = texto.trim().replace(Regex("\\s+"), " ")

        val duplicadas = preguntaDao.contarPorTexto(textoLimpio, preguntaId ?: -1L)
        if (duplicadas > 0) {
            return Result.failure(
                IllegalArgumentException("Ya existe una pregunta con ese texto")
            )
        }

        return try {
            val id = if (preguntaId == null) {
                preguntaDao.insertar(
                    Pregunta(
                        categoriaId = categoriaId,
                        texto = textoLimpio,
                        palabrasClave = palabrasClave.trim()
                    )
                )
            } else {
                preguntaDao.actualizar(
                    Pregunta(
                        id = preguntaId,
                        categoriaId = categoriaId,
                        texto = textoLimpio,
                        palabrasClave = palabrasClave.trim()
                    )
                )
                preguntaId
            }

            val existentes = respuestaDao.obtenerPorPregunta(id)
            if (existentes.isEmpty()) {
                respuestaDao.insertar(
                    Respuesta(preguntaId = id, texto = textoRespuesta.trim())
                )
            } else {
                respuestaDao.actualizar(
                    existentes.first().copy(texto = textoRespuesta.trim())
                )
            }

            Result.success(id)
        } catch (error: Exception) {
            Result.failure(error)
        }
    }

    suspend fun eliminarPregunta(pregunta: Pregunta) {
        preguntaDao.eliminar(pregunta)
    }
}
