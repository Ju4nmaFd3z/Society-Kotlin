package com.alanturing.society.feature.crearcontenidograph.model

import java.security.MessageDigest

const val MIME_FOTO = "image/jpeg"
const val FOTO_MAX_BYTES = 10 * 1024 * 1024
const val FOTO_LADO_MIN = 1080

// Procedencia de la foto
enum class Procedencia { GALERIA, CAMARA }

val Formato.minFotos: Int
    get() = when (this) {
        Formato.CARRUSEL -> 3
        Formato.HISTORIA -> 1
    }

val Formato.maxFotos: Int
    get() = when (this) {
        Formato.CARRUSEL -> 5
        Formato.HISTORIA -> 3
    }

// La foto ya lista para subir
class FotoPreparada(
    val bytes: ByteArray,
    val ancho: Int,
    val alto: Int,
    val sha256: String
)

// Foto del local registrada en la API.
data class FotoSubida(
    val recursoId: String,
    val url: String,
    val ancho: Int,
    val alto: Int
) {
    // Avisa que saldra pixelada la imagen con un tamaño menor
    val pixelada: Boolean
        get() = minOf(ancho, alto) < FOTO_LADO_MIN
    }

// Pagina de fotos subidas
data class PaginaFotos(
    val fotos: List<FotoSubida>,
    val hayMas: Boolean
)

// La API pide la huella en hexadecimal y en minúsculas: ^[a-f0-9]{64}$
fun huellaSha256(bytes: ByteArray): String =
    MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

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