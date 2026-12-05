package com.alanturing.society.feature.asiteveinternet.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.alanturing.society.feature.acceso.data.repository.AuthRepository
import com.alanturing.society.feature.asiteveinternet.data.remote.RespuestaFicha
import com.alanturing.society.feature.asiteveinternet.data.repository.FichaRepository
import com.alanturing.society.feature.asiteveinternet.model.Ficha
import com.alanturing.society.navigation.AsiTeVeInternetRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Lógica de S04 · Así te ve internet. Carga la ficha y la valoración de Google a la vez,
 * guarda lo que se cambia en el modal M04 y, con «Todo correcto, seguir», confirma la ficha
 * y termina el alta. Cada cambio manda la versión que tenía la pantalla: si otro cambio
 * llegó antes, la API responde 409 y la ficha se vuelve a cargar.
 */
@HiltViewModel
class AsiTeVeInternetViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val fichaRepository: FichaRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val ruta = savedStateHandle.toRoute<AsiTeVeInternetRoute>()
    private val restauranteId = ruta.restauranteId

    // true si se llega desde 13 · Perfil: al terminar se vuelve atrás en vez de ir a 05
    val modoEdicion = ruta.modoEdicion

    private val _estado = MutableStateFlow(AsiTeVeInternetUiState())
    val estado: StateFlow<AsiTeVeInternetUiState> = _estado.asStateFlow()

    // A dónde tiene que ir la pantalla. null = quedarse
    private val _salida = MutableStateFlow<SalidaFicha?>(null)
    val salida: StateFlow<SalidaFicha?> = _salida.asStateFlow()

    init {
        cargar()
    }

    // La ficha que se ve ahora, o null si todavía no ha cargado
    private fun fichaActual(): Ficha? =
        (_estado.value.pantalla as? PantallaFicha.ConDatos)?.ficha

    // Pide la ficha y la valoración a la vez: la valoración no hace esperar a la ficha
    fun cargar() {
        _estado.update { it.copy(pantalla = PantallaFicha.Cargando) }
        viewModelScope.launch {
            val ficha = async { fichaRepository.obtenerFicha(restauranteId) }
            val resumen = async { fichaRepository.resumenGoogle(restauranteId) }

            when (val respuesta = ficha.await()) {
                is RespuestaFicha.Ok -> _estado.update { it.copy(pantalla = PantallaFicha.ConDatos(respuesta.ficha)) }
                RespuestaFicha.NoEncontrado -> _estado.update { it.copy(pantalla = PantallaFicha.Error(noEncontrado = true)) }
                RespuestaFicha.SesionCaducada -> sesionCaducada()
                else -> _estado.update { it.copy(pantalla = PantallaFicha.Error(noEncontrado = false)) }
            }
            _estado.update { it.copy(resumen = resumen.await()) }
        }
    }

    // El lápiz de un bloque abre M04
    fun abrirEdicion(bloque: BloqueFicha) {
        _estado.update { it.copy(edicion = bloque, errorGuardar = null, mensajeApi = null, avisoConflicto = false) }
    }

    // «Cancelar» en M04, o tocar fuera del modal
    fun cerrarEdicion() {
        if (_estado.value.guardando) return
        _estado.update { it.copy(edicion = null) }
    }

    // «Guardar» en M04 de «Tu local». Los textos ya vienen validados por el modal
    fun guardarTuLocal(nombre: String, descripcion: String) {
        val ficha = fichaActual() ?: return
        val nombreNuevo = nombre.trim()
        val descripcionNueva = descripcion.trim()

        // Solo viaja lo que ha cambiado; una descripción vacía no se envía
        val cambiaNombre = nombreNuevo != ficha.nombre
        val cambiaDescripcion = descripcionNueva.isNotEmpty() && descripcionNueva != ficha.descripcionCorta
        if (!cambiaNombre && !cambiaDescripcion) {
            cerrarEdicion()
            return
        }
        guardar {
            fichaRepository.guardarCambios(
                restauranteId = restauranteId,
                version = ficha.version,
                nombre = if (cambiaNombre) nombreNuevo else null,
                descripcionCorta = if (cambiaDescripcion) descripcionNueva else null
            )
        }
    }

    // «Guardar» en M04 de «Cómo hablas»
    fun guardarComoHablas(tonos: List<String>, frase: String) {
        val ficha = fichaActual() ?: return
        val fraseNueva = frase.trim()

        val cambianTonos = tonos != ficha.tonos
        val cambiaFrase = fraseNueva.isNotEmpty() && fraseNueva != ficha.fraseEjemplo
        if (!cambianTonos && !cambiaFrase) {
            cerrarEdicion()
            return
        }
        guardar {
            fichaRepository.guardarCambios(
                restauranteId = restauranteId,
                version = ficha.version,
                tonos = if (cambianTonos) tonos else null,
                fraseEjemplo = if (cambiaFrase) fraseNueva else null
            )
        }
    }

    // Manda el cambio a la API y pinta la ficha como haya quedado
    private fun guardar(llamada: suspend () -> RespuestaFicha) {
        if (_estado.value.guardando) return
        _estado.update { it.copy(guardando = true, errorGuardar = null, mensajeApi = null) }

        viewModelScope.launch {
            when (val respuesta = llamada()) {
                is RespuestaFicha.Ok -> _estado.update {
                    it.copy(pantalla = PantallaFicha.ConDatos(respuesta.ficha), guardando = false, edicion = null)
                }
                RespuestaFicha.Conflicto -> {
                    // Otro cambio llegó antes: se cierra el modal y se trae la ficha nueva
                    _estado.update { it.copy(guardando = false, edicion = null) }
                    recargarTrasConflicto()
                }
                is RespuestaFicha.Invalida -> _estado.update {
                    it.copy(guardando = false, errorGuardar = ErrorGuardar.INVALIDO, mensajeApi = respuesta.mensaje)
                }
                RespuestaFicha.SesionCaducada -> sesionCaducada()
                else -> _estado.update { it.copy(guardando = false, errorGuardar = ErrorGuardar.CONEXION) }
            }
        }
    }

    // Vuelve a pedir la ficha sin quitarla de la pantalla y avisa de que ha cambiado
    private suspend fun recargarTrasConflicto() {
        val respuesta = fichaRepository.obtenerFicha(restauranteId)
        if (respuesta is RespuestaFicha.Ok) {
            _estado.update { it.copy(pantalla = PantallaFicha.ConDatos(respuesta.ficha), avisoConflicto = true) }
        } else if (respuesta == RespuestaFicha.SesionCaducada) {
            sesionCaducada()
        }
    }

    // «Todo correcto, seguir»: confirma la ficha y termina el alta (alta_estado = COMPLETADA)
    fun confirmar() {
        val ficha = fichaActual() ?: return
        if (_estado.value.confirmando) return

        // La API exige al menos un tono: se avisa sin llamarla
        if (ficha.tonos.isEmpty()) {
            _estado.update { it.copy(errorConfirmar = ErrorGuardar.SIN_TONOS) }
            return
        }
        _estado.update { it.copy(confirmando = true, errorConfirmar = null, mensajeApi = null, avisoConflicto = false) }

        viewModelScope.launch {
            when (val respuesta = fichaRepository.confirmar(restauranteId, ficha.version)) {
                is RespuestaFicha.Ok -> {
                    _estado.update { it.copy(confirmando = false) }
                    _salida.value = if (modoEdicion) SalidaFicha.VOLVER else SalidaFicha.HOME
                }
                RespuestaFicha.Conflicto -> {
                    _estado.update { it.copy(confirmando = false, errorConfirmar = ErrorGuardar.CONFLICTO) }
                    recargarTrasConflicto()
                }
                is RespuestaFicha.Invalida -> _estado.update {
                    it.copy(confirmando = false, errorConfirmar = ErrorGuardar.INVALIDO, mensajeApi = respuesta.mensaje)
                }
                RespuestaFicha.SesionCaducada -> sesionCaducada()
                else -> _estado.update { it.copy(confirmando = false, errorConfirmar = ErrorGuardar.CONEXION) }
            }
        }
    }

    // La sesión murió: se borra el token y se vuelve a S01A
    private suspend fun sesionCaducada() {
        authRepository.cerrarSesion()
        _salida.value = SalidaFicha.ACCESO
    }

    // Evita que se dispare la navegación una segunda vez
    fun navegacionHecha() {
        _salida.value = null
    }
}
