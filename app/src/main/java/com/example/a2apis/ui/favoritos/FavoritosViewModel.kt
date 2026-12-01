package com.example.a2apis.ui.favoritos

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a2apis.data.local.PersonajeDatabase
import com.example.a2apis.data.repository.FavoritosRepository
import com.example.a2apis.model.Personaje
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FavoritosUiState(
    val favoritos: List<Personaje> = emptyList(),
    val cargando: Boolean = true
)

class FavoritosViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = FavoritosRepository(
        PersonajeDatabase.obtener(application).favoritoDao()
    )

    val estado = repository.observarFavoritos()
        .map { personajes ->
            FavoritosUiState(
                favoritos = personajes,
                cargando = false
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = FavoritosUiState()
        )

    fun quitar(personaje: Personaje) {
        viewModelScope.launch {
            repository.quitar(personaje)
        }
    }
}