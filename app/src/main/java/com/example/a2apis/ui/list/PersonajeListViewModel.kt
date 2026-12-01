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
    val favoritosIds: Set<String> = emptySet(),
    val actualizando: Boolean = false,
    val errorRed: String? = null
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

private data class EstadoRed(
    val cargando: Boolean = true,
    val error: String? = null
)

private data class EstadoInterno(
    val consulta: String = "",
    val filtro: FiltroOrigen = FiltroOrigen.TODOS,
    val red: EstadoRed = EstadoRed()
)

class PersonajeListViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val baseDeDatos =
        PersonajeDatabase.obtener(application)

    private val repository = PersonajeRepository(
        cacheDao = baseDeDatos.personajeCacheDao()
    )

    private val favoritosRepository =
        FavoritosRepository(
            baseDeDatos.favoritoDao()
        )

    private val _estado = MutableStateFlow(
        EstadoInterno()
    )

    val estado = combine(
        repository.observarPersonajes(),
        _estado,
        favoritosRepository.observarIds()
    ) { personajes, interno, favoritos ->

        val carga = when {
            personajes.isNotEmpty() ->
                EstadoCarga.Exito(personajes)

            interno.red.cargando ->
                EstadoCarga.Cargando

            interno.red.error != null ->
                EstadoCarga.Error

            else ->
                EstadoCarga.Exito(emptyList())
        }

        PersonajeUiState(
            carga = carga,
            consulta = interno.consulta,
            filtro = interno.filtro,
            favoritosIds = favoritos,
            actualizando = interno.red.cargando,
            errorRed = interno.red.error
        )

    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PersonajeUiState()
    )

    private var cargaJob: Job? = null

    init {
        cargaJob = viewModelScope.launch {

            try {
                if (!repository.hayPersonajesGuardados()) {
                    repository.actualizarCache()
                }

                _estado.update {
                    it.copy(red = EstadoRed(cargando = false))
                }

            } catch (cancelacion: CancellationException) {
                throw cancelacion

            } catch (_: Exception) {
                _estado.update {
                    it.copy(
                        red = EstadoRed(
                            cargando = false,
                            error = "No se pudieron obtener los personajes"
                        )
                    )
                }
            }
        }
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
        actualizar()
    }

    fun actualizar() {

        if (cargaJob?.isActive == true) return

        _estado.update {
            it.copy(
                red = EstadoRed(cargando = true)
            )
        }

        cargaJob = viewModelScope.launch {

            try {
                repository.actualizarCache()

                _estado.update {
                    it.copy(
                        red = EstadoRed(cargando = false)
                    )
                }

            } catch (cancelacion: CancellationException) {
                throw cancelacion

            } catch (_: Exception) {
                _estado.update {
                    it.copy(
                        red = EstadoRed(
                            cargando = false,
                            error = "No se pudo actualizar la lista"
                        )
                    )
                }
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