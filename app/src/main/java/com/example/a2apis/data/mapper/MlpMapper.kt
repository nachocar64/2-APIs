package com.example.a2apis.data.mapper

import com.example.a2apis.data.remote.mlp.PonyDto
import com.example.a2apis.model.Personaje
import java.net.URI

fun PonyDto.aPersonaje(): Personaje? {
    val id = id?.takeIf { it > 0 } ?: return null
    val nombre = name?.takeIf { it.isNotBlank() } ?: return null
    val imagenUrl = image.orEmpty().filterNotNull().firstOrNull { url ->
        val uri = runCatching { URI(url) }.getOrNull()
        uri?.host != null &&
            (uri.scheme.equals("https", ignoreCase = true) ||
                uri.scheme.equals("http", ignoreCase = true))
    }

    return Personaje(id, nombre, imagenUrl, "My Little Pony")
}
