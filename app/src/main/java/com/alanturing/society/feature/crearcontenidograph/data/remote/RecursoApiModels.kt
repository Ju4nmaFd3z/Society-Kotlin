package com.alanturing.society.feature.crearcontenidograph.data.remote

import com.alanturing.society.feature.crearcontenidograph.model.FotoSubida
import com.alanturing.society.feature.crearcontenidograph.model.PaginaFotos
import com.alanturing.society.feature.crearcontenidograph.model.Referencia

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

// Cuerpo de POST /recursos
data class RecursoRequest(
    val storagePath: String,
    val mime: String,
    val ancho: Int,
    val alto: Int,
    val bytes: Int,
    val sha256: String,
    val procedencia: String,
    val derechosAceptados: Boolean = true
)

// Recurso del contrato
data class RecursoResponse(
    val id: String?,
    val url: String?,
    val ancho: Int?,
    val alto: Int?
)

// PaginaRecursos de GET /recursos
data class PaginaRecursosResponse(
    val datos: List<RecursoResponse>?,
    val total: Int?,
    val pagina: Int?,
    val tamano: Int?
)

// Sin id no se puede usar en la pieza y sin url no se puede pintar: se descarta
fun RecursoResponse.toModel(): FotoSubida? {
    val recursoId = id?.takeIf { it.isNotBlank() } ?: return null
    val imagen = url?.takeIf { it.isNotBlank() } ?: return null
    return FotoSubida(recursoId, imagen, ancho ?: 0, alto ?: 0)
}

fun PaginaRecursosResponse.toModel(): PaginaFotos {
    val vistas = (pagina ?: 1) * (tamano ?: 0)
    return PaginaFotos(
        fotos = datos.orEmpty().mapNotNull { it.toModel() },
        hayMas = vistas < (total ?: 0)
    )
}
