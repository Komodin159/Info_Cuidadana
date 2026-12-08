package com.example.info_ciudadana.data.entidad

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "mensajes",
    foreignKeys = [
        ForeignKey(
            entity = Conversacion::class,
            parentColumns = ["id"],
            childColumns = ["conversacionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("conversacionId")]
)
data class Mensaje(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val conversacionId: Long,
    val autor: String,
    val texto: String,
    val fecha: Long
)
