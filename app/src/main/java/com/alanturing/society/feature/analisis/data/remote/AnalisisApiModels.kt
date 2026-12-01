package com.alanturing.society.feature.analisis.data.remote

import com.alanturing.society.feature.analisis.model.Analisis
import com.alanturing.society.feature.analisis.model.EstadoAnalisis
import com.alanturing.society.feature.analisis.model.EstadoPaso
import com.alanturing.society.feature.analisis.model.FuentePaso
import com.alanturing.society.feature.analisis.model.PasoAnalisis

// Respuesta de GET /analisis/{id} y de POST /analisis/{id}/cancelar (Analisis del contrato).
// Todo es nullable: si la API manda algo raro, toModel() lo descarta en vez de romper la app
data class AnalisisResponse(
    val id: String?,
    val estado: String?,
    val pasos: List<PasoAnalisisResponse>?,
    val tiempoRestanteSeg: Int?
)

// Un paso de la respuesta (PasoAnalisis del contrato)
data class PasoAnalisisResponse(
    val orden: Int?,
    val fuente: String?,
    val estado: String?,
    val detalle: String?
)

// Pasa la respuesta al modelo de la app. Devuelve null si falta el id o el estado no se conoce
fun AnalisisResponse.toModel(): Analisis? {
    val idAnalisis = id ?: return null
    val estadoAnalisis = EstadoAnalisis.entries.firstOrNull { it.name == estado } ?: return null
    return Analisis(
        id = idAnalisis,
        estado = estadoAnalisis,
        // Los pasos que no se entienden se saltan, y el resto se ordena por su número
        pasos = pasos.orEmpty().mapNotNull { it.toModel() }.sortedBy { it.orden },
        tiempoRestanteSeg = tiempoRestanteSeg
    )
}

private fun PasoAnalisisResponse.toModel(): PasoAnalisis? {
    val numero = orden ?: return null
    val fuentePaso = FuentePaso.entries.firstOrNull { it.name == fuente } ?: return null
    val estadoPaso = EstadoPaso.entries.firstOrNull { it.name == estado } ?: return null
    return PasoAnalisis(
        orden = numero,
        fuente = fuentePaso,
        estado = estadoPaso,
        detalle = detalle?.takeIf { it.isNotBlank() }
    )
}
