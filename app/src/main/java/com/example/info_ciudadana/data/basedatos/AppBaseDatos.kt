package com.example.info_ciudadana.data.basedatos

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.info_ciudadana.data.dao.CategoriaDao
import com.example.info_ciudadana.data.dao.ConversacionDao
import com.example.info_ciudadana.data.dao.MensajeDao
import com.example.info_ciudadana.data.dao.PreguntaDao
import com.example.info_ciudadana.data.dao.RespuestaDao
import com.example.info_ciudadana.data.dao.UsuarioDao
import com.example.info_ciudadana.data.entidad.Categoria
import com.example.info_ciudadana.data.entidad.Conversacion
import com.example.info_ciudadana.data.entidad.Mensaje
import com.example.info_ciudadana.data.entidad.Pregunta
import com.example.info_ciudadana.data.entidad.Respuesta
import com.example.info_ciudadana.data.entidad.Usuario
import com.example.info_ciudadana.data.semilla.DatosIniciales

@Database(
    entities = [
        Categoria::class,
        Pregunta::class,
        Respuesta::class,
        Usuario::class,
        Conversacion::class,
        Mensaje::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppBaseDatos : RoomDatabase() {
    abstract fun categoriaDao(): CategoriaDao
    abstract fun preguntaDao(): PreguntaDao
    abstract fun respuestaDao(): RespuestaDao
    abstract fun usuarioDao(): UsuarioDao
    abstract fun conversacionDao(): ConversacionDao
    abstract fun mensajeDao(): MensajeDao

    companion object {
        @Volatile
        private var instancia: AppBaseDatos? = null

        fun obtener(context: Context): AppBaseDatos =
            instancia ?: Room.databaseBuilder(
                context.applicationContext,
                AppBaseDatos::class.java,
                "info_ciudadana.db"
            )
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        DatosIniciales.asegurarAdministrador(db)
                        DatosIniciales.insertarContenido(db)
                    }

                    override fun onOpen(db: SupportSQLiteDatabase) {
                        DatosIniciales.asegurarContenido(db)
                        DatosIniciales.asegurarClavesSaludMental(db)
                    }
                })
                .build()
                .also { instancia = it }
    }
}
