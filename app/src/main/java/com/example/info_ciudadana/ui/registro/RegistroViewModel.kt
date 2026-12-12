package com.example.info_ciudadana.ui.registro

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.info_ciudadana.data.repositorio.UsuarioRepositorio
import com.example.info_ciudadana.data.sesion.SesionUsuario
import com.example.info_ciudadana.domain.validacion.ValidadorUsuario
import kotlinx.coroutines.launch

data class EstadoRegistro(
    val nombre: String = "",
    val correo: String = "",
    val contrasena: String = "",
    val confirmacion: String = "",
    val cargando: Boolean = false,
    val error: String? = null
)

class RegistroViewModel(
    private val repositorio: UsuarioRepositorio,
    private val sesion: SesionUsuario
) : ViewModel() {

    var estado by mutableStateOf(EstadoRegistro())
        private set

    fun cambiarNombre(valor: String) {
        estado = estado.copy(nombre = valor, error = null)
    }

    fun cambiarCorreo(valor: String) {
        estado = estado.copy(correo = valor, error = null)
    }

    fun cambiarContrasena(valor: String) {
        estado = estado.copy(contrasena = valor, error = null)
    }

    fun cambiarConfirmacion(valor: String) {
        estado = estado.copy(confirmacion = valor, error = null)
    }

    fun registrar(alRegistrar: () -> Unit) {
        val error = ValidadorUsuario.validarNombre(estado.nombre)
            ?: ValidadorUsuario.validarCorreo(estado.correo)
            ?: ValidadorUsuario.validarContrasena(estado.contrasena)
        if (error != null) {
            estado = estado.copy(error = error)
            return
        }
        if (estado.contrasena != estado.confirmacion) {
            estado = estado.copy(error = "Las contraseñas no coinciden")
            return
        }

        viewModelScope.launch {
            estado = estado.copy(cargando = true, error = null)
            val resultado = repositorio.registrar(
                estado.nombre,
                estado.correo,
                estado.contrasena
            )
            val usuario = resultado.getOrNull()
            if (usuario == null) {
                estado = estado.copy(
                    cargando = false,
                    error = resultado.exceptionOrNull()?.message ?: "No se pudo crear la cuenta"
                )
            } else {
                sesion.iniciar(usuario.id)
                estado = estado.copy(cargando = false)
                alRegistrar()
            }
        }
    }
}
