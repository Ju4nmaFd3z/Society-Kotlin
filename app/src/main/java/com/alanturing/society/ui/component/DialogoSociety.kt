package com.alanturing.society.ui.component

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.alanturing.society.R
import com.alanturing.society.ui.theme.*

@Composable
fun DialogoSociety(
    titulo: String, confirmar: String, cancelar: String, ocupado: Boolean,
    onConfirmar: () -> Unit, onCerrar: () -> Unit, activo: Boolean = true,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Dialog(onDismissRequest = { if (!ocupado) onCerrar() }) {
        Column(
            Modifier.fillMaxWidth().background(Superficie, RoundedCornerShape(28.dp))
                .verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(titulo, style = TituloSeccion)
            contenido()
            if (ocupado) EstadoOcupado(stringResource(R.string.cargando))
            else BotonPrincipal(confirmar, onConfirmar, conFlecha = false, enabled = activo)
            BotonTexto(cancelar, onCerrar, Modifier.fillMaxWidth(), enabled = !ocupado)
        }
    }
}
