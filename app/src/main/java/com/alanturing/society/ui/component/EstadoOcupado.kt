package com.alanturing.society.ui.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alanturing.society.ui.theme.Capa
import com.alanturing.society.ui.theme.Hielo
import com.alanturing.society.ui.theme.Nunito
import com.alanturing.society.ui.theme.TextoClaro

/** Píldora que ocupa el sitio del botón mientras algo se está haciendo: «Comprobando…», «Guardando…». */
@Composable
fun EstadoOcupado(texto: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .background(Capa, CircleShape)
            .semantics { liveRegion = LiveRegionMode.Polite },
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Rueda()
        Text(texto, style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight(600), fontSize = 16.sp, color = TextoClaro))
    }
}

// Aro de tres cuartos girando
@Composable
private fun Rueda() {
    val giro by rememberInfiniteTransition(label = "rueda").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(800, easing = LinearEasing)),
        label = "giro"
    )
    Canvas(modifier = Modifier.size(20.dp).rotate(giro)) {
        val grosor = 3.dp.toPx()
        drawArc(
            color = Hielo,
            startAngle = 45f + 90f,
            sweepAngle = 270f,
            useCenter = false,
            topLeft = Offset(grosor / 2, grosor / 2),
            size = Size(size.width - grosor, size.height - grosor),
            style = Stroke(width = grosor)
        )
    }
}
