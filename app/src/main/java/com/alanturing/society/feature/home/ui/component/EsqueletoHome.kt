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
import com.alanturing.society.ui.theme.Capa
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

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
        Bloque(alto = 48.dp)
        Bloque(alto = 194.dp, esquina = 22.dp)
        Bloque(alto = 68.dp, esquina = 30.dp)
        Bloque(alto = 230.dp, esquina = 22.dp)
    }
}

// Un bloque. Sin ancho, ocupa toda la fila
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
            .background(Capa)
    )
}
