package com.alanturing.society.feature.home.ui

import com.alanturing.society.feature.asiteveinternet.model.ResumenGoogle
import com.alanturing.society.feature.home.model.Estilo
import com.alanturing.society.feature.home.model.Oportunidad
import com.alanturing.society.feature.home.model.PiezaReciente

// Lo que se ve en S05 · Home
sealed interface HomeUiState {
    data object Cargando : HomeUiState
    data object Error : HomeUiState // no se ha podido saber qué local es o traer sus oportunidades
    data class ConDatos(
        val nombreLocal: String?,
        val resumen: ResumenGoogle?,              // null = cabecera sin estrellas
        val oportunidades: List<Oportunidad>,     // vacía = tarjeta «Crea tu primera pieza»
        val piezasRecientes: List<PiezaReciente>,
        val estilos: List<Estilo>
    ) : HomeUiState
}

// A dónde va la pantalla sin que lo pida el usuario
enum class SalidaHome {
    ACCESO // la sesión ha caducado → 01A
}
