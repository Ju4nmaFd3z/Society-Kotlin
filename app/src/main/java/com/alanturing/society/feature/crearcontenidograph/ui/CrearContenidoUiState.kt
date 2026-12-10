package com.alanturing.society.feature.crearcontenidograph.ui

import com.alanturing.society.feature.asiteveinternet.model.ColorMarca
import com.alanturing.society.feature.crearcontenidograph.model.Borrador
import com.alanturing.society.feature.crearcontenidograph.model.Referencia

// Estado compartido por 06, 07 y 08
data class CrearContenidoUiState(
    val borrador: Borrador = Borrador(),
    val erroresIdea: ErroresIdea = ErroresIdea(),
    val estetica: PantallaEstetica = PantallaEstetica.Cargando,
    val avisoEstetica: AvisoEstetica? = null,
    val mensajeApi: String? = null // el de la API cuando no acepta la imagen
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

enum class SalidaCrear {
    ESTETICA, // S06 lista → S07
    FOTOS,    // S07 lista → S08
    ACCESO    // la sesión ha caducado → 01A
}
