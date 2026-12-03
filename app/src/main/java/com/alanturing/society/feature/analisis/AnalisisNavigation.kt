package com.alanturing.society.feature.analisis

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.alanturing.society.feature.analisis.ui.AnalisisScreen
import com.alanturing.society.feature.analisis.ui.AnalisisViewModel
import com.alanturing.society.navigation.AccesoRoute
import com.alanturing.society.navigation.AnalisisRoute
import com.alanturing.society.navigation.AsiTeVeInternetRoute
import com.alanturing.society.navigation.EmpezamosRoute

// Lo llama quien quiera navegar aquí
fun NavController.navigateToAnalisis(analisisId: String) =
    navigate(AnalisisRoute(analisisId))

// Lo que se muestra cuando la ruta está activa. El analisisId de la ruta lo lee el ViewModel
fun NavGraphBuilder.analisisDestination(
    onTerminado: (restauranteId: String) -> Unit,
    onCancelado: () -> Unit,
    onSesionCaducada: () -> Unit
) {
    composable<AnalisisRoute> {
        val viewModel: AnalisisViewModel = hiltViewModel()
        val estado by viewModel.estado.collectAsState()
        val destino by viewModel.destino.collectAsState()

        // Navega una sola vez cuando el ViewModel elige destino
        LaunchedEffect(destino) {
            when (val ruta = destino) {
                is AsiTeVeInternetRoute -> onTerminado(ruta.restauranteId)
                EmpezamosRoute -> onCancelado()
                AccesoRoute -> onSesionCaducada()
                else -> return@LaunchedEffect
            }
            viewModel.navegacionHecha()
        }

        // El «atrás» del sistema hace lo mismo que el botón de la pantalla: abre M03
        BackHandler { viewModel.pulsarAtras() }

        AnalisisScreen(
            estado = estado,
            onAtras = viewModel::pulsarAtras,
            onReintentar = viewModel::reintentar,
            onSeguirAMano = viewModel::seguirAMano,
            onConfirmarCancelar = viewModel::confirmarCancelar,
            onCerrarCancelar = viewModel::cerrarCancelar
        )
    }
}
