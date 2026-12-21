package com.alanturing.society.feature.home.ui.component

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alanturing.society.R
import com.alanturing.society.feature.home.model.Confianza
import com.alanturing.society.core.ui.theme.AzulInterfaz
import com.alanturing.society.core.ui.theme.Nunito
import com.alanturing.society.core.ui.theme.Positivo
import com.alanturing.society.core.ui.theme.TextoTerciario
import com.alanturing.society.core.ui.theme.TintaInterfaz

/**
 * Tres barras y la palabra, como la etiqueta del panel web, para que las dos se vean igual (D-23).
 * Observado llena las tres; Estimado, dos; Hipótesis, una.
 */
@Composable
fun EtiquetaConfianza(confianza: Confianza, modifier: Modifier = Modifier) {
    val color = colorDeConfianza(confianza)
    val llenas = when (confianza) {
        Confianza.OBSERVADO -> 3
        Confianza.ESTIMADO -> 2
        Confianza.HIPOTESIS -> 1
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.10f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            for (i in 1..3) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height((4 + i * 3).dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (i <= llenas) color else TintaInterfaz.copy(alpha = 0.15f))
                )
            }
        }
        Text(
            text = stringResource(nombreDeConfianza(confianza)),
            style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = color)
        )
    }
}

private fun colorDeConfianza(confianza: Confianza): Color = when (confianza) {
    Confianza.OBSERVADO -> Positivo
    Confianza.ESTIMADO -> AzulInterfaz
    Confianza.HIPOTESIS -> TextoTerciario
}

@StringRes
private fun nombreDeConfianza(confianza: Confianza): Int = when (confianza) {
    Confianza.OBSERVADO -> R.string.home_confianza_observado
    Confianza.ESTIMADO -> R.string.home_confianza_estimado
    Confianza.HIPOTESIS -> R.string.home_confianza_hipotesis
}

@Preview(showBackground = true)
@Composable
private fun PreviewEtiquetaConfianza() {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Confianza.entries.forEach { EtiquetaConfianza(it) }
    }
}
