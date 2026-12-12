package com.example.info_ciudadana.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.info_ciudadana.data.entidad.Categoria
import com.example.info_ciudadana.data.entidad.Pregunta
import com.example.info_ciudadana.data.entidad.Roles
import com.example.info_ciudadana.data.repositorio.ContenidoRepositorio
import com.example.info_ciudadana.data.repositorio.UsuarioRepositorio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoAdministracion(
    val cargando: Boolean = true,
    val esAdministrador: Boolean = false,
    val categorias: List<Categoria> = emptyList(),
    val preguntas: List<Pregunta> = emptyList(),
    val filtroCategoriaId: Long? = null,
    val error: String? = null
) {
    val preguntasFiltradas: List<Pregunta>
        get() = filtroCategoriaId?.let { id ->
            preguntas.filter { it.categoriaId == id }
        } ?: preguntas
}

class AdministracionViewModel(
    private val contenido: ContenidoRepositorio,
    private val usuarios: UsuarioRepositorio,
    private val usuarioId: Long
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoAdministracion())
    val estado: StateFlow<EstadoAdministracion> = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            val usuario = usuarios.buscarPorId(usuarioId)
            if (usuario?.rol != Roles.ADMINISTRADOR) {
                _estado.update { it.copy(cargando = false, esAdministrador = false) }
                return@launch
            }

            _estado.update { it.copy(esAdministrador = true) }

            launch {
                contenido.observarCategorias().collect { categorias ->
                    _estado.update { it.copy(categorias = categorias) }
                }
            }

            launch {
                contenido.observarPreguntas().collect { preguntas ->
                    _estado.update { it.copy(preguntas = preguntas, cargando = false) }
                }
            }
        }
    }

    fun filtrarPorCategoria(categoriaId: Long?) {
        _estado.update { it.copy(filtroCategoriaId = categoriaId) }
    }

    fun eliminar(pregunta: Pregunta) {
        viewModelScope.launch {
            try {
                contenido.eliminarPregunta(pregunta)
            } catch (error: Exception) {
                _estado.update {
                    it.copy(error = "No se pudo eliminar la pregunta. Intenta de nuevo.")
                }
            }
        }
    }
}
