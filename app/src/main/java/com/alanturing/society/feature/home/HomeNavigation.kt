package com.alanturing.society.feature.home

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.alanturing.society.feature.home.ui.HomeScreen
import com.alanturing.society.feature.home.ui.HomeViewModel
import com.alanturing.society.feature.home.ui.SalidaHome
import com.alanturing.society.navigation.HomeRoute

// Lo llama quien quiera navegar aquí
fun NavController.navigateToHome() = navigate(HomeRoute)

// Lo que se muestra cuando la ruta está activa
fun NavGraphBuilder.homeDestination(
    onCrearContenido: () -> Unit,
    onOportunidad: (String) -> Unit, // oportunidadId de la tarjeta tocada → 11
    onPieza: (String) -> Unit,       // piezaId de la pieza tocada → 09
    onCampanaMedida: () -> Unit,
    onCalendario: () -> Unit,
    onPerfil: () -> Unit,
    onSesionCaducada: () -> Unit     // la sesión ha caducado → 01A
) {
    composable<HomeRoute> {
        val viewModel: HomeViewModel = hiltViewModel()
        val estado by viewModel.estado.collectAsState()
        val salida by viewModel.salida.collectAsState()
        val favoritas by viewModel.favoritas.collectAsState()

        // Navega una sola vez cuando el ViewModel decide salir
        LaunchedEffect(salida) {
            when (salida) {
                SalidaHome.ACCESO -> onSesionCaducada()
                null -> return@LaunchedEffect
            }
            viewModel.navegacionHecha()
        }

        HomeScreen(
            estado = estado,
            onReintentar = viewModel::cargar,
            onCrearContenido = onCrearContenido,
            onOportunidad = onOportunidad,
            onPieza = onPieza,
            favoritas = favoritas,
            onFavorita = viewModel::alternarFavorita,
            onCampanaMedida = onCampanaMedida,
            onCalendario = onCalendario,
            onPerfil = onPerfil
        )
    }
}
