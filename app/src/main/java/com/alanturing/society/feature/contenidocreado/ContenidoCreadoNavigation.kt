package com.alanturing.society.feature.contenidocreado

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.alanturing.society.feature.contenidocreado.ui.ContenidoCreadoScreen
import com.alanturing.society.feature.contenidocreado.ui.ContenidoCreadoViewModel
import com.alanturing.society.navigation.AccesoRoute
import com.alanturing.society.navigation.ContenidoCreadoRoute
import com.alanturing.society.navigation.PublicarContenidoRoute

// Lo llama quien quiera navegar aquí, con la pieza que se va a revisar
fun NavController.navigateToContenidoCreado(piezaId: String) =
    navigate(ContenidoCreadoRoute(piezaId))

// Lo que se muestra cuando la ruta está activa. El piezaId de la ruta lo lee el ViewModel
fun NavGraphBuilder.contenidoCreadoDestination(
    onPublicar: (piezaId: String) -> Unit,
    onVolver: () -> Unit,
    onSesionCaducada: () -> Unit
) {
    composable<ContenidoCreadoRoute> {
        val viewModel: ContenidoCreadoViewModel = hiltViewModel()
        val estado by viewModel.estado.collectAsState()
        val destino by viewModel.destino.collectAsState()

        // Navega una sola vez cuando el ViewModel elige destino
        LaunchedEffect(destino) {
            when (val ruta = destino) {
                is PublicarContenidoRoute -> onPublicar(ruta.piezaId)
                AccesoRoute -> onSesionCaducada()
                else -> return@LaunchedEffect
            }
            viewModel.navegacionHecha()
        }

        ContenidoCreadoScreen(
            estado = estado,
            onVolver = onVolver,
            onElegir = viewModel::elegir,
            onComentario = viewModel::cambiarComentario,
            onRegenerar = viewModel::regenerar,
            onPublicar = viewModel::publicar,
            onReintentar = viewModel::reintentar
        )
    }
}
