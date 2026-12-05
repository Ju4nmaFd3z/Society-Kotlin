package com.alanturing.society.feature.asiteveinternet.ui

// Los bloques de S04 que se pueden cambiar con el lápiz (modal M04).
// «Tus colores y letras» no se edita: la API todavía no admite cambiar colores ni tipografías
enum class BloqueFicha { TU_LOCAL, COMO_HABLAS }

// Lo que puede estar mal en un campo de M04. Son las mismas reglas que comprueba la API
enum class ErrorCampo {
    NOMBRE_LONGITUD,   // el nombre debe tener entre 2 y 80 caracteres
    TEXTO_VACIO,       // la descripción o la frase no pueden quedar vacías si ya tenían texto
    TEXTO_LARGO,       // la descripción o la frase pasan de 200 caracteres
    TONOS_VACIOS,      // hace falta al menos un tono
    TONOS_DEMASIADOS,  // como mucho 5 tonos
    TONO_LARGO,        // cada tono, como mucho 30 caracteres
    TONOS_REPETIDOS    // no se puede repetir un tono
}

const val MAX_TONOS = 5
private const val MAX_TONO = 30
private const val MAX_TEXTO = 200

// «Cercano, Tradicional , ,Apetitoso» → [Cercano, Tradicional, Apetitoso]
fun separarTonos(texto: String): List<String> =
    texto.split(",").map { it.trim() }.filter { it.isNotEmpty() }

fun errorNombre(nombre: String): ErrorCampo? =
    if (nombre.trim().length !in 2..80) ErrorCampo.NOMBRE_LONGITUD else null

// La descripción y la frase de ejemplo siguen la misma regla. Si antes no había texto,
// se puede dejar vacío (no se guarda nada); si lo había, no se puede borrar del todo
fun errorTexto(texto: String, habiaTexto: Boolean): ErrorCampo? {
    val limpio = texto.trim()
    return when {
        limpio.isEmpty() && habiaTexto -> ErrorCampo.TEXTO_VACIO
        limpio.length > MAX_TEXTO -> ErrorCampo.TEXTO_LARGO
        else -> null
    }
}

fun errorTonos(tonos: List<String>): ErrorCampo? = when {
    tonos.isEmpty() -> ErrorCampo.TONOS_VACIOS
    tonos.size > MAX_TONOS -> ErrorCampo.TONOS_DEMASIADOS
    tonos.any { it.length > MAX_TONO } -> ErrorCampo.TONO_LARGO
    tonos.toSet().size != tonos.size -> ErrorCampo.TONOS_REPETIDOS
    else -> null
}
