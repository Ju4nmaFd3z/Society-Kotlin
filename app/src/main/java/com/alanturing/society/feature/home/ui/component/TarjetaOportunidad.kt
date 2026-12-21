package com.alanturing.society.feature.home.ui.component

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.*
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.alanturing.society.R
import com.alanturing.society.feature.home.model.*
import com.alanturing.society.ui.component.*
import com.alanturing.society.ui.theme.*

@Composable
fun TarjetaOportunidad(oportunidad: Oportunidad?, onClick: () -> Unit) {
    val escena = when (oportunidad?.categoria) {
        null -> R.drawable.escena_primera
        Categoria.PRODUCTO -> R.drawable.escena_hoy
        Categoria.EXPERIENCIA, Categoria.EVENTO -> R.drawable.escena_sol
        else -> R.drawable.escena_menu
    }
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(CelesteMapa)
        .clickable(role = Role.Button, onClick = onClick)) {
        Image(painterResource(escena), null, Modifier.matchParentSize(), contentScale = ContentScale.Crop)
        Column(Modifier.fillMaxWidth().heightIn(min = 194.dp).padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.fillMaxWidth(0.52f)) {
                Text(oportunidad?.titulo ?: stringResource(R.string.home_primera_pieza_titulo),
                    style = MaterialTheme.typography.displaySmall, fontSize = 26.sp,
                    lineHeight = 1.04.em, letterSpacing = (-0.045).em, color = Tinta)
                if (oportunidad != null) {
                    val cantidad = oportunidad.piezasSugeridas
                    Text(pluralStringResource(R.plurals.home_piezas_sugeridas, cantidad, cantidad),
                        style = MaterialTheme.typography.labelMedium, color = Tinta)
                }
            }
            Spacer(Modifier.height(8.dp))
            Icon(painterResource(R.drawable.ic_siguiente), null,
                Modifier.size(40.dp).background(Tinta, CircleShape).padding(10.dp), tint = Crema)
        }
    }
}
