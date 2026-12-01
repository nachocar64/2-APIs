package com.example.a2apis.data.local

import androidx.room.Entity

@Entity(
    tableName = "personaje_cache",
    primaryKeys = ["id", "origen"]
)
data class PersonajeCacheEntity(
    val id: Int,
    val nombre: String,
    val imagenUrl: String?,
    val origen: String
)