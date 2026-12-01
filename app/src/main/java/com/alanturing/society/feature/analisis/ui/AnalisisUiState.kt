package com.alanturing.society.feature.analisis.ui

import com.alanturing.society.feature.analisis.model.PasoAnalisis

// Estado de la pantalla S03: qué se ve en el centro y cómo van el modal y los botones
data class AnalisisUiState(
    val nombreLocal: String? = null, // null hasta que responde GET /restaurantes/mio
    val pantalla: PantallaAnalisis = PantallaAnalisis.Cargando,
    val mostrarCancelar: Boolean = false, // modal M03 abierto
    val cancelando: Boolean = false,      // esperando a POST /analisis/{id}/cancelar
    val errorCancelar: Boolean = false,   // no se ha podido cancelar: se avisa dentro del modal
    val ocupado: Boolean = false,         // «Reintentar» o «Seguir a mano» en marcha
    val errorConexion: Boolean = false    // «Reintentar» o «Seguir a mano» han fallado
)

// Lo que se ve en el centro de la pantalla
sealed interface PantallaAnalisis {
    data object Cargando : PantallaAnalisis

    data class EnCurso(
        val pasos: List<PasoAnalisis>,
        val terminados: Int,          // el «3» de «3 de 5»
        val minutosRestantes: Int?    // null = sin estimación; 0 = «Casi listo…»
    ) : PantallaAnalisis

    data class Error(val motivo: MotivoError) : PantallaAnalisis
}

enum class MotivoError {
    ANALISIS_FALLIDO, // la API dice ERROR
    TIEMPO_AGOTADO,   // 5 minutos sin terminar
    NO_ENCONTRADO     // 404: el análisis no existe o es de otra cuenta
}

// «Quedan unos N min». Redondea hacia arriba para no decir «0 min» cuando aún falta algo.
// Devuelve null si la API no manda estimación
fun minutosRestantes(segundos: Int?): Int? = segundos?.let { (it.coerceAtLeast(0) + 59) / 60 }
