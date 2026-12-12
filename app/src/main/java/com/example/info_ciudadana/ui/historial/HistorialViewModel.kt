package com.example.info_ciudadana.ui.historial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.info_ciudadana.data.entidad.Conversacion
import com.example.info_ciudadana.data.repositorio.ConversacionRepositorio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class EstadoHistorial(
    val conversaciones: List<Conversacion> = emptyList(),
    val cargando: Boolean = true
)

class HistorialViewModel(
    private val repositorio: ConversacionRepositorio,
    private val usuarioId: Long
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoHistorial())
    val estado: StateFlow<EstadoHistorial> = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            repositorio.observarConversaciones(usuarioId).collect { conversaciones ->
                _estado.value = EstadoHistorial(
                    conversaciones = conversaciones,
                    cargando = false
                )
            }
        }
    }

    fun eliminar(conversacion: Conversacion) {
        viewModelScope.launch {
            repositorio.eliminar(conversacion)
        }
    }

    fun borrarTodo() {
        viewModelScope.launch {
            repositorio.eliminarTodas(usuarioId)
        }
    }
}
