package com.alanturing.society.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.alanturing.society.ui.theme.Nunito
import com.alanturing.society.ui.theme.TextoTenue

/** Fila centrada con una pregunta y un enlace al lado: «¿Ya tienes cuenta? Iniciar sesión». */
@Composable
fun PreguntaConEnlace(
    pregunta: String,
    enlace: String,
    onEnlace: () -> Unit,
    tamano: TextUnit,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.Center,
        verticalArrangement = Arrangement.Center
    ) {
        Text(pregunta, modifier = Modifier.align(Alignment.CenterVertically), style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight(600), fontSize = tamano, color = TextoTenue))
        BotonTexto(texto = enlace, onClick = onEnlace, tamano = tamano, margenLateral = 6.dp)
    }
}
