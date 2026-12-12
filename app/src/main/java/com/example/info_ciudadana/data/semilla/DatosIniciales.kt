package com.example.info_ciudadana.data.semilla

import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.info_ciudadana.BuildConfig
import com.example.info_ciudadana.data.entidad.Roles
import com.example.info_ciudadana.domain.seguridad.HashContrasena

object DatosIniciales {
    private const val ADMIN_NOMBRE = "Administrador"
    private val ADMIN_CORREO = BuildConfig.ADMIN_CORREO
    private val ADMIN_CONTRASENA = BuildConfig.ADMIN_CONTRASENA

    private const val TEXTO_SALUD_MENTAL = "¿Dónde pido ayuda en salud mental?"
    private const val CLAVES_SALUD_MENTAL_VIEJAS =
        "salud mental, psicologia, emocional, crisis, ayuda, tristeza"
    private const val CLAVES_SALUD_MENTAL_NUEVAS =
        "salud mental, psicologia, emocional, crisis, tristeza, depresion, ansiedad, suicidio"

    private fun insertarAdministrador(db: SupportSQLiteDatabase) {
        val sal = HashContrasena.generarSal()
        db.execSQL(
            "INSERT INTO usuarios (nombre, correo, contrasenaHash, sal, rol, fechaRegistro) VALUES (?, ?, ?, ?, ?, ?)",
            arrayOf<Any?>(
                ADMIN_NOMBRE,
                ADMIN_CORREO,
                HashContrasena.calcular(ADMIN_CONTRASENA, sal),
                sal,
                Roles.ADMINISTRADOR,
                System.currentTimeMillis()
            )
        )
    }

    fun insertarContenido(db: SupportSQLiteDatabase) {
        DatosBogota.categorias.forEach { categoria ->
            db.execSQL(
                "INSERT INTO categorias (nombre, descripcion) VALUES (?, ?)",
                arrayOf<Any?>(categoria.nombre, categoria.descripcion)
            )
            val categoriaId = obtenerIdCategoria(db, categoria.nombre)

            categoria.preguntas.forEach { pregunta ->
                db.execSQL(
                    "INSERT INTO preguntas (categoriaId, texto, palabrasClave) VALUES (?, ?, ?)",
                    arrayOf<Any?>(categoriaId, pregunta.texto, pregunta.palabrasClave)
                )
                val preguntaId = db.query(
                    "SELECT id FROM preguntas WHERE texto = ?",
                    arrayOf<Any?>(pregunta.texto)
                ).use { cursor ->
                    cursor.moveToFirst()
                    cursor.getLong(0)
                }

                db.execSQL(
                    "INSERT INTO respuestas (preguntaId, texto) VALUES (?, ?)",
                    arrayOf<Any?>(preguntaId, pregunta.respuesta)
                )
            }
        }
    }

    private fun obtenerIdCategoria(db: SupportSQLiteDatabase, nombre: String): Long =
        db.query(
            "SELECT id FROM categorias WHERE nombre = ?",
            arrayOf<Any?>(nombre)
        ).use { cursor ->
            cursor.moveToFirst()
            cursor.getLong(0)
        }

    fun asegurarContenido(db: SupportSQLiteDatabase) {
        val total = db.query("SELECT COUNT(*) FROM categorias").use { cursor ->
            cursor.moveToFirst()
            cursor.getLong(0)
        }
        if (total == 0L) {
            insertarContenido(db)
        }
    }

    fun asegurarAdministrador(db: SupportSQLiteDatabase) {
        if (ADMIN_CORREO.isBlank() || ADMIN_CONTRASENA.isBlank()) return

        val existe = db.query(
            "SELECT COUNT(*) FROM usuarios WHERE rol = ?",
            arrayOf<Any?>(Roles.ADMINISTRADOR)
        ).use { cursor ->
            cursor.moveToFirst()
            cursor.getLong(0) > 0
        }
        if (!existe) {
            insertarAdministrador(db)
        }
    }

    fun asegurarClavesSaludMental(db: SupportSQLiteDatabase) {
        db.execSQL(
            "UPDATE preguntas SET palabrasClave = ? WHERE texto = ? AND palabrasClave = ?",
            arrayOf<Any?>(
                CLAVES_SALUD_MENTAL_NUEVAS,
                TEXTO_SALUD_MENTAL,
                CLAVES_SALUD_MENTAL_VIEJAS
            )
        )
    }
}
