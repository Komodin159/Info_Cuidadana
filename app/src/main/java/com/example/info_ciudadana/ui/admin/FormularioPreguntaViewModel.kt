package com.example.info_ciudadana.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.info_ciudadana.data.entidad.Categoria
import com.example.info_ciudadana.data.entidad.Roles
import com.example.info_ciudadana.data.repositorio.ContenidoRepositorio
import com.example.info_ciudadana.data.repositorio.UsuarioRepositorio
import com.example.info_ciudadana.domain.validacion.ValidadorContenido
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoFormularioPregunta(
    val cargando: Boolean = true,
    val esAdministrador: Boolean = false,
    val esEdicion: Boolean = false,
    val categorias: List<Categoria> = emptyList(),
    val categoriaId: Long? = null,
    val texto: String = "",
    val palabrasClave: String = "",
    val respuesta: String = "",
    val error: String? = null,
    val guardando: Boolean = false,
    val guardado: Boolean = false
)

class FormularioPreguntaViewModel(
    private val contenido: ContenidoRepositorio,
    private val usuarios: UsuarioRepositorio,
    private val usuarioId: Long,
    private val preguntaId: Long?
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoFormularioPregunta())
    val estado: StateFlow<EstadoFormularioPregunta> = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            cargar()
        }
    }

    private suspend fun cargar() {
        val usuario = usuarios.buscarPorId(usuarioId)
        if (usuario?.rol != Roles.ADMINISTRADOR) {
            _estado.update { it.copy(cargando = false, esAdministrador = false) }
            return
        }

        val categorias = contenido.obtenerCategorias()

        if (preguntaId == null) {
            _estado.update {
                it.copy(
                    cargando = false,
                    esAdministrador = true,
                    esEdicion = false,
                    categorias = categorias,
                    categoriaId = categorias.firstOrNull()?.id
                )
            }
            return
        }

        val pregunta = contenido.obtenerPregunta(preguntaId)
        val respuesta = contenido.obtenerRespuestas(preguntaId).firstOrNull()?.texto.orEmpty()

        _estado.update {
            it.copy(
                cargando = false,
                esAdministrador = true,
                esEdicion = true,
                categorias = categorias,
                categoriaId = pregunta?.categoriaId ?: categorias.firstOrNull()?.id,
                texto = pregunta?.texto.orEmpty(),
                palabrasClave = pregunta?.palabrasClave.orEmpty(),
                respuesta = respuesta
            )
        }
    }

    fun cambiarCategoria(categoriaId: Long) {
        _estado.update { it.copy(categoriaId = categoriaId, error = null) }
    }

    fun cambiarTexto(valor: String) {
        _estado.update { it.copy(texto = valor, error = null) }
    }

    fun cambiarPalabrasClave(valor: String) {
        _estado.update { it.copy(palabrasClave = valor, error = null) }
    }

    fun cambiarRespuesta(valor: String) {
        _estado.update { it.copy(respuesta = valor, error = null) }
    }

    fun guardar() {
        val actual = _estado.value

        if (actual.categoriaId == null) {
            _estado.update { it.copy(error = "Selecciona una categoría") }
            return
        }

        val error = ValidadorContenido.validarPregunta(actual.texto)
            ?: ValidadorContenido.validarPalabrasClave(actual.palabrasClave)
            ?: ValidadorContenido.validarRespuesta(actual.respuesta)
        if (error != null) {
            _estado.update { it.copy(error = error) }
            return
        }

        _estado.update { it.copy(guardando = true, error = null) }

        viewModelScope.launch {
            val resultado = contenido.guardarPregunta(
                preguntaId = preguntaId,
                categoriaId = actual.categoriaId,
                texto = actual.texto,
                palabrasClave = actual.palabrasClave,
                textoRespuesta = actual.respuesta
            )

            if (resultado.isSuccess) {
                _estado.update { it.copy(guardando = false, guardado = true) }
            } else {
                _estado.update {
                    it.copy(
                        guardando = false,
                        error = resultado.exceptionOrNull()?.message
                            ?: "No se pudo guardar la pregunta. Intenta de nuevo."
                    )
                }
            }
        }
    }
}
