package com.example.a2apis.data.mapper

import com.example.a2apis.data.local.FavoritoEntity
import com.example.a2apis.data.local.PersonajeCacheEntity
import com.example.a2apis.model.Personaje

fun FavoritoEntity.aPersonaje(): Personaje =
    Personaje(
        id = id,
        nombre = nombre,
        imagenUrl = imagenUrl,
        origen = origen
    )

fun Personaje.aEntidadFavorito(): FavoritoEntity =
    FavoritoEntity(
        id = id,
        nombre = nombre,
        imagenUrl = imagenUrl,
        origen = origen
    )

fun PersonajeCacheEntity.aPersonaje(): Personaje =
    Personaje(
        id = id,
        nombre = nombre,
        imagenUrl = imagenUrl,
        origen = origen
    )

fun Personaje.aEntidadCache(): PersonajeCacheEntity =
    PersonajeCacheEntity(
        id = id,
        nombre = nombre,
        imagenUrl = imagenUrl,
        origen = origen
    )