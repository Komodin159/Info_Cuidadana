package com.example.info_ciudadana.data.entidad

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "respuestas",
    foreignKeys = [
        ForeignKey(
            entity = Pregunta::class,
            parentColumns = ["id"],
            childColumns = ["preguntaId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("preguntaId")]
)
data class Respuesta(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val preguntaId: Long,
    val texto: String
)
