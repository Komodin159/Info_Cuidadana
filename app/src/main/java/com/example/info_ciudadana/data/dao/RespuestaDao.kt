package com.example.info_ciudadana.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.info_ciudadana.data.entidad.Respuesta
import kotlinx.coroutines.flow.Flow

@Dao
interface RespuestaDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(respuesta: Respuesta): Long

    @Update
    suspend fun actualizar(respuesta: Respuesta)

    @Delete
    suspend fun eliminar(respuesta: Respuesta)

    @Query("SELECT * FROM respuestas WHERE preguntaId = :preguntaId")
    fun observarPorPregunta(preguntaId: Long): Flow<List<Respuesta>>

    @Query("SELECT * FROM respuestas WHERE preguntaId = :preguntaId ORDER BY id")
    suspend fun obtenerPorPregunta(preguntaId: Long): List<Respuesta>

    @Query("SELECT * FROM respuestas")
    suspend fun obtenerTodas(): List<Respuesta>
}
