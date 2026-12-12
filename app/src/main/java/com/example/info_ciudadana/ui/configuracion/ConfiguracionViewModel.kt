package com.example.info_ciudadana.ui.configuracion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.info_ciudadana.data.preferencias.PreferenciasApp
import com.example.info_ciudadana.data.repositorio.ConversacionRepositorio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoConfiguracion(
    val borrando: Boolean = false,
    val historialBorrado: Boolean = false,
    val error: String? = null
)

class ConfiguracionViewModel(
    private val repositorio: ConversacionRepositorio,
    private val preferencias: PreferenciasApp,
    private val usuarioId: Long
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoConfiguracion())
    val estado: StateFlow<EstadoConfiguracion> = _estado.asStateFlow()

    val escalaTexto: StateFlow<Float> = preferencias.escalaTexto

    fun aumentarTexto() = preferencias.aumentarTexto()

    fun disminuirTexto() = preferencias.disminuirTexto()

    fun restablecerTexto() = preferencias.restablecerTexto()

    fun borrarHistorial() {
        if (_estado.value.borrando) return

        _estado.update { it.copy(borrando = true, historialBorrado = false, error = null) }
        viewModelScope.launch {
            try {
                repositorio.eliminarTodas(usuarioId)
                _estado.update { it.copy(borrando = false, historialBorrado = true) }
            } catch (error: Exception) {
                _estado.update {
                    it.copy(
                        borrando = false,
                        error = "No se pudo borrar el historial. Intenta de nuevo."
                    )
                }
            }
        }
    }

    fun limpiarMensajes() {
        _estado.update { it.copy(historialBorrado = false, error = null) }
    }
}
