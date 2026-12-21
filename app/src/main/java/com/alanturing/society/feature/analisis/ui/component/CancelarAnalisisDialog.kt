package com.alanturing.society.feature.analisis.ui.component

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.res.*
import com.alanturing.society.R
import com.alanturing.society.ui.component.*
import com.alanturing.society.ui.theme.*

@Composable
fun CancelarAnalisisDialog(
    cancelando: Boolean,
    error: Boolean,
    onConfirmar: () -> Unit,
    onCerrar: () -> Unit
) {
    DialogoSociety(
        stringResource(R.string.m03_titulo), stringResource(R.string.m03_confirmar),
        stringResource(R.string.m03_seguir), cancelando, onConfirmar, onCerrar
    ) {
        Text(stringResource(R.string.m03_texto), style = TextoParrafo)
        if (error) Aviso(stringResource(R.string.m03_error))
    }
}
