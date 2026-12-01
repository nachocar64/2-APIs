package com.example.a2apis.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.graphics.Color
import coil.compose.SubcomposeAsyncImage
import com.example.a2apis.R
import com.example.a2apis.model.Personaje
import com.example.a2apis.ui.list.FiltroOrigen

@Composable
fun PersonajeCard(
    personaje: Personaje,
    esFavorito: Boolean,
    onFavoritoClick: () -> Unit
) {
    val colores = MaterialTheme.colorScheme
    val esPony = personaje.origen == FiltroOrigen.PONY.origen
    val fondo = if (esPony) colores.tertiaryContainer else colores.secondaryContainer
    val texto = if (esPony) colores.onTertiaryContainer else colores.onSecondaryContainer
    val origen = if (esPony) R.string.origen_pony else R.string.origen_pokemon

    Card(colors = CardDefaults.cardColors(containerColor = fondo, contentColor = texto)) {
        Box(
            modifier = Modifier.fillMaxWidth().height(128.dp)
                .background(colores.surface.copy(alpha = 0.45f)),
            contentAlignment = Alignment.Center
        ) {
            if (personaje.imagenUrl == null) {
                SinImagen()
            } else {
                SubcomposeAsyncImage(
                    model = personaje.imagenUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize().padding(10.dp),
                    loading = {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        }
                    },
                    error = {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            SinImagen()
                        }
                    }
                )
            }
            IconButton(
                onClick = onFavoritoClick,
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Icon(
                    imageVector = if (esFavorito) {
                        Icons.Default.Favorite
                    } else {
                        Icons.Default.FavoriteBorder
                    },
                    contentDescription = if (esFavorito) {
                        "Quitar de favoritos"
                    } else {
                        "Agregar a favoritos"
                    },
                    tint = if (esFavorito) {
                        Color(0xFFE53935)
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(personaje.nombre, style = MaterialTheme.typography.titleMedium)
            Text(stringResource(origen), style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun SinImagen() {
    Text(
        stringResource(R.string.sin_imagen),
        style = MaterialTheme.typography.bodySmall,
        textAlign = TextAlign.Center
    )
}
