package com.example.info_ciudadana.ui.historial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.info_ciudadana.data.entidad.Mensaje
import com.example.info_ciudadana.data.repositorio.ConversacionRepositorio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoDetalleConversacion(
    val titulo: String = "",
    val mensajes: List<Mensaje> = emptyList(),
    val cargando: Boolean = true,
    val noEncontrada: Boolean = false
)

class DetalleConversacionViewModel(
    private val repositorio: ConversacionRepositorio,
    private val usuarioId: Long,
    private val conversacionId: Long
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoDetalleConversacion())
    val estado: StateFlow<EstadoDetalleConversacion> = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            val conversacion = repositorio.obtenerConversacion(conversacionId)
            if (conversacion == null || conversacion.usuarioId != usuarioId) {
                _estado.value = EstadoDetalleConversacion(cargando = false, noEncontrada = true)
                return@launch
            }

            _estado.update { it.copy(titulo = conversacion.titulo, cargando = false) }
            repositorio.observarMensajes(conversacionId).collect { mensajes ->
                _estado.update { it.copy(mensajes = mensajes) }
            }
        }
    }

    fun eliminar(alEliminar: () -> Unit) {
        viewModelScope.launch {
            val conversacion = repositorio.obtenerConversacion(conversacionId) ?: return@launch
            repositorio.eliminar(conversacion)
            alEliminar()
        }
    }
}
