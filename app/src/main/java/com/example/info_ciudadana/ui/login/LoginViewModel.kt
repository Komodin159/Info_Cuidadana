package com.example.info_ciudadana.ui.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.info_ciudadana.data.repositorio.UsuarioRepositorio
import com.example.info_ciudadana.data.sesion.SesionUsuario
import com.example.info_ciudadana.domain.validacion.ValidadorUsuario
import kotlinx.coroutines.launch

data class EstadoLogin(
    val correo: String = "",
    val contrasena: String = "",
    val cargando: Boolean = false,
    val error: String? = null
)

class LoginViewModel(
    private val repositorio: UsuarioRepositorio,
    private val sesion: SesionUsuario
) : ViewModel() {

    var estado by mutableStateOf(EstadoLogin())
        private set

    fun cambiarCorreo(valor: String) {
        estado = estado.copy(correo = valor, error = null)
    }

    fun cambiarContrasena(valor: String) {
        estado = estado.copy(contrasena = valor, error = null)
    }

    fun entrar(alEntrar: () -> Unit) {
        val errorCorreo = ValidadorUsuario.validarCorreo(estado.correo)
        if (errorCorreo != null) {
            estado = estado.copy(error = errorCorreo)
            return
        }
        if (estado.contrasena.isBlank()) {
            estado = estado.copy(error = "La contraseña es obligatoria")
            return
        }

        viewModelScope.launch {
            estado = estado.copy(cargando = true, error = null)
            val usuario = repositorio.iniciarSesion(estado.correo, estado.contrasena)
            if (usuario == null) {
                estado = estado.copy(cargando = false, error = "Correo o contraseña incorrectos")
            } else {
                sesion.iniciar(usuario.id)
                estado = estado.copy(cargando = false)
                alEntrar()
            }
        }
    }
}
