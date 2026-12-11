package com.alanturing.society.feature.crearcontenidograph.data.remote

import com.alanturing.society.feature.crearcontenidograph.model.Borrador

// PiezaNuevaPeticion del contrato. Sin campanaId: la API rechaza los campos que no conoce
data class PiezaRequest(
    val formato: String,
    val idea: String,
    val tipo: String,
    val condiciones: CondicionesRequest?,
    val referenciaId: String,
    val recursoIds: List<String>,
    val derechosAceptados: Boolean = true // la casilla de S08; la API solo acepta true
)

data class CondicionesRequest(
    val precio: String?,
    val fechas: String?,
    val limites: String?
)

// Respuesta de POST /piezas y de POST /piezas/{id}/generar
data class PiezaCreadaResponse(
    val id: String?,
    val estado: String?
)

// null si al borrador le falta algo que S06 o S07 tendrían que haber exigido
fun Borrador.toRequest(recursoIds: List<String>): PiezaRequest? {
    val formatoElegido = formato ?: return null
    val tipoElegido = tipo ?: return null
    val referencia = referenciaId ?: return null
    return PiezaRequest(
        formato = formatoElegido.name,
        idea = idea.trim(),
        tipo = tipoElegido.name,
        condiciones = if (tipoElegido.pideCondiciones && !condiciones.vacias) {
            CondicionesRequest(
                precio = condiciones.precio.trim().ifBlank { null },
                fechas = condiciones.fechas.trim().ifBlank { null },
                limites = condiciones.limites.trim().ifBlank { null }
            )
        } else {
            null
        },
        referenciaId = referencia,
        recursoIds = recursoIds
    )
}