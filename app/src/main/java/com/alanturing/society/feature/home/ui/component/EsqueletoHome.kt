package com.alanturing.society.feature.home.ui.component

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * La forma de la Home mientras carga: la cabecera, tres tarjetas de oportunidad y la fila
 * de estilos, en bloques blancos que laten. Así la pantalla no da saltos al llegar los datos.
 */
@Composable
fun EsqueletoHome(modifier: Modifier = Modifier) {
    val latido by rememberInfiniteTransition(label = "esqueleto").animateFloat(
        initialValue = 0.45f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 800), RepeatMode.Reverse),
        label = "latido"
    )
    Column(
        modifier = modifier.padding(16.dp).alpha(latido),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Bloque(ancho = 220.dp, alto = 30.dp)
        Bloque(ancho = 150.dp, alto = 18.dp)
        Bloque(ancho = 180.dp, alto = 14.dp, modifier = Modifier.padding(top = 12.dp))
        repeat(3) { Bloque(alto = 130.dp, esquina = 28.dp) }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(3) { Bloque(ancho = 120.dp, alto = 150.dp, esquina = 20.dp) }
        }
    }
}

// Un bloque blanco. Sin ancho, ocupa toda la fila
@Composable
private fun Bloque(
    alto: Dp,
    modifier: Modifier = Modifier,
    ancho: Dp? = null,
    esquina: Dp = 10.dp
) {
    Box(
        modifier = modifier
            .then(if (ancho != null) Modifier.width(ancho) else Modifier.fillMaxWidth())
            .height(alto)
            .clip(RoundedCornerShape(esquina))
            .background(Color.White)
    )
}
