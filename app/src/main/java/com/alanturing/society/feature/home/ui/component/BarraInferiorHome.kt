package com.alanturing.society.feature.home.ui.component

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.*
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.alanturing.society.R
import com.alanturing.society.ui.component.*
import com.alanturing.society.ui.theme.*

@Composable
fun BarraInferiorHome(
    onCalendario: () -> Unit,
    onCrearContenido: () -> Unit,
    onPerfil: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 10.dp)
            .background(Crema, RoundedCornerShape(38.dp)).padding(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DestinoHome(IconosHome.Inicio, stringResource(R.string.home_inicio), true) {}
        DestinoHome(IconosHome.Calendario, stringResource(R.string.home_calendario), false, onCalendario)
        DestinoHome(IconosHome.Mas, stringResource(R.string.home_crear), false, onCrearContenido)
        DestinoHome(IconosHome.Perfil, stringResource(R.string.home_perfil), false, onPerfil)
    }
}

@Composable
private fun RowScope.DestinoHome(icono: ImageVector, nombre: String, actual: Boolean, abrir: () -> Unit) {
    val color = if (actual) Crema else Tinta
    Column(
        Modifier.weight(1f).clip(CircleShape).background(if (actual) Tinta else Crema)
            .selectable(actual, role = Role.Tab, onClick = abrir).padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icono, null, Modifier.size(22.dp), tint = color)
        Text(nombre, style = MaterialTheme.typography.labelMedium, color = color)
    }
}
