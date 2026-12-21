package com.alanturing.society.feature.publicarcontenido

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.alanturing.society.feature.contenidocreado.ui.ContenidoCreadoViewModel
import com.alanturing.society.feature.contenidocreado.ui.pieza
import com.alanturing.society.feature.publicarcontenido.ui.PublicarContenidoScreen
import com.alanturing.society.navigation.ContenidoCreadoRoute
import com.alanturing.society.navigation.PublicarContenidoRoute

// Lo llama quien quiera navegar aquí, con la pieza que se va a publicar
fun NavController.navigateToPublicarContenido(piezaId: String) =
    navigate(PublicarContenidoRoute(piezaId))

// Usa la misma pieza que S09, sin copiar URLs firmadas a la ruta ni repetir la petición.
fun NavGraphBuilder.publicarContenidoDestination(navController: NavController, onSalir: () -> Unit) {
    composable<PublicarContenidoRoute> { entry ->
        val id = entry.toRoute<PublicarContenidoRoute>().piezaId
        val anterior = remember(entry) { navController.previousBackStackEntry }
        val pieza = if (anterior != null && anterior.destination.hasRoute<ContenidoCreadoRoute>()) {
            val modelo: ContenidoCreadoViewModel = hiltViewModel(anterior)
            val estado by modelo.estado.collectAsState()
            estado.pieza?.takeIf { it.id == id }
        } else null
        PublicarContenidoScreen(pieza = pieza, onVolver = { navController.popBackStack() }, onSalir = onSalir)
    }
}
