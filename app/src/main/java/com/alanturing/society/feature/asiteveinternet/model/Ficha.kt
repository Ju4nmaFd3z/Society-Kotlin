package com.alanturing.society.feature.asiteveinternet.model

// De dónde sale un dato de la ficha (Origen del contrato). USUARIO se muestra como «Tú»
enum class Origen { GOOGLE, WEB, INSTAGRAM, IA, USUARIO }

// Los canales que admite el contrato
enum class TipoCanal { WEB, INSTAGRAM, TIKTOK, WHATSAPP, TELEFONO }

// Un color de la marca: siempre en #RRGGBB
data class ColorMarca(val hex: String)

// Una tipografía detectada: rol es TITULOS o TEXTO; coincidencia, de 0 a 1 (null si no se sabe)
data class Tipografia(
    val rol: String,
    val familia: String,
    val coincidencia: Double?
)

// Web, teléfono, Instagram... con su origen
data class Canal(
    val tipo: TipoCanal,
    val valor: String,
    val origen: Origen?
)

/**
 * La ficha del local tal como la usa S04. Junta lo que el análisis ha encontrado
 * y lo que el usuario ha cambiado. version se devuelve tal cual en cada cambio.
 */
data class Ficha(
    val nombre: String,
    val descripcionCorta: String?,
    val tonos: List<String>,
    val fraseEjemplo: String?,
    val colores: List<ColorMarca>,
    val tipografias: List<Tipografia>,
    val canales: List<Canal>,
    val origenPorCampo: Map<String, Origen>, // claves: nombre, descripcionCorta, tonos, fraseEjemplo, colores, tipografias
    val version: Int,
    val altaManual: Boolean // true si el local se dio de alta a mano: sin ficha de Google no hay valoración
)

// Valoración y reseñas de Google Maps, que se piden en vivo y no se guardan
data class ResumenGoogle(
    val valoracion: Double,
    val numResenas: Int
)
