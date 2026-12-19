package com.alanturing.society.feature.favoritos.ui

import com.alanturing.society.feature.home.model.PiezaReciente

// Lo que se ve en la lista de favoritas. No hay error: Room no depende de la red
sealed interface FavoritosUiState {
    data object Cargando : FavoritosUiState
    data object Vacia : FavoritosUiState
    data class ConFavoritas(val piezas: List<PiezaReciente>) : FavoritosUiState
}
