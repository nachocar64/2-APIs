package com.example.a2apis

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.a2apis.ui.favoritos.FavoritosScreen
import com.example.a2apis.ui.favoritos.FavoritosViewModel
import com.example.a2apis.ui.list.PersonajeListScreen
import com.example.a2apis.ui.list.PersonajeListViewModel
import com.example.a2apis.ui.theme._2APIsTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val viewModel = ViewModelProvider(this)[
            PersonajeListViewModel::class.java
        ]

        val favoritosViewModel = ViewModelProvider(this)[
            FavoritosViewModel::class.java
        ]

        setContent {
            _2APIsTheme {

                var verFavoritos by rememberSaveable {
                    mutableStateOf(false)
                }

                BackHandler(enabled = verFavoritos) {
                    verFavoritos = false
                }

                if (verFavoritos) {

                    val estado by favoritosViewModel.estado
                        .collectAsStateWithLifecycle()

                    FavoritosScreen(
                        estado = estado,
                        onVolver = {
                            verFavoritos = false
                        },
                        onQuitar = favoritosViewModel::quitar
                    )

                } else {

                    val estado by viewModel.estado
                        .collectAsStateWithLifecycle()

                    PersonajeListScreen(
                        estado = estado,
                        onBuscar = viewModel::buscar,
                        onFiltrar = viewModel::filtrar,
                        onReintentar = viewModel::reintentar,
                        onFavoritoClick = viewModel::alternarFavorito,
                        onVerFavoritos = {
                            verFavoritos = true
                        },
                        onActualizar = viewModel::actualizar
                    )
                }
            }
        }
    }
}