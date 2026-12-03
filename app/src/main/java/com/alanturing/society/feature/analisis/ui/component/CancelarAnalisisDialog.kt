package com.alanturing.society.feature.analisis.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.alanturing.society.R

/**
 * Modal M03 «¿Cancelar el análisis?». Confirmar cancela el análisis y vuelve a 02;
 * «Seguir analizando» cierra el modal y la pantalla sigue como estaba.
 */
@Composable
fun CancelarAnalisisDialog(
    cancelando: Boolean,
    error: Boolean,
    onConfirmar: () -> Unit,
    onCerrar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text(stringResource(R.string.m03_titulo)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.m03_texto))
                if (error) {
                    Text(
                        text = stringResource(R.string.m03_error),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onConfirmar, enabled = !cancelando) {
                if (cancelando) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Text(stringResource(R.string.m03_confirmar))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onCerrar, enabled = !cancelando) {
                Text(stringResource(R.string.m03_seguir))
            }
        }
    )
}
