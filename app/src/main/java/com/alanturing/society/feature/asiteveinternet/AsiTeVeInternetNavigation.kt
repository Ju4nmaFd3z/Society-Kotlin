package com.alanturing.society.feature.asiteveinternet

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.alanturing.society.feature.asiteveinternet.ui.AsiTeVeInternetScreen
import com.alanturing.society.feature.asiteveinternet.ui.AsiTeVeInternetViewModel
import com.alanturing.society.feature.asiteveinternet.ui.SalidaFicha
import com.alanturing.society.navigation.AsiTeVeInternetRoute

fun NavController.navigateToAsiTeVeInternet(restauranteId: String, modoEdicion: Boolean)
    = navigate(AsiTeVeInternetRoute(restauranteId, modoEdicion))

// Lo que se muestra cuando la ruta está activa. El restauranteId y el modoEdicion los lee el ViewModel
fun NavGraphBuilder.asiTeVeInternetDestination(
    onTerminado: () -> Unit,      // ficha confirmada durante el alta → 05
    onVolver: () -> Unit,         // «atrás» o ficha confirmada en modo edición → vuelve a 13 · Perfil
    onSesionCaducada: () -> Unit  // la sesión ha caducado → 01A
) {
    composable<AsiTeVeInternetRoute> {
        val viewModel: AsiTeVeInternetViewModel = hiltViewModel()
        val estado by viewModel.estado.collectAsState()
        val salida by viewModel.salida.collectAsState()

        // Navega una sola vez cuando el ViewModel decide salir
        LaunchedEffect(salida) {
            when (salida) {
                SalidaFicha.HOME -> onTerminado()
                SalidaFicha.VOLVER -> onVolver()
                SalidaFicha.ACCESO -> onSesionCaducada()
                null -> return@LaunchedEffect
            }
            viewModel.navegacionHecha()
        }

        AsiTeVeInternetScreen(
            estado = estado,
            // Durante el alta no hay «atrás»: la pila se vació al salir de 03
            onVolver = if (viewModel.modoEdicion) onVolver else null,
            onReintentar = viewModel::cargar,
            onEditar = viewModel::abrirEdicion,
            onCerrarEdicion = viewModel::cerrarEdicion,
            onGuardarTuLocal = viewModel::guardarTuLocal,
            onGuardarComoHablas = viewModel::guardarComoHablas,
            onConfirmar = viewModel::confirmar
        )
    }
}
