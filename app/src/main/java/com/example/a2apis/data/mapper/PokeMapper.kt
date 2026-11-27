package com.example.a2apis.data.mapper

import com.example.a2apis.data.remote.poke.PokemonItemDto
import com.example.a2apis.model.Personaje
import java.net.URI

private val rutaPokemon = Regex("/api/v2/pokemon/([0-9]+)/?")
private const val BASE_SPRITES =
    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon"

fun PokemonItemDto.aPersonaje(): Personaje? {
    val nombre = name?.takeIf { it.isNotBlank() } ?: return null
    val uri = url?.let { runCatching { URI(it) }.getOrNull() } ?: return null
    if (!uri.scheme.equals("https", ignoreCase = true) ||
        !uri.host.equals("pokeapi.co", ignoreCase = true)
    ) return null

    val id = rutaPokemon.matchEntire(uri.rawPath)
        ?.groupValues?.get(1)?.toIntOrNull()?.takeIf { it > 0 } ?: return null

    return Personaje(id, nombre, "$BASE_SPRITES/$id.png", "Pokemon")
}
