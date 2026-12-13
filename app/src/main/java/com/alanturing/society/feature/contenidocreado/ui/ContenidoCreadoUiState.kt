package com.alanturing.society.feature.contenidocreado.ui

import com.alanturing.society.feature.contenidocreado.model.CAMBIOS_MAX
import com.alanturing.society.feature.contenidocreado.model.COMENTARIO_MAX
import com.alanturing.society.feature.contenidocreado.model.COMENTARIO_MIN
import com.alanturing.society.feature.contenidocreado.model.Diapositiva
import com.alanturing.society.feature.contenidocreado.model.EstadoDiapositiva
import com.alanturing.society.feature.contenidocreado.model.EstadoPieza
import com.alanturing.society.feature.contenidocreado.model.PiezaGenerada

// Estado de la pantalla 09: la pieza y el campo «¿Cambiar algo?» de la diapositiva que se ve
data class ContenidoCreadoUiState(
    val pantalla: PantallaContenido = PantallaContenido.Cargando,
    val actual: Int = 1,               // posición de la diapositiva que se ve en grande
    val comentario: String = "",
    val enviandoCambio: Boolean = false,
    val avisoCambio: AvisoCambio? = null,
    val mensajeCambio: String? = null  // el de la API en un 400 o un 429
)

sealed interface PantallaContenido {
    data object Cargando : PantallaContenido
    data class ConPieza(val pieza: PiezaGenerada) : PantallaContenido
    data class Error(val motivo: MotivoError) : PantallaContenido
}

enum class MotivoError {
    GENERACION_FALLIDA, // la pieza está en ERROR
    SIN_GENERAR,        // se quedó en BORRADOR: S08 la creó pero no la generó
    TIEMPO_AGOTADO,     // 5 minutos sin terminar
    NO_ENCONTRADO       // 404: no existe o es de otra cuenta
}

enum class AvisoCambio {
    COMENTARIO, // menos de 3 o más de 300 caracteres
    INVALIDO,   // 400
    LIMITE,     // 429: 3 cambios (D-17) o 40 imágenes hoy (D-32)
    CONFLICTO,  // 409: la pieza ya no está LISTA
    CONEXION
}

val ContenidoCreadoUiState.pieza: PiezaGenerada?
    get() = (pantalla as? PantallaContenido.ConPieza)?.pieza

val ContenidoCreadoUiState.diapositivaActual: Diapositiva?
    get() = pieza?.diapositivas?.firstOrNull { it.posicion == actual }

// Mientras algo se genere hay que seguir preguntando. Tras un cambio la pieza sigue LISTA,
// pero esa diapositiva vuelve a GENERANDO
fun PiezaGenerada.enMarcha(): Boolean =
    estado == EstadoPieza.GENERANDO || diapositivas.any { it.estado == EstadoDiapositiva.GENERANDO }

fun PiezaGenerada.generadas(): Int = diapositivas.count { it.estado == EstadoDiapositiva.GENERADA }

// «Descripción y hashtags» se activa solo con todas generadas
fun PiezaGenerada.todasGeneradas(): Boolean =
    diapositivas.isNotEmpty() && diapositivas.all { it.estado == EstadoDiapositiva.GENERADA }

// La API solo acepta cambios con la pieza LISTA (409 si no). Una diapositiva en ERROR también
// se puede cambiar: es la forma de reintentarla
fun PiezaGenerada.puedeCambiar(diapositiva: Diapositiva): Boolean =
    estado == EstadoPieza.LISTA &&
        diapositiva.estado != EstadoDiapositiva.GENERANDO &&
        diapositiva.regeneracionesUsadas < CAMBIOS_MAX

fun comentarioValido(texto: String): Boolean = texto.trim().length in COMENTARIO_MIN..COMENTARIO_MAX

// La pieza con una diapositiva sustituida, para pintar el 202 sin esperar a la siguiente consulta
fun PiezaGenerada.con(diapositiva: Diapositiva): PiezaGenerada =
    copy(diapositivas = diapositivas.map { if (it.posicion == diapositiva.posicion) diapositiva else it })
