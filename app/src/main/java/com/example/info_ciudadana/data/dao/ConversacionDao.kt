package com.example.info_ciudadana.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.info_ciudadana.data.entidad.Conversacion
import kotlinx.coroutines.flow.Flow

@Dao
interface ConversacionDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(conversacion: Conversacion): Long

    @Update
    suspend fun actualizar(conversacion: Conversacion)

    @Delete
    suspend fun eliminar(conversacion: Conversacion)

    @Query("SELECT * FROM conversaciones WHERE usuarioId = :usuarioId ORDER BY fechaUltimoMensaje DESC")
    fun observarPorUsuario(usuarioId: Long): Flow<List<Conversacion>>

    @Query("SELECT * FROM conversaciones WHERE id = :id")
    suspend fun buscarPorId(id: Long): Conversacion?

    @Query("DELETE FROM conversaciones WHERE usuarioId = :usuarioId")
    suspend fun eliminarPorUsuario(usuarioId: Long)
}
