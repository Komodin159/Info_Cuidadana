package com.example.info_ciudadana.data.semilla

import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.info_ciudadana.data.entidad.Roles
import com.example.info_ciudadana.domain.seguridad.HashContrasena

object DatosIniciales {
    private const val ADMIN_NOMBRE = "Administrador"
    private const val ADMIN_CORREO = "admin@bogota.gov.co"
    private const val ADMIN_CONTRASENA = "Admin2026*"

    fun insertarAdministrador(db: SupportSQLiteDatabase) {
        val sal = HashContrasena.generarSal()
        db.execSQL(
            "INSERT INTO usuarios (nombre, correo, contrasenaHash, sal, rol, fechaRegistro) VALUES (?, ?, ?, ?, ?, ?)",
            arrayOf(
                ADMIN_NOMBRE,
                ADMIN_CORREO,
                HashContrasena.calcular(ADMIN_CONTRASENA, sal),
                sal,
                Roles.ADMINISTRADOR,
                System.currentTimeMillis()
            )
        )
    }
}
