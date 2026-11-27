package com.example.a2apis.data.repository

import com.example.a2apis.data.remote.mlp.MlpApiService
import com.example.a2apis.data.remote.mlp.PonyDto
import com.example.a2apis.data.remote.mlp.PonyResponse
import com.example.a2apis.data.remote.poke.PokeApiService
import com.example.a2apis.data.remote.poke.PokemonItemDto
import com.example.a2apis.data.remote.poke.PokemonListResponse
import com.example.a2apis.model.Personaje
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class PersonajeRepositoryTest {
    @Test
    fun combinaModelosDeLosDosServicios() {
        runBlocking {
            val ponyApi = object : MlpApiService {
                override suspend fun obtenerPersonajes(limite: Int, desplazamiento: Int): PonyResponse {
                    assertEquals(20, limite)
                    assertEquals(0, desplazamiento)
                    val pony = PonyDto(null, 1, null, null, "Twilight Sparkle", null, null, null, null)
                    return PonyResponse(listOf(pony), 200)
                }

                override suspend fun obtenerPersonaje(personaje: String) = error("Detalle inesperado")
            }
            val pokeApi = object : PokeApiService {
                override suspend fun obtenerPokemones(limite: Int, desplazamiento: Int): PokemonListResponse {
                    assertEquals(20, limite)
                    assertEquals(0, desplazamiento)
                    val pokemon = PokemonItemDto("bulbasaur", "https://pokeapi.co/api/v2/pokemon/1/")
                    return PokemonListResponse(1, null, listOf(pokemon))
                }

                override suspend fun obtenerPokemon(nombre: String) = error("Detalle inesperado")
            }

            val personajes: List<Personaje> = PersonajeRepository(ponyApi, pokeApi).obtenerTodos()
            assertEquals(listOf("Twilight Sparkle", "bulbasaur"), personajes.map(Personaje::nombre))
            assertEquals(listOf("My Little Pony", "Pokemon"), personajes.map(Personaje::origen))
        }
    }
}
