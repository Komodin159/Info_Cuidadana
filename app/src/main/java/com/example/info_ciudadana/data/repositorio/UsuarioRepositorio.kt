package com.example.info_ciudadana.data.repositorio

import com.example.info_ciudadana.data.dao.UsuarioDao
import com.example.info_ciudadana.data.entidad.Roles
import com.example.info_ciudadana.data.entidad.Usuario
import com.example.info_ciudadana.domain.seguridad.HashContrasena
import com.example.info_ciudadana.domain.validacion.ValidadorUsuario

class UsuarioRepositorio(private val usuarioDao: UsuarioDao) {

    suspend fun registrar(nombre: String, correo: String, contrasena: String): Result<Usuario> {
        ValidadorUsuario.validarNombre(nombre)?.let { return Result.failure(IllegalArgumentException(it)) }
        ValidadorUsuario.validarCorreo(correo)?.let { return Result.failure(IllegalArgumentException(it)) }
        ValidadorUsuario.validarContrasena(contrasena)?.let { return Result.failure(IllegalArgumentException(it)) }

        val correoLimpio = correo.trim().lowercase()
        if (usuarioDao.buscarPorCorreo(correoLimpio) != null) {
            return Result.failure(IllegalStateException("Ya existe una cuenta con ese correo"))
        }

        val sal = HashContrasena.generarSal()
        val usuario = Usuario(
            nombre = nombre.trim(),
            correo = correoLimpio,
            contrasenaHash = HashContrasena.calcular(contrasena, sal),
            sal = sal,
            rol = Roles.CIUDADANO,
            fechaRegistro = System.currentTimeMillis()
        )
        val id = usuarioDao.insertar(usuario)
        return Result.success(usuario.copy(id = id))
    }

    suspend fun buscarPorId(id: Long): Usuario? = usuarioDao.buscarPorId(id)

    suspend fun iniciarSesion(correo: String, contrasena: String): Usuario? {
        val usuario = usuarioDao.buscarPorCorreo(correo.trim().lowercase()) ?: return null
        return if (HashContrasena.verificar(contrasena, usuario.sal, usuario.contrasenaHash)) usuario else null
    }
}
