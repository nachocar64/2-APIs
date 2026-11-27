package com.example.a2apis.data.repository

import com.example.a2apis.data.mapper.aPersonaje
import com.example.a2apis.data.remote.RetrofitClient
import com.example.a2apis.data.remote.mlp.MlpApiService
import com.example.a2apis.data.remote.poke.PokeApiService
import com.example.a2apis.model.Personaje
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

private const val LIMITE_POR_API = 20

class PersonajeRepository(
    private val mlpApiService: MlpApiService = RetrofitClient.mlpApiService,
    private val pokeApiService: PokeApiService = RetrofitClient.pokeApiService
) {
    suspend fun obtenerPonies(): List<Personaje> =
        mlpApiService.obtenerPersonajes(limite = LIMITE_POR_API, desplazamiento = 0)
            .data.orEmpty().take(LIMITE_POR_API).mapNotNull { it?.aPersonaje() }

    suspend fun obtenerPokemones(): List<Personaje> =
        pokeApiService.obtenerPokemones(limite = LIMITE_POR_API, desplazamiento = 0)
            .results.orEmpty().take(LIMITE_POR_API).mapNotNull { it?.aPersonaje() }

    suspend fun obtenerTodos(): List<Personaje> = coroutineScope {
        val ponies = async { obtenerPonies() }
        val pokemones = async { obtenerPokemones() }
        ponies.await() + pokemones.await()
    }
}
