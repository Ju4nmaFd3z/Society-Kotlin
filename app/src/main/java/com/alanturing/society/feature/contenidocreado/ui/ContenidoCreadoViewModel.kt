package com.alanturing.society.feature.contenidocreado.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.alanturing.society.feature.acceso.data.repository.AuthRepository
import com.alanturing.society.feature.contenidocreado.data.remote.RespuestaCambio
import com.alanturing.society.feature.contenidocreado.data.remote.RespuestaContenido
import com.alanturing.society.feature.contenidocreado.data.repository.ContenidoRepository
import com.alanturing.society.feature.contenidocreado.model.COMENTARIO_MAX
import com.alanturing.society.feature.contenidocreado.model.EstadoPieza
import com.alanturing.society.feature.contenidocreado.model.PiezaGenerada
import com.alanturing.society.navigation.AccesoRoute
import com.alanturing.society.navigation.ContenidoCreadoRoute
import com.alanturing.society.navigation.PublicarContenidoRoute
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
 * Lógica de 09 · Contenido creado. Pregunta por la pieza mientras se genera (F1, sin WebSocket),
 * pide cambios en la diapositiva que se ve (F2, 3 como máximo, D-17) y lleva a 09P cuando
 * todas están generadas. La consulta vive en viewModelScope: sigue al girar la pantalla y se
 * para al salir de ella.
 */
@HiltViewModel
class ContenidoCreadoViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val contenidoRepository: ContenidoRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val piezaId: String = savedStateHandle.toRoute<ContenidoCreadoRoute>().piezaId

    private val _estado = MutableStateFlow(ContenidoCreadoUiState())
    val estado: StateFlow<ContenidoCreadoUiState> = _estado.asStateFlow()

    // A dónde tiene que ir la pantalla: PublicarContenidoRoute o AccesoRoute. null = quedarse
    private val _destino = MutableStateFlow<Any?>(null)
    val destino: StateFlow<Any?> = _destino.asStateFlow()

    // La consulta periódica. Se guarda para no tener dos a la vez al pedir un cambio
    private var consulta: Job? = null

    init {
        seguir()
    }

    // F1 · seguir(piezaId): pregunta por la pieza hasta que no se genera nada o pasan 5 minutos
    private fun seguir() {
        consulta?.cancel()
        consulta = viewModelScope.launch {
            val inicio = System.currentTimeMillis()
            var espera = ESPERA_INICIAL_MS
            var generadasAntes = -1

            while (System.currentTimeMillis() - inicio < LIMITE_MS) {
                when (val respuesta = contenidoRepository.obtenerPieza(piezaId)) {
                    is RespuestaContenido.Ok -> {
                        val pieza = respuesta.pieza
                        if (mostrar(pieza)) return@launch // no queda nada generándose

                        // Si ha salido alguna diapositiva, se vuelve a 3 s; si no hay novedades, la espera crece
                        val generadas = pieza.generadas()
                        espera = if (generadas != generadasAntes) ESPERA_INICIAL_MS else alargar(espera)
                        generadasAntes = generadas
                    }
                    RespuestaContenido.NoEncontrado -> {
                        mostrarError(MotivoError.NO_ENCONTRADO)
                        return@launch
                    }
                    RespuestaContenido.SesionCaducada -> {
                        sesionCaducada()
                        return@launch
                    }
                    // Un fallo de red suelto no para la consulta: se espera un poco más y se repite
                    RespuestaContenido.Error -> espera = alargar(espera)
                }
                delay(espera)
            }
            mostrarError(MotivoError.TIEMPO_AGOTADO)
        }
    }

    // Pinta la pieza. Devuelve true si ya no hay que seguir preguntando
    private fun mostrar(pieza: PiezaGenerada): Boolean {
        when (pieza.estado) {
            EstadoPieza.ERROR -> mostrarError(MotivoError.GENERACION_FALLIDA)
            EstadoPieza.BORRADOR -> mostrarError(MotivoError.SIN_GENERAR)
            else -> {
                _estado.update {
                    it.copy(
                        pantalla = PantallaContenido.ConPieza(pieza),
                        // Si la diapositiva elegida no existe (aún no hay plan), se vuelve a la primera
                        actual = if (pieza.diapositivas.any { d -> d.posicion == it.actual }) it.actual else 1
                    )
                }
                return !pieza.enMarcha()
            }
        }
        return true
    }

    private fun mostrarError(motivo: MotivoError) {
        _estado.update { it.copy(pantalla = PantallaContenido.Error(motivo), enviandoCambio = false) }
    }

    // La sesión murió: se borra el token y se vuelve a S01A
    private suspend fun sesionCaducada() {
        authRepository.cerrarSesion()
        _destino.value = AccesoRoute
    }

    fun elegir(posicion: Int) {
        _estado.update { it.copy(actual = posicion, avisoCambio = null, mensajeCambio = null) }
    }

    fun cambiarComentario(texto: String) {
        _estado.update { it.copy(comentario = texto.take(COMENTARIO_MAX), avisoCambio = null, mensajeCambio = null) }
    }

    // F2 · regenerar(posicion, comentario): «Regenerar esta diapositiva»
    fun regenerar() {
        val actual = _estado.value
        if (actual.enviandoCambio) return
        val pieza = actual.pieza ?: return
        val diapositiva = actual.diapositivaActual ?: return
        if (!pieza.puedeCambiar(diapositiva)) return
        if (!comentarioValido(actual.comentario)) {
            _estado.update { it.copy(avisoCambio = AvisoCambio.COMENTARIO, mensajeCambio = null) }
            return
        }
        _estado.update { it.copy(enviandoCambio = true, avisoCambio = null, mensajeCambio = null) }

        viewModelScope.launch {
            when (val respuesta = contenidoRepository.regenerar(piezaId, diapositiva.posicion, actual.comentario.trim())) {
                is RespuestaCambio.Ok -> {
                    _estado.update { previo ->
                        val conCambio = respuesta.diapositiva?.let { previo.pieza?.con(it) }
                        previo.copy(
                            pantalla = conCambio?.let { PantallaContenido.ConPieza(it) } ?: previo.pantalla,
                            comentario = "",
                            enviandoCambio = false
                        )
                    }
                    seguir() // la diapositiva vuelve a GENERANDO: se sigue hasta que termine
                }
                is RespuestaCambio.Invalido -> falloCambio(AvisoCambio.INVALIDO, respuesta.mensaje)
                is RespuestaCambio.Limite -> falloCambio(AvisoCambio.LIMITE, respuesta.mensaje)
                RespuestaCambio.Conflicto -> {
                    falloCambio(AvisoCambio.CONFLICTO)
                    seguir() // algo ha cambiado en la pieza: se vuelve a mirar
                }
                RespuestaCambio.NoEncontrado -> mostrarError(MotivoError.NO_ENCONTRADO)
                RespuestaCambio.SesionCaducada -> sesionCaducada()
                RespuestaCambio.Error -> falloCambio(AvisoCambio.CONEXION)
            }
        }
    }

    private fun falloCambio(aviso: AvisoCambio, mensaje: String? = null) {
        _estado.update { it.copy(enviandoCambio = false, avisoCambio = aviso, mensajeCambio = mensaje) }
    }

    // «Descripción y hashtags»: a 09P con la misma pieza
    fun publicar() {
        if (_estado.value.pieza?.todasGeneradas() == true) _destino.value = PublicarContenidoRoute(piezaId)
    }

    // «Volver a mirar» tras 5 minutos sin terminar: la pieza puede seguir generándose en el servidor
    fun reintentar() {
        _estado.update { it.copy(pantalla = PantallaContenido.Cargando) }
        seguir()
    }

    // Evita que se dispare la navegación una segunda vez
    fun navegacionHecha() {
        _destino.value = null
    }

    private fun alargar(espera: Long): Long = minOf(espera + AUMENTO_MS, ESPERA_MAXIMA_MS)

    private companion object {
        const val ESPERA_INICIAL_MS = 3_000L   // cada 3 s, como pide el contrato
        const val AUMENTO_MS = 2_000L          // 3 → 5 → 7 → 9 → 10 s si no hay novedades
        const val ESPERA_MAXIMA_MS = 10_000L
        const val LIMITE_MS = 5 * 60_000L      // a los 5 minutos se deja de preguntar
    }
}
