package com.example.a2apis.data.mapper

import com.example.a2apis.data.remote.mlp.PonyDto
import com.example.a2apis.model.Personaje
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MlpMapperTest {
    private val pony = PonyDto(
        alias = null, id = 1, image = null, kind = null, name = "Twilight Sparkle",
        occupation = null, residence = null, sex = null, url = null
    )

    @Test
    fun usaLaPrimeraImagenValida() {
        val imagen = "https://example.com/twilight.png"
        val dto = pony.copy(image = listOf(null, "url inválida", imagen, "https://example.com/otra.png"))

        assertEquals(Personaje(1, "Twilight Sparkle", imagen, "My Little Pony"), dto.aPersonaje())
    }

    @Test
    fun conservaElPersonajeSiFaltaLaImagen() {
        assertEquals(Personaje(1, "Twilight Sparkle", null, "My Little Pony"), pony.aPersonaje())
    }

    @Test
    fun omiteRegistrosSinIdentidad() {
        assertNull(pony.copy(id = null).aPersonaje())
        assertNull(pony.copy(name = " ").aPersonaje())
    }
}
