package com.alanturing.society.feature.home.model

import java.time.LocalDate

// Los tipos de oportunidad que detecta el análisis (tabla oportunidad, SOCIETY-69)
enum class Categoria { PRODUCTO, EXPERIENCIA, NOVEDAD, PARTICIPACION, EVENTO, FIDELIZACION }

// Cuánto se fía Society de una oportunidad: siempre se enseña junto a ella (D-11)
enum class Confianza { OBSERVADO, ESTIMADO, HIPOTESIS }

// Una oportunidad tal como la enseña la Home. El detalle y sus señales se ven en 11
data class Oportunidad(
    val id: String,
    val titulo: String,
    val categoria: Categoria,
    val motivo: String,
    val confianza: Confianza,
    val piezasSugeridas: Int
)

// Formatos de las piezas sugeridas por el análisis (SOCIETY-69)
enum class FormatoPieza { CARRUSEL, HISTORIA }

enum class EstadoPieza { BORRADOR, PUBLICADA }

// Una pieza ya creada. miniaturaUrl es null mientras no tenga imagen
data class PiezaReciente(
    val id: String,
    val formato: FormatoPieza,
    val estado: EstadoPieza,
    val miniaturaUrl: String?,
    val fecha: LocalDate
)

// Una referencia del catálogo «Estilos que funcionan»
data class Estilo(
    val id: String,
    val titulo: String,
    val imagenUrl: String
)
