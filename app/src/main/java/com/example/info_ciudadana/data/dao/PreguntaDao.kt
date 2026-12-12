package com.example.info_ciudadana.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.info_ciudadana.data.entidad.Pregunta
import kotlinx.coroutines.flow.Flow

@Dao
interface PreguntaDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(pregunta: Pregunta): Long

    @Update
    suspend fun actualizar(pregunta: Pregunta)

    @Delete
    suspend fun eliminar(pregunta: Pregunta)

    @Query("SELECT * FROM preguntas ORDER BY texto")
    fun observarTodas(): Flow<List<Pregunta>>

    @Query("SELECT * FROM preguntas WHERE categoriaId = :categoriaId ORDER BY texto")
    fun observarPorCategoria(categoriaId: Long): Flow<List<Pregunta>>

    @Query("SELECT * FROM preguntas WHERE categoriaId = :categoriaId ORDER BY texto")
    suspend fun obtenerPorCategoria(categoriaId: Long): List<Pregunta>

    @Query("SELECT * FROM preguntas ORDER BY id")
    suspend fun obtenerTodas(): List<Pregunta>

    @Query("SELECT * FROM preguntas WHERE id = :id")
    suspend fun buscarPorId(id: Long): Pregunta?

    @Query("SELECT COUNT(*) FROM preguntas WHERE texto = :texto COLLATE NOCASE AND id != :excluirId")
    suspend fun contarPorTexto(texto: String, excluirId: Long): Int
}
