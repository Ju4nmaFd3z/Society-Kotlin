package com.alanturing.society.feature.contenidocreado.data.remote

import com.alanturing.society.feature.contenidocreado.model.Diapositiva
import com.alanturing.society.feature.contenidocreado.model.ErrorDiapositiva
import com.alanturing.society.feature.contenidocreado.model.EstadoDiapositiva
import com.alanturing.society.feature.contenidocreado.model.EstadoPieza
import com.alanturing.society.feature.contenidocreado.model.PiezaGenerada
import com.alanturing.society.feature.crearcontenidograph.model.Formato

// Respuesta de GET /piezas/{id} (Pieza del contrato). Solo lo que usa 09: Gson ignora el resto.
// Todo es nullable: si la API manda algo raro, toModel() lo descarta en vez de romper la app
data class PiezaResponse(
    val id: String?,
    val formato: String?,
    val estado: String?,
    val tiempoRestanteSeg: Int?,
    val diapositivas: List<DiapositivaResponse>?
)

// Diapositiva del contrato. También es la respuesta 202 de regenerar
data class DiapositivaResponse(
    val posicion: Int?,
    val estado: String?,
    val funcion: String?,
    val texto: String?,
    val imagenUrl: String?,
    val regeneracionesUsadas: Int?,
    val error: String?
)

// Cuerpo de regenerar (RegenerarPeticion). La API rechaza cualquier otro campo
data class RegenerarRequest(val comentario: String)

// Devuelve null si falta el id o el formato o el estado no se conocen
fun PiezaResponse.toModel(): PiezaGenerada? {
    val idPieza = id?.takeIf { it.isNotBlank() } ?: return null
    val formatoPieza = Formato.entries.firstOrNull { it.name == formato } ?: return null
    val estadoPieza = EstadoPieza.entries.firstOrNull { it.name == estado } ?: return null
    return PiezaGenerada(
        id = idPieza,
        formato = formatoPieza,
        estado = estadoPieza,
        tiempoRestanteSeg = tiempoRestanteSeg,
        // Las diapositivas que no se entienden se saltan, y el resto se ordena por su posición
        diapositivas = diapositivas.orEmpty().mapNotNull { it.toModel() }.sortedBy { it.posicion }
    )
}

fun DiapositivaResponse.toModel(): Diapositiva? {
    val numero = posicion ?: return null
    val estadoDiapositiva = EstadoDiapositiva.entries.firstOrNull { it.name == estado } ?: return null
    return Diapositiva(
        posicion = numero,
        estado = estadoDiapositiva,
        funcion = funcion?.takeIf { it.isNotBlank() },
        texto = texto?.takeIf { it.isNotBlank() },
        imagenUrl = imagenUrl?.takeIf { it.isNotBlank() },
        regeneracionesUsadas = regeneracionesUsadas ?: 0,
        // Un motivo que la app todavía no conoce se pinta como error interno
        error = if (estadoDiapositiva == EstadoDiapositiva.ERROR) {
            ErrorDiapositiva.entries.firstOrNull { it.name == error } ?: ErrorDiapositiva.INTERNO
        } else {
            null
        }
    )
}
