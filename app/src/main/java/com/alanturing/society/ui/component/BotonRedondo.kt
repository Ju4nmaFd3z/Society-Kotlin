package com.alanturing.society.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Botón redondo con un icono en el centro: volver atrás, buscar... */
@Composable
fun BotonRedondo(
    icono: Int,
    descripcion: String,
    onClick: () -> Unit,
    fondo: Color,
    modifier: Modifier = Modifier,
    colorIcono: Color = Color.White,
    tamano: Dp = 48.dp,
    enabled: Boolean = true
) {
    Box(
        modifier = modifier
            .size(tamano)
            .clip(CircleShape)
            .background(fondo)
            .clickable(enabled = enabled, role = Role.Button, onClickLabel = descripcion, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(painterResource(icono), contentDescription = descripcion, tint = colorIcono, modifier = Modifier.size(22.dp))
    }
}
