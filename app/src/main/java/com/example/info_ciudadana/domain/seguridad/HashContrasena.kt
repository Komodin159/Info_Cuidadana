package com.example.info_ciudadana.domain.seguridad

import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object HashContrasena {
    private const val ITERACIONES = 10000
    private const val LONGITUD_BITS = 256

    fun generarSal(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.toHex()
    }

    fun calcular(contrasena: String, sal: String): String {
        val especificacion = PBEKeySpec(
            contrasena.toCharArray(),
            sal.desdeHex(),
            ITERACIONES,
            LONGITUD_BITS
        )
        val fabrica = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        return fabrica.generateSecret(especificacion).encoded.toHex()
    }

    fun verificar(contrasena: String, sal: String, hashGuardado: String): Boolean =
        calcular(contrasena, sal) == hashGuardado

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

    private fun String.desdeHex(): ByteArray =
        ByteArray(length / 2) { substring(it * 2, it * 2 + 2).toInt(16).toByte() }
}
