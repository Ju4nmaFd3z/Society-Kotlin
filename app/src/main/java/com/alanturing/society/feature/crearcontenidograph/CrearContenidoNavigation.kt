package com.alanturing.society.feature.crearcontenidograph

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.alanturing.society.feature.crearcontenidograph.ui.CrearContenidoScreen
import com.alanturing.society.feature.crearcontenidograph.ui.CrearContenidoViewModel
import com.alanturing.society.feature.crearcontenidograph.ui.EleccionEstiloScreen
import com.alanturing.society.feature.crearcontenidograph.ui.FotosLocalScreen
import com.alanturing.society.feature.crearcontenidograph.ui.SalidaCrear
import com.alanturing.society.navigation.CrearContenidoGraph
import com.alanturing.society.navigation.CrearContenidoRoute
import com.alanturing.society.navigation.EleccionEstiloRoute
import com.alanturing.society.navigation.FotosLocalRoute

// Entra al grafo, que empieza siempre en 06. campanaId solo llega desde Campaña propuesta
fun NavController.navigateToCrearContenido(campanaId: String? = null) =
    navigate(CrearContenidoGraph(campanaId))

// Pasos dentro del grafo
fun NavController.navigateToEleccionEstilo() = navigate(EleccionEstiloRoute)
fun NavController.navigateToFotosLocal() = navigate(FotosLocalRoute)

// Los tres pasos van dentro del mismo grafo para que compartan el borrador
fun NavGraphBuilder.crearContenidoGraph(
    navController: NavController,
    onIdeaLista: () -> Unit,      // S06 validada → 07
    onEstiloElegido: () -> Unit,  // referencia elegida → 08
    onGenerar: (piezaId: String) -> Unit, // pieza en GENERANDO → 09
    onVolver: () -> Unit,
    onSesionCaducada: () -> Unit  // la sesión ha caducado → 01A
) {
    navigation<CrearContenidoGraph>(startDestination = CrearContenidoRoute) {
        composable<CrearContenidoRoute> { entrada ->
            val viewModel = viewModelDelGrafo(navController, entrada)
            val estado by viewModel.estado.collectAsState()
            val salida by viewModel.salida.collectAsState()

            // Cada paso atiende solo sus salidas: durante la animación hay dos en pantalla
            LaunchedEffect(salida) {
                when (salida) {
                    SalidaCrear.ESTETICA -> onIdeaLista()
                    SalidaCrear.ACCESO -> onSesionCaducada()
                    else -> return@LaunchedEffect
                }
                viewModel.navegacionHecha()
            }

            CrearContenidoScreen(
                estado = estado,
                onVolver = onVolver,
                onFormato = viewModel::elegirFormato,
                onIdea = viewModel::cambiarIdea,
                onTipo = viewModel::elegirTipo,
                onCondiciones = viewModel::cambiarCondiciones,
                onSiguiente = viewModel::siguienteDesdeIdea
            )
        }
        composable<EleccionEstiloRoute> { entrada ->
            val viewModel = viewModelDelGrafo(navController, entrada)
            val estado by viewModel.estado.collectAsState()
            val salida by viewModel.salida.collectAsState()

            LaunchedEffect(Unit) { viewModel.entrarEnEstetica() }

            LaunchedEffect(salida) {
                when (salida) {
                    SalidaCrear.FOTOS -> onEstiloElegido()
                    SalidaCrear.ACCESO -> onSesionCaducada()
                    else -> return@LaunchedEffect
                }
                viewModel.navegacionHecha()
            }

            EleccionEstiloScreen(
                estado = estado,
                onVolver = onVolver,
                onReintentar = viewModel::cargarEstetica,
                onElegir = viewModel::elegirReferencia,
                onSubir = viewModel::subirReferencia,
                onSiguiente = viewModel::siguienteDesdeEstetica
            )
        }
        composable<FotosLocalRoute> { entrada ->
            val viewModel = viewModelDelGrafo(navController, entrada)
            val estado by viewModel.estado.collectAsState()
            val salida by viewModel.salida.collectAsState()

            LaunchedEffect(salida) {
                when (salida) {
                    SalidaCrear.CONTENIDO -> estado.piezaId?.let(onGenerar)
                    SalidaCrear.ACCESO -> onSesionCaducada()
                    else -> return@LaunchedEffect
                }
                viewModel.navegacionHecha()
            }

            FotosLocalScreen(
                estado = estado,
                onVolver = onVolver,
                onAnadir = viewModel::anadirFotos,
                onQuitar = viewModel::quitarFoto,
                onReintentar = viewModel::reintentarFoto,
                onAbrirSubidas = viewModel::abrirSubidas,
                onElegirSubida = viewModel::elegirSubida,
                onVerMasSubidas = viewModel::verMasSubidas,
                onCerrarSubidas = viewModel::cerrarSubidas,
                onDerechos = viewModel::marcarDerechos,
                onGenerar = viewModel::generar
            )
        }
    }
}

// Pedido a la entrada del grafo para que 06, 07 y 08 compartan el mismo ViewModel
@Composable
private fun viewModelDelGrafo(navController: NavController, entrada: NavBackStackEntry): CrearContenidoViewModel {
    val grafo = remember(entrada) { navController.getBackStackEntry<CrearContenidoGraph>() }
    return hiltViewModel(grafo)
}
