package com.example.a2apis.data.local

import androidx.room.Entity

@Entity(
    tableName = "favoritos",
    primaryKeys = ["id", "origen"]
)
data class FavoritoEntity(
    val id: Int,
    val nombre: String,
    val imagenUrl: String?,
    val origen: String,
    val agregadoEn: Long = System.currentTimeMillis()
)