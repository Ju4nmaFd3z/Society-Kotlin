package com.alanturing.society.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alanturing.society.ui.theme.Hielo
import com.alanturing.society.ui.theme.Nunito

/**
 * Botón que es solo texto, sin fondo: acciones secundarias como «Ya tengo cuenta» o «Reintentar».
 * Mide al menos 48 dp de alto para que sea fácil de pulsar.
 */
@Composable
fun BotonTexto(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = Hielo,
    tamano: TextUnit = 16.sp,
    grosor: Int = 800,
    margenLateral: Dp = 18.dp,
    enabled: Boolean = true
) {
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = margenLateral),
        contentAlignment = Alignment.Center
    ) {
        Text(texto, style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight(grosor), fontSize = tamano, color = color))
    }
}
