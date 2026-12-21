package com.alanturing.society.core.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.alanturing.society.R
import com.alanturing.society.core.ui.theme.PapelInterfaz

/**
 * Fondo de grafiti de las pantallas del alta (01 a 04). Ocupa la pantalla entera, también
 * debajo de la barra de estado y de la de navegación, así que no deja huecos en ningún móvil.
 * Lo que va encima tiene que apartarse de esas barras él mismo (statusBarsPadding, navigationBarsPadding...).
 *
 * @param modifier  para colocarlo desde la pantalla que lo usa
 * @param contenido lo que se dibuja encima del fondo
 */
@Composable
fun FondoGrafiti(
    modifier: Modifier = Modifier,
    contenido: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PapelInterfaz) // Por si la imagen tarda en pintarse
    ) {
        Image(
            painter = painterResource(R.drawable.fondo_grafiti),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            // Rellena la pantalla sin deformarse: si el móvil es más ancho o más alto que
            // el diseño, recorta lo que sobra por igual a los dos lados
            contentScale = ContentScale.Crop
        )
        contenido()
    }
}
