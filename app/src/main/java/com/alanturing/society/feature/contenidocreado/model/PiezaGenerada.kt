package com.alanturing.society.feature.contenidocreado.model

import com.alanturing.society.feature.crearcontenidograph.model.Formato

// Cada diapositiva admite 3 cambios (D-17)
const val CAMBIOS_MAX = 3

// RegenerarPeticion del contrato: el comentario va de 3 a 300 caracteres
const val COMENTARIO_MIN = 3
const val COMENTARIO_MAX = 300

// EstadoPieza del contrato. No es el de la Home, que solo pinta BORRADOR y PUBLICADA
enum class EstadoPieza {
    BORRADOR,
    GENERANDO,
    LISTA,
    ERROR,
    APROBADA,
    PUBLICANDO,
    PUBLICADA,
    ERROR_PUBLICACION
}

enum class EstadoDiapositiva { PENDIENTE, GENERANDO, GENERADA, ERROR }

// MODERACION: la imagen no cumple las normas del proveedor
enum class ErrorDiapositiva { MODERACION, PROVEEDOR_NO_DISPONIBLE, INTERNO }

data class Diapositiva(
    val posicion: Int,
    val estado: EstadoDiapositiva,
    val funcion: String?,   // «Portada»... según el plan de la IA
    val texto: String?,
    val imagenUrl: String?, // firmada, caduca en 1 h. Solo si está GENERADA
    val regeneracionesUsadas: Int,
    val error: ErrorDiapositiva?
)

// La pieza tal y como la sigue 09. diapositivas está vacía hasta que PLAN_PIEZA crea el plan
data class PiezaGenerada(
    val id: String,
    val formato: Formato,
    val estado: EstadoPieza,
    val tiempoRestanteSeg: Int?, // solo mientras se genera (D-19)
    val diapositivas: List<Diapositiva>
)
