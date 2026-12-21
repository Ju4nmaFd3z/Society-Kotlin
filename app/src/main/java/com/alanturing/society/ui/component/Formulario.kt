package com.alanturing.society.ui.component

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.*
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.alanturing.society.R
import com.alanturing.society.ui.theme.*

@Composable
fun Campo(
    valor: String, onCambio: (String) -> Unit, etiqueta: String,
    activo: Boolean = true, error: String? = null, ejemplo: String? = null,
    lineas: Int = 1, teclado: KeyboardOptions = KeyboardOptions.Default
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(etiqueta, style = MaterialTheme.typography.labelLarge)
        OutlinedTextField(
            value = valor, onValueChange = onCambio, enabled = activo,
            singleLine = lineas == 1, minLines = lineas, maxLines = if (lineas == 1) 1 else lineas + 2,
            textStyle = TextoParrafo.copy(color = TextoClaro), keyboardOptions = teclado,
            placeholder = ejemplo?.let { { Text(it, color = CampoEjemplo, style = TextoParrafo) } },
            isError = error != null, shape = RoundedCornerShape(17.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CampoFondo, unfocusedContainerColor = CampoFondo,
                disabledContainerColor = CampoFondo, errorContainerColor = CampoFondo,
                unfocusedBorderColor = CampoBorde
            ),
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = etiqueta }
        )
        if (error != null) Text(error, color = Alerta, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun Opcion(texto: String, elegida: Boolean, activo: Boolean = true, onClick: () -> Unit) {
    Row(
        Modifier.heightIn(min = 48.dp).clip(CircleShape)
            .background(if (elegida) Hielo else CampoFondo)
            .border(1.dp, if (elegida) Hielo else CampoBorde, CircleShape)
            .selectable(elegida, enabled = activo, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (elegida) Icon(painterResource(R.drawable.ic_tick), null, Modifier.size(16.dp), tint = Tinta)
        Text(texto, color = if (elegida) Tinta else TextoClaro, style = MaterialTheme.typography.titleMedium)
    }
}
