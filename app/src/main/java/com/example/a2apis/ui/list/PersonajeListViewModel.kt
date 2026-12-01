package com.example.a2apis.ui.list

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a2apis.data.local.PersonajeDatabase
import com.example.a2apis.data.repository.FavoritosRepository
import com.example.a2apis.data.repository.PersonajeRepository
import com.example.a2apis.model.Personaje
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class FiltroOrigen(val origen: String?) {
    TODOS(null),
    PONY("My Little Pony"),
    POKEMON("Pokemon")
}

sealed interface EstadoCarga {
    data object Cargando : EstadoCarga
    data object Error : EstadoCarga

    data class Exito(
        val personajes: List<Personaje>
    ) : EstadoCarga
}

data class PersonajeUiState(
    val carga: EstadoCarga = EstadoCarga.Cargando,
    val consulta: String = "",
    val filtro: FiltroOrigen = FiltroOrigen.TODOS,
    val favoritosIds: Set<String> = emptySet()
) {
    val personajesVisibles: List<Personaje>
        get() {
            val termino = consulta.trim()

            return (carga as? EstadoCarga.Exito)
                ?.personajes.orEmpty()
                .filter { personaje ->
                    (filtro.origen == null ||
                            personaje.origen == filtro.origen) &&
                            personaje.nombre.contains(
                                termino,
                                ignoreCase = true
                            )
                }
        }
}

class PersonajeListViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = PersonajeRepository()

    private val baseDeDatos =
        PersonajeDatabase.obtener(application)

    private val favoritosRepository =
        FavoritosRepository(baseDeDatos.favoritoDao())

    private val _estado = MutableStateFlow(PersonajeUiState())

    val estado = combine(
        _estado,
        favoritosRepository.observarIds()
    ) { estadoActual, favoritos ->
        estadoActual.copy(favoritosIds = favoritos)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PersonajeUiState()
    )

    private var cargaJob: Job? = null

    init {
        cargarPersonajes()
    }

    fun buscar(consulta: String) {
        _estado.update {
            it.copy(consulta = consulta)
        }
    }

    fun filtrar(filtro: FiltroOrigen) {
        _estado.update {
            it.copy(filtro = filtro)
        }
    }

    fun reintentar() {
        if (_estado.value.carga == EstadoCarga.Error) {
            cargarPersonajes()
        }
    }

    private fun cargarPersonajes() {
        cargaJob?.cancel()

        _estado.update {
            it.copy(carga = EstadoCarga.Cargando)
        }

        cargaJob = viewModelScope.launch {

            val carga = try {
                EstadoCarga.Exito(repository.obtenerTodos())
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (_: Exception) {
                EstadoCarga.Error
            }

            _estado.update {
                it.copy(carga = carga)
            }
        }
    }

    fun alternarFavorito(personaje: Personaje) {

        val esFavorito =
            personaje.clave in estado.value.favoritosIds

        viewModelScope.launch {
            if (esFavorito) {
                favoritosRepository.quitar(personaje)
            } else {
                favoritosRepository.agregar(personaje)
            }
        }
    }
}