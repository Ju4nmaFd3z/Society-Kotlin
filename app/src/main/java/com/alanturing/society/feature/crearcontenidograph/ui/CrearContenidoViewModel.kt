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
import com.alanturing.society.feature.crearcontenidograph.data.remote.RespuestaFoto
import com.alanturing.society.feature.crearcontenidograph.data.remote.RespuestaFotos
import com.alanturing.society.feature.crearcontenidograph.data.remote.RespuestaPieza
import com.alanturing.society.feature.crearcontenidograph.data.remote.RespuestaReferencias
import com.alanturing.society.feature.crearcontenidograph.data.remote.RespuestaSubida
import com.alanturing.society.feature.crearcontenidograph.data.repository.PiezaRepository
import com.alanturing.society.feature.crearcontenidograph.data.repository.Preparacion
import com.alanturing.society.feature.crearcontenidograph.data.repository.RecursoRepository
import com.alanturing.society.feature.crearcontenidograph.model.Borrador
import com.alanturing.society.feature.crearcontenidograph.model.Condiciones
import com.alanturing.society.feature.crearcontenidograph.model.Formato
import com.alanturing.society.feature.crearcontenidograph.model.FotoSubida
import com.alanturing.society.feature.crearcontenidograph.model.Procedencia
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
import java.util.UUID
import javax.inject.Inject

/**
 * Lógica de 06 · Idea, 07 · Estética y 08 · Fotos. Vive en la entrada de CrearContenidoGraph,
 * así que los tres pasos comparten el borrador, que se pierde al salir del grafo.
 */
@HiltViewModel
class CrearContenidoViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val recursoRepository: RecursoRepository,
    private val piezaRepository: PiezaRepository,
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
    private var cargaSubidas: Job? = null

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

    // S08. El selector ya limita cuántas se eligen, pero se corta igual por si no lo respeta
    fun anadirFotos(uris: List<Uri>, procedencia: Procedencia) {
        uris.take(_estado.value.huecos.coerceAtLeast(0)).forEach { uri ->
            val foto = FotoElegida(UUID.randomUUID().toString(), uri.toString(), procedencia, EstadoFoto.Preparando)
            cambiarFotos { it + foto }
            subirFoto(foto)
        }
    }

    fun reintentarFoto(clave: String) {
        val foto = _estado.value.fotos.find { it.clave == clave } ?: return
        if (foto.estado is EstadoFoto.Fallida && foto.procedencia != null) subirFoto(foto)
    }

    fun quitarFoto(clave: String) = cambiarFotos { fotos -> fotos.filterNot { it.clave == clave } }

    // F2 y F3 del drawio: preparar en el móvil y subir. Cada foto va por su cuenta
    private fun subirFoto(foto: FotoElegida) {
        val procedencia = foto.procedencia ?: return
        viewModelScope.launch {
            cambiarEstadoFoto(foto.clave, EstadoFoto.Preparando)
            val preparada = when (val preparacion = recursoRepository.prepararFoto(Uri.parse(foto.imagen))) {
                is Preparacion.Lista -> preparacion.foto
                Preparacion.Ilegible -> return@launch cambiarEstadoFoto(foto.clave, EstadoFoto.Fallida(MotivoFallo.ILEGIBLE))
                Preparacion.Pesada -> return@launch cambiarEstadoFoto(foto.clave, EstadoFoto.Fallida(MotivoFallo.PESADA))
            }
            cambiarEstadoFoto(foto.clave, EstadoFoto.Subiendo)
            when (val respuesta = recursoRepository.subirFoto(preparada, procedencia)) {
                is RespuestaFoto.Ok -> fotoLista(foto.clave, respuesta.foto)
                is RespuestaFoto.Invalida -> cambiarEstadoFoto(foto.clave, EstadoFoto.Fallida(MotivoFallo.INVALIDA, respuesta.mensaje))
                RespuestaFoto.SesionCaducada -> sesionCaducada()
                RespuestaFoto.Error -> cambiarEstadoFoto(foto.clave, EstadoFoto.Fallida(MotivoFallo.SUBIDA))
            }
        }
    }

    // La API devuelve la foto que ya tenía si el sha256 coincide: repetida en la pieza daría 400
    private fun fotoLista(clave: String, subida: FotoSubida) {
        if (subida.recursoId in _estado.value.recursoIds) {
            quitarFoto(clave)
            _estado.update { it.copy(avisoFotos = AvisoFotos.REPETIDA, mensajeFotos = null) }
        } else {
            cambiarEstadoFoto(clave, EstadoFoto.Lista(subida.recursoId, subida.pixelada))
        }
    }

    // Si el usuario la ha quitado mientras se subía, no vuelve a aparecer
    private fun cambiarEstadoFoto(clave: String, estadoFoto: EstadoFoto) {
        _estado.update { actual ->
            actual.copy(fotos = actual.fotos.map { if (it.clave == clave) it.copy(estado = estadoFoto) else it })
        }
    }

    // Con otras fotos ya no vale la pieza creada antes: se creará otra al generar
    private fun cambiarFotos(cambio: (List<FotoElegida>) -> List<FotoElegida>) {
        _estado.update { it.copy(fotos = cambio(it.fotos), piezaId = null, avisoFotos = null, mensajeFotos = null) }
    }

    fun abrirSubidas() {
        _estado.update { it.copy(subidas = PantallaSubidas.Cargando) }
        cargarSubidas(pagina = 1)
    }

    fun verMasSubidas() {
        val actual = _estado.value.subidas as? PantallaSubidas.ConFotos ?: return
        if (actual.hayMas) cargarSubidas(actual.pagina + 1)
    }

    fun cerrarSubidas() {
        cargaSubidas?.cancel()
        _estado.update { it.copy(subidas = PantallaSubidas.Cerrada) }
    }

    private fun cargarSubidas(pagina: Int) {
        if (cargaSubidas?.isActive == true) return
        cargaSubidas = viewModelScope.launch {
            when (val respuesta = recursoRepository.fotosSubidas(pagina)) {
                is RespuestaFotos.Ok -> _estado.update {
                    val previas = (it.subidas as? PantallaSubidas.ConFotos)?.fotos.orEmpty()
                    val fotos = if (pagina == 1) respuesta.pagina.fotos else previas + respuesta.pagina.fotos
                    it.copy(subidas = PantallaSubidas.ConFotos(fotos, pagina, respuesta.pagina.hayMas))
                }
                RespuestaFotos.SesionCaducada -> sesionCaducada()
                // Si falla «Ver más», se quedan las que ya se ven
                RespuestaFotos.Error -> if (pagina == 1) _estado.update { it.copy(subidas = PantallaSubidas.Error) }
            }
        }
    }

    // Tocar una ya elegida la quita; si no, entra sin subir nada porque ya está en la API
    fun elegirSubida(subida: FotoSubida) {
        val actual = _estado.value
        val elegida = actual.fotos.find { (it.estado as? EstadoFoto.Lista)?.recursoId == subida.recursoId }
        when {
            elegida != null -> quitarFoto(elegida.clave)
            actual.huecos > 0 -> cambiarFotos {
                it + FotoElegida(subida.recursoId, subida.url, procedencia = null, EstadoFoto.Lista(subida.recursoId, subida.pixelada))
            }
        }
    }

    fun marcarDerechos(marcada: Boolean) {
        _estado.update { it.copy(derechos = marcada, avisoFotos = null, mensajeFotos = null) }
    }

    // F4 y F5 del drawio: POST /piezas y POST /piezas/{id}/generar
    fun generar() {
        val actual = _estado.value
        if (actual.creandoPieza) return
        val aviso = actual.comprobarFotos()
        if (aviso != null) {
            _estado.update { it.copy(avisoFotos = aviso, mensajeFotos = null) }
            return
        }
        _estado.update { it.copy(creandoPieza = true, avisoFotos = null, mensajeFotos = null) }

        viewModelScope.launch {
            // Si la pieza ya se creó y falló generar, solo se repite generar: si no, quedarían borradores sueltos
            val piezaId = actual.piezaId ?: when (val creada = piezaRepository.crear(actual.borrador, actual.recursoIds)) {
                is RespuestaPieza.Ok -> creada.piezaId.also { id -> _estado.update { it.copy(piezaId = id) } }
                else -> return@launch falloPieza(creada)
            }
            when (val generada = piezaRepository.generar(piezaId)) {
                is RespuestaPieza.Ok -> {
                    _estado.update { it.copy(creandoPieza = false) }
                    _salida.value = SalidaCrear.CONTENIDO
                }
                else -> falloPieza(generada)
            }
        }
    }

    private suspend fun falloPieza(respuesta: RespuestaPieza) {
        val aviso = when (respuesta) {
            is RespuestaPieza.Invalida -> AvisoFotos.INVALIDA
            is RespuestaPieza.Limite -> AvisoFotos.LIMITE
            RespuestaPieza.SesionCaducada -> return sesionCaducada()
            else -> AvisoFotos.CREAR
        }
        val mensaje = (respuesta as? RespuestaPieza.Invalida)?.mensaje ?: (respuesta as? RespuestaPieza.Limite)?.mensaje
        _estado.update { it.copy(creandoPieza = false, avisoFotos = aviso, mensajeFotos = mensaje) }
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
