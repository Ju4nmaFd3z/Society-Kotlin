package com.alanturing.society.feature.acceso

import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.compose.runtime.Composable
import com.alanturing.society.navigation.IniciarSesionRoute
import com.alanturing.society.feature.acceso.ui.AccesoScreen
import com.alanturing.society.feature.acceso.ui.AccesoUiState
import com.alanturing.society.navigation.AccesoRoute
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import com.alanturing.society.feature.acceso.ui.AccesoViewModel

// Lo llama quien quiera navegar aquí
fun NavController.navigateToAcceso(iniciarSesion: Boolean = false) {
    if (iniciarSesion) navigate(IniciarSesionRoute) else navigate(AccesoRoute)
}

fun NavGraphBuilder.accesoDestination(onSesionIniciada: (Any) -> Unit, onVolver: () -> Unit) {
    composable<AccesoRoute> { Acceso(false, onSesionIniciada, onVolver) }
    composable<IniciarSesionRoute> { Acceso(true, onSesionIniciada, onVolver) }
}

@Composable
private fun Acceso(iniciarSesion: Boolean, onSesionIniciada: (Any) -> Unit, onVolver: () -> Unit) {
    val viewModel: AccesoViewModel = hiltViewModel()
    val estado by viewModel.estado.collectAsState()

    // En esta app de una sola Activity, LocalContext es la Activity que necesita Credential Manager
    val actividad = LocalContext.current

    // Al entrar, ofrece las credenciales guardadas en el gestor del sistema
    LaunchedEffect(Unit) {
        viewModel.recuperarGuardadas(actividad)
    }

    LaunchedEffect(estado) {
        val actual = estado
        if (actual is AccesoUiState.Hecho) {
            viewModel.navegacionHecha()
            onSesionIniciada(actual.destino)
        }
    }
    // La pantalla pinta el estado y avisa de lo que pulsa el usuario
    AccesoScreen(
        estado = estado,
        empiezaIniciandoSesion = iniciarSesion,
        onContinuar = { creando, email, password ->
            viewModel.continuar(actividad, creando, email, password)
        },
        onVolver = onVolver
    )
}
