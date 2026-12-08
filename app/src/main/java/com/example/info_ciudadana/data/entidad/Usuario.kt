package com.example.info_ciudadana.data.entidad

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

object Roles {
    const val CIUDADANO = "CIUDADANO"
    const val ADMINISTRADOR = "ADMINISTRADOR"
}

@Entity(
    tableName = "usuarios",
    indices = [Index(value = ["correo"], unique = true)]
)
data class Usuario(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val correo: String,
    val contrasenaHash: String,
    val sal: String,
    val rol: String,
    val fechaRegistro: Long
)
