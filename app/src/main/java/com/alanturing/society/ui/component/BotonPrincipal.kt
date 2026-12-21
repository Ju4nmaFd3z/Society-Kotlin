package com.alanturing.society.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alanturing.society.R
import com.alanturing.society.ui.theme.AzulBoton
import com.alanturing.society.ui.theme.Nunito

// Botón azul de la acción principal. La bienvenida lo usa en amarillo y los modales sin flecha
@Composable
fun BotonPrincipal(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    fondo: Color = AzulBoton,
    contenido: Color = Color.White,
    conFlecha: Boolean = true,
    enabled: Boolean = true
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(CircleShape)
            .background(fondo)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = texto,
            textAlign = TextAlign.Center,
            style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight(850), fontSize = 16.sp, color = contenido),
            modifier = Modifier.padding(horizontal = if (conFlecha) 44.dp else 20.dp, vertical = 12.dp)
        )
        // La flecha va pegada al borde derecho sin mover el texto del centro
        if (conFlecha) {
            Icon(
                painter = painterResource(R.drawable.ic_siguiente),
                contentDescription = null,
                tint = contenido,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 18.dp)
                    .size(21.dp)
            )
        }
    }
}
