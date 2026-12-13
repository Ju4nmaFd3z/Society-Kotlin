package com.alanturing.society.feature.crearcontenidograph.ui

import com.alanturing.society.feature.asiteveinternet.model.ColorMarca
import com.alanturing.society.feature.crearcontenidograph.model.Borrador
import com.alanturing.society.feature.crearcontenidograph.model.FotoSubida
import com.alanturing.society.feature.crearcontenidograph.model.Procedencia
import com.alanturing.society.feature.crearcontenidograph.model.Referencia
import com.alanturing.society.feature.crearcontenidograph.model.maxFotos
import com.alanturing.society.feature.crearcontenidograph.model.minFotos

// Estado compartido por 06, 07 y 08
data class CrearContenidoUiState(
    val borrador: Borrador = Borrador(),
    val erroresIdea: ErroresIdea = ErroresIdea(),
    val estetica: PantallaEstetica = PantallaEstetica.Cargando,
    val avisoEstetica: AvisoEstetica? = null,
    val mensajeApi: String? = null, // el de la API cuando no acepta la imagen
    val fotos: List<FotoElegida> = emptyList(),
    val derechos: Boolean = false,
    val subidas: PantallaSubidas = PantallaSubidas.Cerrada,
    val creandoPieza: Boolean = false,
    val avisoFotos: AvisoFotos? = null,
    val mensajeFotos: String? = null, // el de la API en un 400 o un 429 de la pieza
    val piezaId: String? = null       // la pieza creada y aún no generada, o la que va a S09
)

data class EsteticaLocal(
    val colores: List<ColorMarca>,
    val tonos: List<String>
)

// local es null si la ficha no ha cargado: S07 sigue sin esa tarjeta
data class Catalogo(
    val referencias: List<Referencia>,
    val local: EsteticaLocal?
)

// Lo que se ve en S07
sealed interface PantallaEstetica {
    data object Cargando : PantallaEstetica
    data object Error : PantallaEstetica
    data class ConDatos(val catalogo: Catalogo) : PantallaEstetica
    data class Subiendo(val catalogo: Catalogo) : PantallaEstetica
}

enum class AvisoEstetica {
    SIN_REFERENCIA,
    FORMATO, // no es JPEG ni PNG
    TAMANO,  // más de 10 MB
    SUBIDA,
    INVALIDA
}

// Una miniatura de S08. imagen es la Uri del móvil o, si ya estaba subida, su URL firmada
data class FotoElegida(
    val clave: String,
    val imagen: String,
    val procedencia: Procedencia?, // null si viene de «Ya subidas»
    val estado: EstadoFoto
)

sealed interface EstadoFoto {
    data object Preparando : EstadoFoto
    data object Subiendo : EstadoFoto
    data class Lista(val recursoId: String, val pixelada: Boolean) : EstadoFoto
    data class Fallida(val motivo: MotivoFallo, val mensaje: String? = null) : EstadoFoto
}

enum class MotivoFallo {
    ILEGIBLE,
    PESADA,   // más de 10 MB incluso comprimida
    SUBIDA,
    INVALIDA  // 400, con el mensaje de la API
}

// Hoja «Ya subidas» de S08
sealed interface PantallaSubidas {
    data object Cerrada : PantallaSubidas
    data object Cargando : PantallaSubidas
    data object Error : PantallaSubidas
    data class ConFotos(val fotos: List<FotoSubida>, val pagina: Int, val hayMas: Boolean) : PantallaSubidas
}

enum class AvisoFotos {
    FALTAN,     // menos fotos de las que pide el formato
    PENDIENTES, // alguna se está subiendo o ha fallado
    REPETIDA,   // la API devolvió una foto que ya estaba elegida
    DERECHOS,
    INVALIDA,
    LIMITE,     // 429 (D-32)
    CREAR       // sin conexión o error de la API
}

enum class SalidaCrear {
    ESTETICA,  // S06 lista → S07
    FOTOS,     // S07 lista → S08
    CONTENIDO, // pieza en GENERANDO → S09 con piezaId
    ACCESO     // la sesión ha caducado → 01A
}

// Fotos que caben todavía según el formato de S06
val CrearContenidoUiState.huecos: Int
    get() = (borrador.formato?.maxFotos ?: 0) - fotos.size

// Ids de las fotos ya registradas, en el orden de las miniaturas
val CrearContenidoUiState.recursoIds: List<String>
    get() = fotos.mapNotNull { (it.estado as? EstadoFoto.Lista)?.recursoId }

// null si se puede crear la pieza. La API vuelve a comprobar el número de fotos (D-16)
fun CrearContenidoUiState.comprobarFotos(): AvisoFotos? {
    val formato = borrador.formato ?: return AvisoFotos.FALTAN
    return when {
        fotos.any { it.estado !is EstadoFoto.Lista } -> AvisoFotos.PENDIENTES
        fotos.size < formato.minFotos -> AvisoFotos.FALTAN
        !derechos -> AvisoFotos.DERECHOS
        else -> null
    }
}
