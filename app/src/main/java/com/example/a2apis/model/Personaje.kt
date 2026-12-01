package com.example.a2apis.model

data class Personaje(
    val id: Int,
    val nombre: String,
    val imagenUrl: String?,
    val origen: String
) {
    val clave: String
        get() = "$origen:$id"
}
