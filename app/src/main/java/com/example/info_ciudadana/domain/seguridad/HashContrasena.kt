package com.example.info_ciudadana.domain.seguridad

import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object HashContrasena {
    private const val ITERACIONES_LEGADO = 10000
    private const val ITERACIONES_NUEVAS = 210000
    private const val LONGITUD_BITS = 256
    private const val PREFIJO = "pbkdf2\$sha256\$"

    fun generarSal(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.toHex()
    }

    fun calcular(contrasena: String, sal: String): String {
        val hash = calcularConIteraciones(contrasena, sal, ITERACIONES_NUEVAS) ?: return ""
        return PREFIJO + ITERACIONES_NUEVAS + "$" + hash
    }

    fun verificar(contrasena: String, sal: String, hashGuardado: String): Boolean {
        if (hashGuardado.startsWith(PREFIJO)) {
            val partes = hashGuardado.removePrefix(PREFIJO).split('$', limit = 2)
            if (partes.size != 2) return false
            val iteraciones = partes[0].toIntOrNull() ?: return false
            val hash = calcularConIteraciones(contrasena, sal, iteraciones) ?: return false
            return hash == partes[1]
        }
        val hashLegado = calcularConIteraciones(contrasena, sal, ITERACIONES_LEGADO) ?: return false
        return hashLegado == hashGuardado
    }

    private fun calcularConIteraciones(contrasena: String, sal: String, iteraciones: Int): String? {
        val salBytes = sal.desdeHex() ?: return null
        val especificacion = PBEKeySpec(
            contrasena.toCharArray(),
            salBytes,
            iteraciones,
            LONGITUD_BITS
        )
        val fabrica = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        return fabrica.generateSecret(especificacion).encoded.toHex()
    }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

    private fun String.desdeHex(): ByteArray? {
        if (length % 2 != 0 || !matches(Regex("[0-9a-fA-F]+"))) return null
        return runCatching {
            ByteArray(length / 2) { substring(it * 2, it * 2 + 2).toInt(16).toByte() }
        }.getOrNull()
    }
}
