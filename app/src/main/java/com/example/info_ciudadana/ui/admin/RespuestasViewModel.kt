package com.example.info_ciudadana.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.info_ciudadana.data.entidad.Pregunta
import com.example.info_ciudadana.data.entidad.Respuesta
import com.example.info_ciudadana.data.entidad.Roles
import com.example.info_ciudadana.data.repositorio.ContenidoRepositorio
import com.example.info_ciudadana.data.repositorio.UsuarioRepositorio
import com.example.info_ciudadana.domain.validacion.ValidadorContenido
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoRespuestas(
    val cargando: Boolean = true,
    val esAdministrador: Boolean = false,
    val pregunta: Pregunta? = null,
    val respuestas: List<Respuesta> = emptyList(),
    val dialogoAbierto: Boolean = false,
    val respuestaEditando: Respuesta? = null,
    val texto: String = "",
    val guardando: Boolean = false,
    val errorDialogo: String? = null,
    val error: String? = null
) {
    val esEdicion: Boolean get() = respuestaEditando != null
}

class RespuestasViewModel(
    private val contenido: ContenidoRepositorio,
    private val usuarios: UsuarioRepositorio,
    private val usuarioId: Long,
    private val preguntaId: Long
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoRespuestas())
    val estado: StateFlow<EstadoRespuestas> = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            val usuario = usuarios.buscarPorId(usuarioId)
            if (usuario?.rol != Roles.ADMINISTRADOR) {
                _estado.update { it.copy(cargando = false, esAdministrador = false) }
                return@launch
            }

            val pregunta = contenido.obtenerPregunta(preguntaId)
            _estado.update {
                it.copy(cargando = false, esAdministrador = true, pregunta = pregunta)
            }

            contenido.observarRespuestas(preguntaId).collect { respuestas ->
                _estado.update { it.copy(respuestas = respuestas) }
            }
        }
    }

    fun abrirAgregar() {
        _estado.update {
            it.copy(
                dialogoAbierto = true,
                respuestaEditando = null,
                texto = "",
                errorDialogo = null
            )
        }
    }

    fun abrirEditar(respuesta: Respuesta) {
        _estado.update {
            it.copy(
                dialogoAbierto = true,
                respuestaEditando = respuesta,
                texto = respuesta.texto,
                errorDialogo = null
            )
        }
    }

    fun cerrarDialogo() {
        _estado.update {
            it.copy(
                dialogoAbierto = false,
                respuestaEditando = null,
                texto = "",
                guardando = false,
                errorDialogo = null
            )
        }
    }

    fun cambiarTexto(valor: String) {
        _estado.update { it.copy(texto = valor, errorDialogo = null) }
    }

    fun guardar() {
        val actual = _estado.value
        val error = ValidadorContenido.validarRespuesta(actual.texto)
        if (error != null) {
            _estado.update { it.copy(errorDialogo = error) }
            return
        }

        val editando = actual.respuestaEditando
        _estado.update { it.copy(guardando = true, errorDialogo = null) }
        viewModelScope.launch {
            try {
                if (editando == null) {
                    contenido.insertarRespuesta(preguntaId, actual.texto)
                } else {
                    contenido.actualizarRespuesta(editando, actual.texto)
                }
                cerrarDialogo()
            } catch (excepcion: Exception) {
                _estado.update {
                    it.copy(
                        guardando = false,
                        errorDialogo = "No se pudo guardar la respuesta. Intenta de nuevo."
                    )
                }
            }
        }
    }

    fun eliminar(respuesta: Respuesta) {
        viewModelScope.launch {
            try {
                contenido.eliminarRespuesta(respuesta)
            } catch (excepcion: Exception) {
                _estado.update {
                    it.copy(error = "No se pudo eliminar la respuesta. Intenta de nuevo.")
                }
            }
        }
    }
}
