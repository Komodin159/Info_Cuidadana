package com.example.info_ciudadana.ui.inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.info_ciudadana.data.entidad.Categoria
import com.example.info_ciudadana.data.entidad.Usuario
import com.example.info_ciudadana.data.repositorio.ContenidoRepositorio
import com.example.info_ciudadana.data.repositorio.UsuarioRepositorio
import com.example.info_ciudadana.domain.modelo.PreguntaConRespuesta
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoInicio(
    val usuario: Usuario? = null,
    val categorias: List<Categoria> = emptyList(),
    val categoriaSeleccionada: Categoria? = null,
    val preguntas: List<PreguntaConRespuesta> = emptyList(),
    val cargandoPreguntas: Boolean = false
)

class InicioViewModel(
    private val usuarioRepositorio: UsuarioRepositorio,
    private val contenidoRepositorio: ContenidoRepositorio,
    private val usuarioId: Long
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoInicio())
    val estado: StateFlow<EstadoInicio> = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            val usuario = usuarioRepositorio.buscarPorId(usuarioId)
            _estado.update { it.copy(usuario = usuario) }
        }
        viewModelScope.launch {
            contenidoRepositorio.observarCategorias().collect { categorias ->
                _estado.update { it.copy(categorias = categorias) }
            }
        }
    }

    fun seleccionarCategoria(categoria: Categoria) {
        if (_estado.value.categoriaSeleccionada?.id == categoria.id) {
            _estado.update {
                it.copy(categoriaSeleccionada = null, preguntas = emptyList(), cargandoPreguntas = false)
            }
            return
        }

        _estado.update {
            it.copy(categoriaSeleccionada = categoria, preguntas = emptyList(), cargandoPreguntas = true)
        }

        viewModelScope.launch {
            val preguntas = contenidoRepositorio.obtenerPreguntas(categoria.id)
            _estado.update { actual ->
                if (actual.categoriaSeleccionada?.id == categoria.id) {
                    actual.copy(preguntas = preguntas, cargandoPreguntas = false)
                } else {
                    actual
                }
            }
        }
    }
}
