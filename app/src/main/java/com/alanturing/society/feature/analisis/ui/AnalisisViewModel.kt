package com.alanturing.society.feature.analisis.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.alanturing.society.feature.acceso.data.repository.AuthRepository
import com.alanturing.society.feature.analisis.data.remote.RespuestaAnalisis
import com.alanturing.society.feature.analisis.data.repository.AnalisisRepository
import com.alanturing.society.feature.analisis.model.Analisis
import com.alanturing.society.feature.analisis.model.EstadoAnalisis
import com.alanturing.society.feature.arranque.data.remote.RespuestaMio
import com.alanturing.society.feature.arranque.data.repository.RestauranteRepository
import com.alanturing.society.navigation.AccesoRoute
import com.alanturing.society.navigation.AnalisisRoute
import com.alanturing.society.navigation.AsiTeVeInternetRoute
import com.alanturing.society.navigation.EmpezamosRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Lógica de S03 · Estudiando tu local. Pregunta a la API cómo va el análisis hasta que
 * termina (F1), lo cancela desde el modal M03 (F2) y, si falla, lo vuelve a lanzar (F3).
 * La consulta vive en viewModelScope: sigue al girar la pantalla y se para al salir de ella.
 */
@HiltViewModel
class AnalisisViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val analisisRepository: AnalisisRepository,
    private val restauranteRepository: RestauranteRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    // El análisis que se sigue: llega en la ruta y cambia al pulsar «Reintentar»
    private var analisisId: String = savedStateHandle.toRoute<AnalisisRoute>().analisisId

    // El local del análisis. Hace falta para reintentar y para ir a S04
    private var restauranteId: String? = null

    private val _estado = MutableStateFlow(AnalisisUiState())
    val estado: StateFlow<AnalisisUiState> = _estado.asStateFlow()

    // A dónde tiene que ir la pantalla: AsiTeVeInternetRoute, EmpezamosRoute o AccesoRoute. null = quedarse
    private val _destino = MutableStateFlow<Any?>(null)
    val destino: StateFlow<Any?> = _destino.asStateFlow()

    // La consulta periódica. Se guarda para poder pararla al cancelar o reintentar
    private var consulta: Job? = null

    init {
        viewModelScope.launch { cargarLocal() } // el nombre del local, para el texto de arriba
        seguir()
    }

    // F1 · seguir(analisisId): pregunta por el análisis hasta que termina o pasan 5 minutos
    private fun seguir() {
        consulta?.cancel()
        consulta = viewModelScope.launch {
            val inicio = System.currentTimeMillis()
            var espera = ESPERA_INICIAL_MS
            var terminadosAntes = -1

            while (System.currentTimeMillis() - inicio < LIMITE_MS) {
                when (val respuesta = analisisRepository.obtenerAnalisis(analisisId)) {
                    is RespuestaAnalisis.Ok -> {
                        val analisis = respuesta.analisis
                        if (mostrar(analisis)) return@launch // ha terminado: se deja de preguntar

                        // Si ha avanzado algún paso, se vuelve a 3 s; si no hay novedades, la espera crece
                        espera = if (analisis.pasosTerminados != terminadosAntes) ESPERA_INICIAL_MS else alargar(espera)
                        terminadosAntes = analisis.pasosTerminados
                    }
                    RespuestaAnalisis.NoEncontrado -> {
                        mostrarError(MotivoError.NO_ENCONTRADO)
                        return@launch
                    }
                    RespuestaAnalisis.SesionCaducada -> {
                        sesionCaducada()
                        return@launch
                    }
                    // Un fallo de red suelto no para la consulta: se espera un poco más y se repite
                    RespuestaAnalisis.Error -> espera = alargar(espera)
                }
                delay(espera)
            }
            mostrarError(MotivoError.TIEMPO_AGOTADO)
        }
    }

    // Pinta el análisis o decide a dónde ir. Devuelve true si ya no hay que seguir preguntando
    private suspend fun mostrar(analisis: Analisis): Boolean {
        when (analisis.estado) {
            EstadoAnalisis.EN_COLA, EstadoAnalisis.EN_CURSO -> {
                _estado.update {
                    it.copy(
                        pantalla = PantallaAnalisis.EnCurso(
                            pasos = analisis.pasos,
                            terminados = analisis.pasosTerminados,
                            minutosRestantes = minutosRestantes(analisis.tiempoRestanteSeg)
                        )
                    )
                }
                return false
            }
            EstadoAnalisis.COMPLETADO, EstadoAnalisis.PARCIAL -> {
                // Sin el id del local no se puede ir a S04: se prueba otra vez en la siguiente consulta
                val id = cargarLocal() ?: return false
                _destino.value = AsiTeVeInternetRoute(id)
            }
            EstadoAnalisis.ERROR -> mostrarError(MotivoError.ANALISIS_FALLIDO)
            EstadoAnalisis.CANCELADO -> _destino.value = EmpezamosRoute
        }
        return true
    }

    // Pide GET /restaurantes/mio una sola vez: de ahí salen el id y el nombre del local
    private suspend fun cargarLocal(): String? {
        restauranteId?.let { return it }

        val respuesta = restauranteRepository.miRestaurante()
        if (respuesta is RespuestaMio.Ok) {
            restauranteId = respuesta.miRestaurante.restauranteId
            _estado.update { it.copy(nombreLocal = respuesta.miRestaurante.restauranteNombre) }
        }
        return restauranteId
    }

    private fun mostrarError(motivo: MotivoError) {
        _estado.update { it.copy(pantalla = PantallaAnalisis.Error(motivo), ocupado = false) }
    }

    // La sesión murió: se borra el token y se vuelve a S01A
    private suspend fun sesionCaducada() {
        authRepository.cerrarSesion()
        _destino.value = AccesoRoute
    }

    // «Atrás», el de la pantalla o el del sistema, abre M03. En la pantalla de error no:
    // ahí se elige entre «Reintentar» y «Seguir a mano»
    fun pulsarAtras() {
        if (_estado.value.pantalla is PantallaAnalisis.Error) return
        _estado.update { it.copy(mostrarCancelar = true, errorCancelar = false) }
    }

    // «Seguir analizando» en M03, o tocar fuera del modal
    fun cerrarCancelar() {
        if (_estado.value.cancelando) return
        _estado.update { it.copy(mostrarCancelar = false) }
    }

    // F2 · cancelar(): «Sí, cancelar» en M03
    fun confirmarCancelar() {
        if (_estado.value.cancelando) return
        _estado.update { it.copy(cancelando = true, errorCancelar = false) }
        consulta?.cancel() // mientras se cancela, no se pregunta por el estado

        viewModelScope.launch {
            when (val respuesta = analisisRepository.cancelarAnalisis(analisisId)) {
                is RespuestaAnalisis.Ok -> {
                    _estado.update { it.copy(mostrarCancelar = false, cancelando = false) }
                    // Lo normal es que vuelva CANCELADO (→ S02). Si ya había terminado, se va a donde toque
                    if (!mostrar(respuesta.analisis)) seguir()
                }
                RespuestaAnalisis.NoEncontrado -> _destino.value = EmpezamosRoute // no hay nada que cancelar
                RespuestaAnalisis.SesionCaducada -> sesionCaducada()
                RespuestaAnalisis.Error -> {
                    _estado.update { it.copy(cancelando = false, errorCancelar = true) }
                    seguir() // no se ha cancelado: el análisis sigue y la pantalla también
                }
            }
        }
    }

    // F3 · reintentar(): lanza un análisis nuevo del mismo local y lo sigue desde cero
    fun reintentar() {
        if (_estado.value.ocupado) return
        _estado.update { it.copy(ocupado = true, errorConexion = false) }

        viewModelScope.launch {
            val nuevoId = cargarLocal()?.let { restauranteRepository.launchAnalysis(it) }
            if (nuevoId == null) {
                _estado.update { it.copy(ocupado = false, errorConexion = true) }
                return@launch
            }
            analisisId = nuevoId
            _estado.update { it.copy(pantalla = PantallaAnalisis.Cargando, ocupado = false) }
            seguir()
        }
    }

    // «Seguir a mano»: S04 con la ficha vacía para rellenarla
    fun seguirAMano() {
        if (_estado.value.ocupado) return
        _estado.update { it.copy(ocupado = true, errorConexion = false) }

        viewModelScope.launch {
            val id = cargarLocal()
            if (id == null) {
                _estado.update { it.copy(ocupado = false, errorConexion = true) }
            } else {
                _destino.value = AsiTeVeInternetRoute(id)
            }
        }
    }

    // Evita que se dispare la navegación una segunda vez
    fun navegacionHecha() {
        _destino.value = null
    }

    private fun alargar(espera: Long): Long = minOf(espera + AUMENTO_MS, ESPERA_MAXIMA_MS)

    private companion object {
        const val ESPERA_INICIAL_MS = 3_000L   // cada 3 s mientras haya novedades
        const val AUMENTO_MS = 2_000L          // 3 → 5 → 7 → 9 → 10 s si no las hay
        const val ESPERA_MAXIMA_MS = 10_000L
        const val LIMITE_MS = 5 * 60_000L      // a los 5 minutos se deja de preguntar
    }
}
