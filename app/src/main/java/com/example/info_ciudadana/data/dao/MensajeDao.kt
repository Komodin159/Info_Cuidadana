package com.example.info_ciudadana.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.info_ciudadana.data.entidad.Mensaje
import kotlinx.coroutines.flow.Flow

@Dao
interface MensajeDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(mensaje: Mensaje): Long

    @Query("SELECT * FROM mensajes WHERE conversacionId = :conversacionId ORDER BY fecha, id")
    fun observarPorConversacion(conversacionId: Long): Flow<List<Mensaje>>
}
