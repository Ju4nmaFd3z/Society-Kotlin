package com.alanturing.society.feature.crearcontenidograph.data.remote

import com.alanturing.society.feature.crearcontenidograph.model.Referencia

// Forma según el drawio: aún no está en openapi.yaml (SOCIETY-77)
data class ReferenciaResponse(
    val id: String?,
    val titulo: String?,
    val imagenUrl: String?, // URL firmada de 1 h
    val etiquetas: List<String>?
)

// Cuerpo de POST /recursos/subida
data class SubidaRequest(
    val destino: String,
    val mime: String
)

data class SubidaResponse(
    val urlSubida: String?,
    val storagePath: String?
)

// Cuerpo de POST /referencias-esteticas
data class ReferenciaRequest(
    val storagePath: String,
    val titulo: String
)

// Sin id o sin imagen no se puede elegir ni pintar: se descarta
fun ReferenciaResponse.toModel(): Referencia? {
    val idReferencia = id?.takeIf { it.isNotBlank() } ?: return null
    val url = imagenUrl?.takeIf { it.isNotBlank() } ?: return null
    return Referencia(
        id = idReferencia,
        titulo = titulo.orEmpty(),
        imagenUrl = url,
        etiquetas = etiquetas.orEmpty().filter { it.isNotBlank() }
    )
}
