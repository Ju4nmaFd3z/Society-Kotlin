package com.alanturing.society.feature.analisis.model

// Estados del análisis (los valores los define la API)
enum class EstadoAnalisis { EN_COLA, EN_CURSO, COMPLETADO, PARCIAL, ERROR, CANCELADO }

// Las cinco fuentes que estudia el análisis, en el orden en que se muestran
enum class FuentePaso { GOOGLE_MAPS, WEB, INSTAGRAM, COLORES, FICHA_IA }

// Estado de cada paso
enum class EstadoPaso { PENDIENTE, EN_CURSO, HECHO, OMITIDO, ERROR }

// Un paso del análisis, por ejemplo «Google Maps · 312 reseñas en Google»
data class PasoAnalisis(
    val orden: Int,
    val fuente: FuentePaso,
    val estado: EstadoPaso,
    val detalle: String? // null si la API no manda detalle
) {
    // Un paso ha terminado si ya no está pendiente ni en curso: hecho, omitido o con error
    val terminado: Boolean
        get() = estado != EstadoPaso.PENDIENTE && estado != EstadoPaso.EN_CURSO
}

// Lo que la app necesita saber de GET /analisis/{id}
data class Analisis(
    val id: String,
    val estado: EstadoAnalisis,
    val pasos: List<PasoAnalisis>,
    val tiempoRestanteSeg: Int? // null si la API todavía no puede estimarlo
) {
    // El número de la barra «3 de 5». Lo calcula la app, no la API
    val pasosTerminados: Int
        get() = pasos.count { it.terminado }
}
