package com.example.a2apis.data.repository

import com.example.a2apis.data.local.FavoritoDao
import com.example.a2apis.data.mapper.aEntidadFavorito
import com.example.a2apis.data.mapper.aPersonaje
import com.example.a2apis.model.Personaje
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavoritosRepository(
    private val dao: FavoritoDao
) {

    fun observarFavoritos(): Flow<List<Personaje>> =
        dao.observarFavoritos().map { entidades ->
            entidades.map { it.aPersonaje() }
        }

    fun observarIds(): Flow<Set<String>> =
        dao.observarIdsFavoritos().map {
            it.toSet()
        }

    suspend fun agregar(personaje: Personaje) {
        dao.insertar(personaje.aEntidadFavorito())
    }

    suspend fun quitar(personaje: Personaje) {
        dao.eliminarPorId(
            personaje.id,
            personaje.origen
        )
    }
}