package com.alanturing.society.feature.home.ui.component

import androidx.annotation.StringRes
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.alanturing.society.R
import com.alanturing.society.feature.home.model.Confianza
import com.alanturing.society.ui.component.*
import com.alanturing.society.ui.theme.*

@Composable
fun EtiquetaConfianza(confianza: Confianza, modifier: Modifier = Modifier) {
    Text(stringResource(nombreDeConfianza(confianza)), modifier, color = Hielo,
        style = MaterialTheme.typography.labelMedium)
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
