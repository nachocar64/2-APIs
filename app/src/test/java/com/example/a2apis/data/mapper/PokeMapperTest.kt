package com.example.a2apis.data.mapper

import com.example.a2apis.data.remote.poke.PokemonItemDto
import com.example.a2apis.model.Personaje
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PokeMapperTest {
    @Test
    fun extraeElIdYFormaLaUrlDelSprite() {
        val esperado = Personaje(
            25, "pikachu",
            "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/25.png",
            "Pokemon"
        )
        val url = "https://pokeapi.co/api/v2/pokemon/25"

        assertEquals(esperado, PokemonItemDto("pikachu", url).aPersonaje())
        assertEquals(esperado, PokemonItemDto("pikachu", "$url/").aPersonaje())
    }

    @Test
    fun omiteRegistrosConUrlInvalidaONombreAusente() {
        val url = "https://pokeapi.co/api/v2/pokemon/25/"
        assertNull(PokemonItemDto(null, url).aPersonaje())
        assertNull(PokemonItemDto("pikachu", null).aPersonaje())
        assertNull(PokemonItemDto("pikachu", "https://example.com/api/v2/pokemon/25/").aPersonaje())
        assertNull(PokemonItemDto("pikachu", "https://pokeapi.co/api/v2/pokemon/pikachu/").aPersonaje())
    }
}
