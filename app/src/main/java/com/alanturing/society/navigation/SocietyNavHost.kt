package com.alanturing.society.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.alanturing.society.feature.acceso.accesoDestination
import com.alanturing.society.feature.acceso.navigateToAcceso
import com.alanturing.society.feature.altamanual.altaManualDestination
import com.alanturing.society.feature.altamanual.navigateToAltaManual
import com.alanturing.society.feature.analisis.analisisDestination
import com.alanturing.society.feature.analisis.navigateToAnalisis
import com.alanturing.society.feature.asiteveinternet.asiTeVeInternetDestination
import com.alanturing.society.feature.asiteveinternet.navigateToAsiTeVeInternet
import com.alanturing.society.feature.bienvenida.bienvenidaDestination
import com.alanturing.society.feature.bienvenida.navigateToBienvenida
import com.alanturing.society.feature.calendario.calendarioDestination
import com.alanturing.society.feature.calendario.navigateToCalendario
import com.alanturing.society.feature.campanamedida.campanaMedidaDestination
import com.alanturing.society.feature.campanamedida.navigateToCampanaMedida
import com.alanturing.society.feature.campanapropuesta.campanaPropuestaDestination
import com.alanturing.society.feature.campanapropuesta.navigateToCampanaPropuesta
import com.alanturing.society.feature.contenidocreado.contenidoCreadoDestination
import com.alanturing.society.feature.contenidocreado.navigateToContenidoCreado
import com.alanturing.society.feature.crearcontenidograph.crearContenidoGraph
import com.alanturing.society.feature.crearcontenidograph.navigateToCrearContenido
import com.alanturing.society.feature.crearcontenidograph.navigateToEleccionEstilo
import com.alanturing.society.feature.crearcontenidograph.navigateToFotosLocal
import com.alanturing.society.feature.empezamos.empezamosDestination
import com.alanturing.society.feature.favoritos.favoritosDestination
import com.alanturing.society.feature.favoritos.navigateToFavoritos
import com.alanturing.society.feature.home.homeDestination
import com.alanturing.society.feature.home.navigateToHome
import com.alanturing.society.feature.perfil.navigateToPerfil
import com.alanturing.society.feature.perfil.perfilDestination
import com.alanturing.society.feature.publicarcontenido.navigateToPublicarContenido
import com.alanturing.society.feature.publicarcontenido.publicarContenidoDestination

@Composable
fun SocietyNavHost(
    startDestination: Any, // La ruta con la que arranca la app, la decide ArranqueViewModel
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
    ) {
        bienvenidaDestination(
            onDescubrir = { navController.navigateToAcceso() }
        )

        accesoDestination(
            // El ViewModel de Acceso ya ha elegido la pantalla según el estado del alta
            onSesionIniciada = { destino ->
                navController.navigate(destino) {
                    popUpTo(navController.graph.id) { inclusive = true } // «atrás» no vuelve a Acceso
                }
            },
            // Si Acceso es la pantalla inicial no hay nada atrás: se va a Bienvenida
            onVolver = { if (!navController.popBackStack()) navController.navigate(BienvenidaRoute) }
        )

        empezamosDestination(
            onAnalisisLanzado = { id -> navController.navigateToAnalisis(id) },
            onAltaManual = { navController.navigateToAltaManual() },
            onSesionCaducada = {
                navController.navigate(AccesoRoute) {
                    popUpTo(navController.graph.id) { inclusive = true } // «atrás» no vuelve a la búsqueda
                }
            }
        )

        altaManualDestination(
            onAnalisisLanzado = { id -> navController.navigateToAnalisis(id) },
            onVolver = { navController.popBackStack() },
            onSesionCaducada = {
                navController.navigate(AccesoRoute) {
                    popUpTo(navController.graph.id) { inclusive = true } // «atrás» no vuelve al formulario
                }
            }
        )

        // Al salir de S03 se vacía la pila: «atrás» no vuelve al análisis ni a la búsqueda
        analisisDestination(
            onTerminado = { restauranteId ->
                navController.navigate(AsiTeVeInternetRoute(restauranteId)) {
                    popUpTo(navController.graph.id) { inclusive = true }
                }
            },
            onCancelado = {
                navController.navigate(EmpezamosRoute) {
                    popUpTo(navController.graph.id) { inclusive = true }
                }
            },
            onSesionCaducada = {
                navController.navigate(AccesoRoute) {
                    popUpTo(navController.graph.id) { inclusive = true }
                }
            }
        )

        // Al confirmar la ficha termina el alta: se vacía la pila para que «atrás» no vuelva a 04
        asiTeVeInternetDestination(
            onTerminado = {
                navController.navigate(HomeRoute) {
                    popUpTo(navController.graph.id) { inclusive = true }
                }
            },
            onVolver = { navController.popBackStack() },
            onSesionCaducada = {
                navController.navigate(AccesoRoute) {
                    popUpTo(navController.graph.id) { inclusive = true }
                }
            }
        )

        homeDestination(
            onCrearContenido = { navController.navigateToCrearContenido() },
            onOportunidad = { oportunidadId -> navController.navigateToCampanaPropuesta(oportunidadId) },
            onPieza = { piezaId -> navController.navigateToContenidoCreado(piezaId) },
            onCampanaMedida = { navController.navigateToCampanaMedida() },
            onCalendario = { navController.navigateToCalendario() },
            onPerfil = { navController.navigateToPerfil() },
            onSesionCaducada = {
                navController.navigate(AccesoRoute) {
                    popUpTo(navController.graph.id) { inclusive = true }
                }
            }
        )

        crearContenidoGraph(
            navController = navController,
            onIdeaLista = { navController.navigateToEleccionEstilo() },
            onEstiloElegido = { navController.navigateToFotosLocal() },
            onGenerar = { piezaId ->
                navController.navigate(ContenidoCreadoRoute(piezaId)) {
                    popUpTo<CrearContenidoGraph> { inclusive = true } // el borrador ya es una pieza: «atrás» no vuelve a 08
                }
            },
            onVolver = { navController.popBackStack() },
            onSesionCaducada = {
                navController.navigate(AccesoRoute) {
                    popUpTo(navController.graph.id) { inclusive = true } // «atrás» no vuelve al borrador
                }
            }
        )

        contenidoCreadoDestination(
            onPublicar = { piezaId -> navController.navigateToPublicarContenido(piezaId) },
            // Desde la Home vuelve a ella, y desde 08 también: al generar se quitó el grafo de la pila
            onVolver = { navController.popBackStack() },
            onSesionCaducada = {
                navController.navigate(AccesoRoute) {
                    popUpTo(navController.graph.id) { inclusive = true }
                }
            }
        )

        publicarContenidoDestination(
            onPublicado = { navController.navigateToHome() } // TODO: volver a la Home que ya está en la pila, sin crear otra
        )

        campanaPropuestaDestination(
            onCrearCampana = { navController.navigateToCrearContenido("campana_demo") } // TODO: campanaId real que devuelve la API
        )

        campanaMedidaDestination(
            onPlanCreado = { navController.navigateToCampanaPropuesta("oportunidad_demo") } // TODO: ID real del plan creado
        )

        perfilDestination(
            onDatosLocal = { navController.navigateToAsiTeVeInternet("restaurante_demo", true) }, // TODO: restauranteId real del local
            onFavoritos = { navController.navigateToFavoritos() },
            onCerrarSesion = { navController.navigateToBienvenida() } // TODO: vaciar la pila para que atrás no vuelva al Perfil
        )

        favoritosDestination(
            onPieza = { piezaId -> navController.navigateToContenidoCreado(piezaId) },
            onVolver = { navController.popBackStack() }
        )

        calendarioDestination(
            onPieza = { navController.navigateToContenidoCreado("pieza_demo") } // TODO: piezaId de la pieza tocada
        )
    }
}
