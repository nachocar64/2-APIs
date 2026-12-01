package com.example.a2apis.data.repository

import com.example.a2apis.data.local.PersonajeCacheDao
import com.example.a2apis.data.mapper.aEntidadCache
import com.example.a2apis.data.mapper.aPersonaje
import com.example.a2apis.data.remote.RetrofitClient
import com.example.a2apis.data.remote.mlp.MlpApiService
import com.example.a2apis.data.remote.poke.PokeApiService
import com.example.a2apis.model.Personaje
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val LIMITE_POR_API = 20

class PersonajeRepository(
    private val mlpApiService: MlpApiService = RetrofitClient.mlpApiService,
    private val pokeApiService: PokeApiService = RetrofitClient.pokeApiService,
    private val cacheDao: PersonajeCacheDao? = null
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

    private fun dao(): PersonajeCacheDao =
        checkNotNull(cacheDao) {
            "PersonajeCacheDao no fue proporcionado"
        }

    fun observarPersonajes(): Flow<List<Personaje>> =
        dao().observarTodos().map { entidades ->
            entidades.map { it.aPersonaje() }
        }

    suspend fun hayPersonajesGuardados(): Boolean =
        dao().contar() > 0

    suspend fun actualizarCache() {
        val personajes = obtenerTodos()
        check(personajes.isNotEmpty()) {
            "Las APIs no devolvieron personajes"
        }
        dao().reemplazarTodos(
            personajes.map { it.aEntidadCache() }
        )
    }

}
