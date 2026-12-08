package com.example.info_ciudadana.data.sesion

import android.content.Context

class SesionUsuario(context: Context) {
    private val preferencias = context.applicationContext
        .getSharedPreferences("sesion", Context.MODE_PRIVATE)

    fun iniciar(usuarioId: Long) {
        preferencias.edit().putLong(CLAVE_USUARIO_ID, usuarioId).apply()
    }

    fun obtenerUsuarioId(): Long? =
        preferencias.getLong(CLAVE_USUARIO_ID, SIN_SESION).takeIf { it != SIN_SESION }

    fun cerrar() {
        preferencias.edit().remove(CLAVE_USUARIO_ID).apply()
    }

    companion object {
        private const val CLAVE_USUARIO_ID = "usuario_id"
        private const val SIN_SESION = -1L
    }
}
