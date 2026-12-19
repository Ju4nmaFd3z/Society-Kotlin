package com.alanturing.society.feature.home.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alanturing.society.feature.acceso.data.repository.AuthRepository
import com.alanturing.society.feature.arranque.data.remote.RespuestaMio
import com.alanturing.society.feature.arranque.data.repository.RestauranteRepository
import com.alanturing.society.feature.favoritos.data.repository.FavoritoRepository
import com.alanturing.society.feature.home.data.remote.RespuestaOportunidades
import com.alanturing.society.feature.home.data.repository.HomeRepository
import com.alanturing.society.feature.home.model.PiezaReciente
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Lógica de S05 · Home. Solo lee: el local, su valoración de Google, las oportunidades,
 * las piezas recientes y los estilos. Sin local u oportunidades no hay Home; lo demás,
 * si falla, se queda vacío.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val restauranteRepository: RestauranteRepository,
    private val homeRepository: HomeRepository,
    private val authRepository: AuthRepository,
    private val favoritoRepository: FavoritoRepository
) : ViewModel() {

    private val _estado = MutableStateFlow<HomeUiState>(HomeUiState.Cargando)
    val estado: StateFlow<HomeUiState> = _estado.asStateFlow()

    // A dónde tiene que ir la pantalla. null = quedarse
    private val _salida = MutableStateFlow<SalidaHome?>(null)
    val salida: StateFlow<SalidaHome?> = _salida.asStateFlow()

    // Ids de las piezas favoritas. Va aparte de HomeUiState para que marcar una no rehaga toda la Home
    val favoritas: StateFlow<Set<String>> = favoritoRepository.favoritas
        .map { piezas -> piezas.map { it.id }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    init {
        cargar()
    }

    // HomeRoute no trae el id del local: primero /restaurantes/mio y después las cuatro llamadas a la vez
    fun cargar() {
        _estado.value = HomeUiState.Cargando
        viewModelScope.launch {
            val local = when (val respuesta = restauranteRepository.miRestaurante()) {
                is RespuestaMio.Ok -> respuesta.miRestaurante
                RespuestaMio.SesionCaducada -> {
                    sesionCaducada()
                    return@launch
                }
                RespuestaMio.Error -> {
                    _estado.value = HomeUiState.Error
                    return@launch
                }
            }
            val restauranteId = local.restauranteId
            if (restauranteId == null) {
                _estado.value = HomeUiState.Error
                return@launch
            }

            val resumen = async { homeRepository.resumenGoogle(restauranteId) }
            val oportunidades = async { homeRepository.oportunidades(restauranteId) }
            val piezasRecientes = async { homeRepository.piezasRecientes(restauranteId) }
            val estilos = async { homeRepository.estilos() }

            when (val respuesta = oportunidades.await()) {
                is RespuestaOportunidades.Ok -> _estado.value = HomeUiState.ConDatos(
                    nombreLocal = local.restauranteNombre,
                    resumen = resumen.await(),
                    oportunidades = respuesta.oportunidades,
                    piezasRecientes = piezasRecientes.await(),
                    estilos = estilos.await()
                )
                RespuestaOportunidades.SesionCaducada -> sesionCaducada()
                RespuestaOportunidades.Error -> _estado.value = HomeUiState.Error
            }
        }
    }

    // El corazón cambia cuando Room confirma la escritura, no al tocarlo
    fun alternarFavorita(pieza: PiezaReciente) {
        viewModelScope.launch {
            favoritoRepository.alternar(pieza, esFavorita = pieza.id in favoritas.value)
        }
    }

    // La sesión murió: se borra el token y se vuelve a S01A
    private suspend fun sesionCaducada() {
        authRepository.cerrarSesion()
        _salida.value = SalidaHome.ACCESO
    }

    // Evita que se dispare la navegación una segunda vez
    fun navegacionHecha() {
        _salida.value = null
    }
}
