package com.example.info_ciudadana.data.repositorio

import androidx.room.withTransaction
import com.example.info_ciudadana.data.basedatos.AppBaseDatos
import com.example.info_ciudadana.data.dao.CategoriaDao
import com.example.info_ciudadana.data.dao.ConversacionDao
import com.example.info_ciudadana.data.dao.MensajeDao
import com.example.info_ciudadana.data.dao.PreguntaDao
import com.example.info_ciudadana.data.dao.RespuestaDao
import com.example.info_ciudadana.data.entidad.Categoria
import com.example.info_ciudadana.data.entidad.Conversacion
import com.example.info_ciudadana.data.entidad.Mensaje
import com.example.info_ciudadana.data.entidad.Pregunta
import com.example.info_ciudadana.domain.chat.AsistenteConversacional
import com.example.info_ciudadana.domain.chat.EstadoAsistente
import com.example.info_ciudadana.domain.chat.RespuestaAsistente
import com.example.info_ciudadana.domain.modelo.AutoresMensaje
import kotlinx.coroutines.flow.Flow

class ConversacionRepositorio(
    private val baseDatos: AppBaseDatos,
    private val conversacionDao: ConversacionDao,
    private val mensajeDao: MensajeDao,
    private val categoriaDao: CategoriaDao,
    private val preguntaDao: PreguntaDao,
    private val respuestaDao: RespuestaDao
) {

    suspend fun crear(usuarioId: Long, titulo: String): Long {
        val ahora = System.currentTimeMillis()
        return conversacionDao.insertar(
            Conversacion(
                usuarioId = usuarioId,
                titulo = titulo,
                fechaCreacion = ahora,
                fechaUltimoMensaje = ahora
            )
        )
    }

    fun observarMensajes(conversacionId: Long): Flow<List<Mensaje>> =
        mensajeDao.observarPorConversacion(conversacionId)

    fun observarConversaciones(usuarioId: Long): Flow<List<Conversacion>> =
        conversacionDao.observarPorUsuario(usuarioId)

    suspend fun obtenerConversacion(id: Long): Conversacion? =
        conversacionDao.buscarPorId(id)

    suspend fun eliminar(conversacion: Conversacion) {
        conversacionDao.eliminar(conversacion)
    }

    suspend fun eliminarTodas(usuarioId: Long) {
        conversacionDao.eliminarPorUsuario(usuarioId)
    }

    suspend fun guardarMensaje(conversacionId: Long, autor: String, texto: String) {
        val ahora = System.currentTimeMillis()
        mensajeDao.insertar(
            Mensaje(
                conversacionId = conversacionId,
                autor = autor,
                texto = texto,
                fecha = ahora
            )
        )
        conversacionDao.buscarPorId(conversacionId)?.let { conversacion ->
            conversacionDao.actualizar(conversacion.copy(fechaUltimoMensaje = ahora))
        }
    }

    suspend fun crearTurnoCompleto(
        usuarioId: Long,
        titulo: String,
        textoUsuario: String,
        textoBot: String
    ): Long = baseDatos.withTransaction {
        val conversacionId = crear(usuarioId, titulo)
        guardarMensaje(conversacionId, AutoresMensaje.BOT, AsistenteConversacional.BIENVENIDA)
        guardarMensaje(conversacionId, AutoresMensaje.USUARIO, textoUsuario)
        guardarMensaje(conversacionId, AutoresMensaje.BOT, textoBot)
        conversacionId
    }

    suspend fun guardarTurno(
        conversacionId: Long,
        textoUsuario: String,
        textoBot: String
    ) = baseDatos.withTransaction {
        guardarMensaje(conversacionId, AutoresMensaje.USUARIO, textoUsuario)
        guardarMensaje(conversacionId, AutoresMensaje.BOT, textoBot)
    }

    suspend fun obtenerCategorias(): List<Categoria> = categoriaDao.obtenerTodas()

    suspend fun obtenerPregunta(id: Long): Pregunta? = preguntaDao.buscarPorId(id)

    suspend fun iniciarAsistente(): RespuestaAsistente {
        val categorias = categoriaDao.obtenerTodas()
        return AsistenteConversacional.iniciar(categorias)
    }

    suspend fun responderAsistente(
        entrada: String,
        estado: EstadoAsistente
    ): RespuestaAsistente {
        val preguntas = preguntaDao.obtenerTodas()
        val respuestas = respuestaDao.obtenerTodas().groupBy { it.preguntaId }
        val categorias = categoriaDao.obtenerTodas()
        return AsistenteConversacional.responder(
            entrada = entrada,
            estado = estado,
            preguntas = preguntas,
            respuestas = respuestas,
            categorias = categorias
        )
    }

    suspend fun respuestaDirecta(
        preguntaId: Long,
        estado: EstadoAsistente
    ): RespuestaAsistente {
        val pregunta = preguntaDao.buscarPorId(preguntaId)
            ?: return AsistenteConversacional.responder(
                entrada = "",
                estado = estado,
                preguntas = emptyList(),
                respuestas = emptyMap(),
                categorias = emptyList()
            )
        val respuestas = respuestaDao.obtenerTodas().groupBy { it.preguntaId }
        val categorias = categoriaDao.obtenerTodas()
        return AsistenteConversacional.recomendar(pregunta, respuestas, categorias)
    }
}
