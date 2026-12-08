package com.alanturing.society.feature.crearcontenidograph.ui

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.alanturing.society.feature.acceso.data.repository.AuthRepository
import com.alanturing.society.feature.arranque.data.remote.RespuestaMio
import com.alanturing.society.feature.arranque.data.repository.RestauranteRepository
import com.alanturing.society.feature.asiteveinternet.data.remote.RespuestaFicha
import com.alanturing.society.feature.asiteveinternet.data.repository.FichaRepository
import com.alanturing.society.feature.crearcontenidograph.data.remote.RespuestaReferencias
import com.alanturing.society.feature.crearcontenidograph.data.remote.RespuestaSubida
import com.alanturing.society.feature.crearcontenidograph.data.repository.RecursoRepository
import com.alanturing.society.feature.crearcontenidograph.model.Borrador
import com.alanturing.society.feature.crearcontenidograph.model.Condiciones
import com.alanturing.society.feature.crearcontenidograph.model.Formato
import com.alanturing.society.feature.crearcontenidograph.model.TipoPieza
import com.alanturing.society.navigation.CrearContenidoGraph
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Lógica de 06 · Idea y 07 · Estética. Vive en la entrada de CrearContenidoGraph,
 * así que 06, 07 y 08 comparten el borrador, que se pierde al salir del grafo.
 */
@HiltViewModel
class CrearContenidoViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val recursoRepository: RecursoRepository,
    private val restauranteRepository: RestauranteRepository,
    private val fichaRepository: FichaRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    // campanaId solo se guarda: precargar la idea desde la campaña es de otra issue
    private val campanaId = savedStateHandle.toRoute<CrearContenidoGraph>().campanaId

    private val _estado = MutableStateFlow(CrearContenidoUiState(borrador = Borrador(campanaId = campanaId)))
    val estado: StateFlow<CrearContenidoUiState> = _estado.asStateFlow()

    // A dónde tiene que ir el grafo. null = quedarse
    private val _salida = MutableStateFlow<SalidaCrear?>(null)
    val salida: StateFlow<SalidaCrear?> = _salida.asStateFlow()

    // Los errores de S06 no salen hasta pulsar «Siguiente» la primera vez; desde ahí, con cada cambio
    private var intentadoIdea = false

    private var cargaEstetica: Job? = null

    fun elegirFormato(formato: Formato) = cambiarBorrador { it.copy(formato = formato) }
    fun cambiarIdea(texto: String) = cambiarBorrador { it.copy(idea = texto.take(IDEA_MAX)) }
    fun elegirTipo(tipo: TipoPieza) = cambiarBorrador { it.copy(tipo = tipo) }

    fun cambiarCondiciones(condiciones: Condiciones) = cambiarBorrador {
        it.copy(
            condiciones = Condiciones(
                precio = condiciones.precio.take(CONDICION_MAX),
                fechas = condiciones.fechas.take(CONDICION_MAX),
                limites = condiciones.limites.take(CONDICION_MAX)
            )
        )
    }

    private fun cambiarBorrador(cambio: (Borrador) -> Borrador) {
        _estado.update {
            val borrador = cambio(it.borrador)
            it.copy(borrador = borrador, erroresIdea = if (intentadoIdea) borrador.validarIdea() else ErroresIdea())
        }
    }

    fun siguienteDesdeIdea() {
        intentadoIdea = true
        val errores = _estado.value.borrador.validarIdea()
        _estado.update { it.copy(erroresIdea = errores) }
        if (!errores.vacios) return

        // Las condiciones solo viajan con OFERTA o EVENTO
        _estado.update {
            if (it.borrador.tipo?.pideCondiciones == true) it
            else it.copy(borrador = it.borrador.copy(condiciones = Condiciones()))
        }
        _salida.value = SalidaCrear.ESTETICA
    }

    // No repite la carga al volver desde 08 o al girar
    fun entrarEnEstetica() {
        if (_estado.value.estetica == PantallaEstetica.Cargando && cargaEstetica?.isActive != true) {
            cargarEstetica()
        }
    }

    // Catálogo y ficha a la vez; sin ficha, S07 sigue
    fun cargarEstetica() {
        _estado.update { it.copy(estetica = PantallaEstetica.Cargando, avisoEstetica = null, mensajeApi = null) }
        cargaEstetica = viewModelScope.launch {
            val referencias = async { recursoRepository.referencias() }
            val ficha = async { fichaDelLocal() }
            val respuestaReferencias = referencias.await()
            val respuestaFicha = ficha.await()

            if (respuestaReferencias == RespuestaReferencias.SesionCaducada || respuestaFicha == RespuestaFicha.SesionCaducada) {
                sesionCaducada()
                return@launch
            }
            val local = (respuestaFicha as? RespuestaFicha.Ok)?.ficha?.let { EsteticaLocal(it.colores, it.tonos) }
            val pantalla = when (respuestaReferencias) {
                is RespuestaReferencias.Ok -> PantallaEstetica.ConDatos(Catalogo(respuestaReferencias.referencias, local))
                else -> PantallaEstetica.Error
            }
            _estado.update { it.copy(estetica = pantalla) }
        }
    }

    // S07 no recibe el restauranteId: sale de /restaurantes/mio
    private suspend fun fichaDelLocal(): RespuestaFicha =
        when (val mio = restauranteRepository.miRestaurante()) {
            is RespuestaMio.Ok -> mio.miRestaurante.restauranteId
                ?.let { fichaRepository.obtenerFicha(it) }
                ?: RespuestaFicha.NoEncontrado
            RespuestaMio.SesionCaducada -> RespuestaFicha.SesionCaducada
            RespuestaMio.Error -> RespuestaFicha.Error
        }

    fun elegirReferencia(referenciaId: String) {
        if (_estado.value.estetica !is PantallaEstetica.ConDatos) return
        _estado.update {
            it.copy(borrador = it.borrador.copy(referenciaId = referenciaId), avisoEstetica = null, mensajeApi = null)
        }
    }

    fun subirReferencia(uri: Uri, mime: String?, tamano: Long?, titulo: String) {
        val catalogo = (_estado.value.estetica as? PantallaEstetica.ConDatos)?.catalogo ?: return

        val aviso = comprobarReferencia(mime, tamano)
        if (aviso != null || mime == null) {
            _estado.update { it.copy(avisoEstetica = aviso, mensajeApi = null) }
            return
        }
        _estado.update { it.copy(estetica = PantallaEstetica.Subiendo(catalogo), avisoEstetica = null, mensajeApi = null) }

        viewModelScope.launch {
            when (val respuesta = recursoRepository.subirReferencia(uri, mime, titulo)) {
                is RespuestaSubida.Ok -> {
                    // Se pinta la imagen del móvil: ya está aquí y la URL firmada caduca en 1 h
                    val subida = respuesta.referencia.copy(imagenUrl = uri.toString())
                    _estado.update {
                        it.copy(
                            borrador = it.borrador.copy(referenciaId = subida.id),
                            estetica = PantallaEstetica.ConDatos(catalogo.copy(referencias = listOf(subida) + catalogo.referencias))
                        )
                    }
                }
                is RespuestaSubida.Invalida -> _estado.update {
                    it.copy(estetica = PantallaEstetica.ConDatos(catalogo), avisoEstetica = AvisoEstetica.INVALIDA, mensajeApi = respuesta.mensaje)
                }
                RespuestaSubida.SesionCaducada -> sesionCaducada()
                RespuestaSubida.Error -> _estado.update {
                    it.copy(estetica = PantallaEstetica.ConDatos(catalogo), avisoEstetica = AvisoEstetica.SUBIDA)
                }
            }
        }
    }

    fun siguienteDesdeEstetica() {
        val actual = _estado.value
        if (actual.estetica !is PantallaEstetica.ConDatos) return
        if (actual.borrador.referenciaId == null) {
            _estado.update { it.copy(avisoEstetica = AvisoEstetica.SIN_REFERENCIA, mensajeApi = null) }
            return
        }
        _salida.value = SalidaCrear.FOTOS
    }

    // La sesión murió: se borra el token y se vuelve a S01A
    private suspend fun sesionCaducada() {
        authRepository.cerrarSesion()
        _salida.value = SalidaCrear.ACCESO
    }

    // Evita que se dispare la navegación una segunda vez
    fun navegacionHecha() {
        _salida.value = null
    }
}
