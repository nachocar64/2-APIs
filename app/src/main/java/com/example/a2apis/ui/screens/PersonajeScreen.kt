package com.example.a2apis.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.a2apis.R
import com.example.a2apis.model.Personaje
import com.example.a2apis.viewmodel.EstadoCarga
import com.example.a2apis.viewmodel.FiltroOrigen
import com.example.a2apis.viewmodel.PersonajeUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonajeScreen(
    estado: PersonajeUiState,
    onBuscar: (String) -> Unit,
    onFiltrar: (FiltroOrigen) -> Unit,
    onReintentar: () -> Unit
) {
    val focusManager = LocalFocusManager.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.universo_personajes)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).imePadding()) {
            OutlinedTextField(
                value = estado.consulta,
                onValueChange = onBuscar,
                label = { Text(stringResource(R.string.buscar_personaje)) },
                singleLine = true,
                shape = MaterialTheme.shapes.extraLarge,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FiltroOrigen.entries.forEach { filtro ->
                    FilterChip(
                        selected = estado.filtro == filtro,
                        onClick = { onFiltrar(filtro) },
                        label = { Text(stringResource(etiquetaFiltro(filtro))) }
                    )
                }
            }

            when (estado.carga) {
                EstadoCarga.Cargando -> EstadoContenido {
                    CircularProgressIndicator()
                    Text(stringResource(R.string.cargando_personajes))
                }
                EstadoCarga.Error -> EstadoContenido {
                    Text(
                        stringResource(R.string.error_personajes),
                        textAlign = TextAlign.Center
                    )
                    Button(onClick = onReintentar) {
                        Text(stringResource(R.string.reintentar))
                    }
                }
                is EstadoCarga.Exito -> {
                    val personajes = estado.personajesVisibles
                    if (personajes.isEmpty()) {
                        EstadoContenido {
                            Text(stringResource(R.string.sin_resultados), textAlign = TextAlign.Center)
                        }
                    } else {
                        key(estado.consulta, estado.filtro) {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(personajes, key = { "${it.origen}:${it.id}" }) { personaje ->
                                    PersonajeCard(personaje)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun etiquetaFiltro(filtro: FiltroOrigen): Int = when (filtro) {
    FiltroOrigen.TODOS -> R.string.filtro_todos
    FiltroOrigen.PONY -> R.string.origen_pony
    FiltroOrigen.POKEMON -> R.string.origen_pokemon
}

@Composable
private fun EstadoContenido(contenido: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) {
        contenido()
    }
}

@Composable
fun PersonajeCard(personaje: Personaje) {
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
