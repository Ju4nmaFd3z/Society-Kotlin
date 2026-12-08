package com.alanturing.society.feature.crearcontenidograph.ui

import com.alanturing.society.feature.crearcontenidograph.model.Borrador

// Límites de S06 (D-16). Los máximos se cortan al escribir
const val IDEA_MIN = 10
const val IDEA_MAX = 300
const val CONDICION_MAX = 120

enum class ErrorIdea { OBLIGATORIO, CORTA }

data class ErroresIdea(
    val formato: ErrorIdea? = null,
    val idea: ErrorIdea? = null,
    val tipo: ErrorIdea? = null,
    val condiciones: ErrorIdea? = null // OFERTA o EVENTO sin ninguna condición
) {
    val vacios: Boolean
        get() = listOf(formato, idea, tipo, condiciones).all { it == null }
}

// Los espacios del principio y del final no cuentan
fun Borrador.validarIdea() = ErroresIdea(
    formato = if (formato == null) ErrorIdea.OBLIGATORIO else null,
    idea = when {
        idea.isBlank() -> ErrorIdea.OBLIGATORIO
        idea.trim().length < IDEA_MIN -> ErrorIdea.CORTA
        else -> null
    },
    tipo = if (tipo == null) ErrorIdea.OBLIGATORIO else null,
    condiciones = if (tipo?.pideCondiciones == true && condiciones.vacias) ErrorIdea.OBLIGATORIO else null
)
