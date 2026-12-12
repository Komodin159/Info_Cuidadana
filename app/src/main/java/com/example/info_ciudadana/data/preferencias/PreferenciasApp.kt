package com.example.info_ciudadana.data.preferencias

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.roundToInt

class PreferenciasApp(context: Context) {

    private val preferencias = context.applicationContext
        .getSharedPreferences("configuracion", Context.MODE_PRIVATE)

    private val _escalaTexto = MutableStateFlow(
        preferencias.getFloat(CLAVE_ESCALA_TEXTO, DEFECTO).coerceIn(MINIMA, MAXIMA)
    )
    val escalaTexto: StateFlow<Float> = _escalaTexto.asStateFlow()

    fun aumentarTexto() = cambiarEscala(_escalaTexto.value + PASO)

    fun disminuirTexto() = cambiarEscala(_escalaTexto.value - PASO)

    fun restablecerTexto() = cambiarEscala(DEFECTO)

    private fun cambiarEscala(valor: Float) {
        val limitada = valor.coerceIn(MINIMA, MAXIMA)
        val redondeada = (limitada * 10f).roundToInt() / 10f
        if (redondeada == _escalaTexto.value) return
        preferencias.edit().putFloat(CLAVE_ESCALA_TEXTO, redondeada).apply()
        _escalaTexto.value = redondeada
    }

    companion object {
        const val MINIMA = 0.8f
        const val MAXIMA = 1.4f
        const val DEFECTO = 1.0f
        private const val PASO = 0.1f
        private const val CLAVE_ESCALA_TEXTO = "escala_texto"
    }
}
