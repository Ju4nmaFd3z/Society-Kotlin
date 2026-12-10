package com.alanturing.society.feature.crearcontenidograph.ui

// Se comprueba antes de llamar a la API
val MIMES_REFERENCIA = setOf("image/jpeg", "image/png")
const val REFERENCIA_MAX_BYTES = 10L * 1024 * 1024

// null si la imagen se puede subir. Si el sistema no da el tamaño, decide la API
fun comprobarReferencia(mime: String?, tamano: Long?): AvisoEstetica? = when {
    mime !in MIMES_REFERENCIA -> AvisoEstetica.FORMATO
    tamano != null && tamano > REFERENCIA_MAX_BYTES -> AvisoEstetica.TAMANO
    else -> null
}
