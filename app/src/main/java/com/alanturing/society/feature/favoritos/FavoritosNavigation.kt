package com.alanturing.society.feature.favoritos

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.alanturing.society.feature.favoritos.ui.FavoritosScreen
import com.alanturing.society.feature.favoritos.ui.FavoritosViewModel
import com.alanturing.society.navigation.FavoritosRoute

// Lo llama quien quiera navegar aquí
fun NavController.navigateToFavoritos() = navigate(FavoritosRoute)

// Lo que se muestra cuando la ruta está activa
fun NavGraphBuilder.favoritosDestination(
    onPieza: (String) -> Unit, // piezaId de la favorita tocada → 09
    onVolver: () -> Unit
) {
    composable<FavoritosRoute> {
        val viewModel: FavoritosViewModel = hiltViewModel()
        val estado by viewModel.estado.collectAsState()

        FavoritosScreen(
            estado = estado,
            onPieza = onPieza,
            onQuitar = viewModel::quitar,
            onVolver = onVolver
        )
    }
}
