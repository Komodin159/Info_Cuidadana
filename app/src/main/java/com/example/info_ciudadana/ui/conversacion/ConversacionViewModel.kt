package com.example.info_ciudadana.ui.conversacion

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.info_ciudadana.data.entidad.Mensaje
import com.example.info_ciudadana.data.repositorio.ConversacionRepositorio
import com.example.info_ciudadana.domain.chat.EstadoAsistente
import com.example.info_ciudadana.domain.chat.EtapaConversacion
import com.example.info_ciudadana.domain.chat.tituloConversacion
import com.example.info_ciudadana.domain.validacion.ValidadorContenido
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoConversacion(
    val conversacionId: Long? = null,
    val mensajes: List<Mensaje> = emptyList(),
    val texto: String = "",
    val enviando: Boolean = false,
    val sugerencias: List<String> = emptyList(),
    val error: String? = null
)

class ConversacionViewModel(
    private val repositorio: ConversacionRepositorio,
    private val usuarioId: Long,
    private val preguntaInicialId: Long? = null,
    private val guardado: SavedStateHandle
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoConversacion())
    val estado: StateFlow<EstadoConversacion> = _estado.asStateFlow()

    private var estadoAsistente: EstadoAsistente
        get() = EstadoAsistente(
            etapa = guardado.get<String>(CLAVE_ETAPA)
                ?.let { nombre -> EtapaConversacion.entries.firstOrNull { it.name == nombre } }
                ?: EtapaConversacion.SALUDO,
            preguntaPendienteId = guardado.get<Long>(CLAVE_PENDIENTE)
        )
        set(valor) {
            guardado[CLAVE_ETAPA] = valor.etapa.name
            guardado[CLAVE_PENDIENTE] = valor.preguntaPendienteId
        }

    init {
        viewModelScope.launch {
            val conversacionGuardada = guardado.get<Long>(CLAVE_CONVERSACION)
            if (conversacionGuardada != null) {
                _estado.update {
                    it.copy(
                        conversacionId = conversacionGuardada,
                        sugerencias = guardado.get<ArrayList<String>>(CLAVE_SUGERENCIAS).orEmpty()
                    )
                }
                observarMensajes(conversacionGuardada)
                return@launch
            }

            val inicio = repositorio.iniciarAsistente()
            estadoAsistente = inicio.estado
            actualizarSugerencias(inicio.sugerencias)

            if (preguntaInicialId != null) {
                responderPreguntaInicial(preguntaInicialId)
            }
        }
    }

    fun cambiarTexto(valor: String) {
        _estado.update { it.copy(texto = valor, error = null) }
    }

    fun enviar() {
        enviarTexto(_estado.value.texto.trim())
    }

    fun enviarSugerencia(texto: String) {
        enviarTexto(texto)
    }

    private fun enviarTexto(texto: String) {
        val actual = _estado.value
        if (texto.isEmpty() || actual.enviando) return

        if (texto.length > ValidadorContenido.MAX_TEXTO) {
            _estado.update {
                it.copy(error = "El mensaje no puede superar ${ValidadorContenido.MAX_TEXTO} caracteres")
            }
            return
        }

        _estado.update { it.copy(texto = "", enviando = true, error = null) }
        actualizarSugerencias(emptyList())

        viewModelScope.launch {
            try {
                val respuesta = repositorio.responderAsistente(texto, estadoAsistente)
                val conversacionId = actual.conversacionId
                if (conversacionId == null) {
                    val nueva = repositorio.crearTurnoCompleto(
                        usuarioId = usuarioId,
                        titulo = tituloConversacion(texto),
                        textoUsuario = texto,
                        textoBot = respuesta.texto
                    )
                    _estado.update { it.copy(conversacionId = nueva) }
                    guardado[CLAVE_CONVERSACION] = nueva
                    observarMensajes(nueva)
                } else {
                    repositorio.guardarTurno(conversacionId, texto, respuesta.texto)
                }

                estadoAsistente = respuesta.estado
                _estado.update { it.copy(enviando = false) }
                actualizarSugerencias(respuesta.sugerencias)
            } catch (error: Exception) {
                _estado.update {
                    it.copy(
                        enviando = false,
                        texto = texto,
                        error = "No se pudo guardar el mensaje. Intenta de nuevo."
                    )
                }
            }
        }
    }

    private suspend fun responderPreguntaInicial(preguntaId: Long) {
        val pregunta = repositorio.obtenerPregunta(preguntaId) ?: return

        try {
            val respuesta = repositorio.respuestaDirecta(pregunta.id, estadoAsistente)
            val conversacionId = repositorio.crearTurnoCompleto(
                usuarioId = usuarioId,
                titulo = tituloConversacion(pregunta.texto),
                textoUsuario = pregunta.texto,
                textoBot = respuesta.texto
            )
            _estado.update { it.copy(conversacionId = conversacionId) }
            guardado[CLAVE_CONVERSACION] = conversacionId
            estadoAsistente = respuesta.estado
            actualizarSugerencias(respuesta.sugerencias)
            observarMensajes(conversacionId)
        } catch (error: Exception) {
            _estado.update {
                it.copy(error = "No se pudo guardar la conversación. Intenta de nuevo.")
            }
        }
    }

    private fun observarMensajes(conversacionId: Long) {
        viewModelScope.launch {
            repositorio.observarMensajes(conversacionId).collect { mensajes ->
                _estado.update { it.copy(mensajes = mensajes) }
            }
        }
    }

    private fun actualizarSugerencias(sugerencias: List<String>) {
        guardado[CLAVE_SUGERENCIAS] = ArrayList(sugerencias)
        _estado.update { it.copy(sugerencias = sugerencias) }
    }

    companion object {
        const val CLAVE_ETAPA = "etapa"
        const val CLAVE_PENDIENTE = "preguntaPendienteId"
        const val CLAVE_CONVERSACION = "conversacionId"
        const val CLAVE_SUGERENCIAS = "sugerencias"
    }
}
