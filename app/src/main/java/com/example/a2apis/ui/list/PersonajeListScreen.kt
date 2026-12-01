package com.example.a2apis.ui.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.a2apis.model.Personaje
import com.example.a2apis.R
import com.example.a2apis.ui.components.EstadoContenido
import com.example.a2apis.ui.components.MensajeDeError
import com.example.a2apis.ui.components.PersonajeCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonajeListScreen(
    estado: PersonajeUiState,
    onBuscar: (String) -> Unit,
    onFiltrar: (FiltroOrigen) -> Unit,
    onReintentar: () -> Unit,
    onFavoritoClick: (Personaje) -> Unit,
    onVerFavoritos: () -> Unit,
    onActualizar: () -> Unit
) {
    val focusManager = LocalFocusManager.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.universo_personajes)) },
                actions = {
                    IconButton(onClick = onVerFavoritos) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Ver favoritos"
                        )
                    }
                    IconButton(
                        onClick = onActualizar,
                        enabled = !estado.actualizando
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Actualizar personajes"
                        )
                    }
                },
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

            if (estado.actualizando &&
                estado.carga is EstadoCarga.Exito
            ) {
                Text(
                    text = "Actualizando personajes...",
                    modifier = Modifier.padding(8.dp)
                )
            }

            if (estado.errorRed != null &&
                estado.carga is EstadoCarga.Exito
            ) {
                Text(
                    text = estado.errorRed,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(8.dp)
                )
            }

            when (estado.carga) {
                EstadoCarga.Cargando -> EstadoContenido {
                    CircularProgressIndicator()
                    Text(stringResource(R.string.cargando_personajes))
                }
                EstadoCarga.Error -> MensajeDeError(onReintentar)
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
                                items(personajes, key = { it.clave }) { personaje ->

                                    PersonajeCard(
                                        personaje = personaje,
                                        esFavorito = personaje.clave in estado.favoritosIds,
                                        onFavoritoClick = {
                                            onFavoritoClick(personaje)
                                        }
                                    )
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
