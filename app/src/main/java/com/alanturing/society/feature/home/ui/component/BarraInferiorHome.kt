package com.alanturing.society.feature.home.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.alanturing.society.R
import com.alanturing.society.core.ui.theme.AmarilloInterfaz
import com.alanturing.society.core.ui.theme.AzulInterfaz
import com.alanturing.society.core.ui.theme.TextoTerciario
import com.alanturing.society.core.ui.theme.TintaInterfaz

/**
 * Barra inferior de la Home: Inicio · Calendario · + · Estadísticas · Perfil.
 * Estadísticas se ve pero no navega: queda fuera del MVP («Próximamente»).
 */
@Composable
fun BarraInferiorHome(
    onCalendario: () -> Unit,
    onCrearContenido: () -> Unit,
    onPerfil: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colores = NavigationBarItemDefaults.colors(
        selectedIconColor = AzulInterfaz,
        selectedTextColor = AzulInterfaz,
        indicatorColor = AzulInterfaz.copy(alpha = 0.10f),
        unselectedIconColor = TextoTerciario,
        unselectedTextColor = TextoTerciario
    )
    NavigationBar(modifier = modifier, containerColor = Color.White.copy(alpha = 0.92f)) {
        NavigationBarItem(
            selected = true,
            onClick = {},
            icon = { Icon(IconosHome.Inicio, contentDescription = null) },
            label = { Text(stringResource(R.string.home_inicio)) },
            colors = colores
        )
        NavigationBarItem(
            selected = false,
            onClick = onCalendario,
            icon = { Icon(IconosHome.Calendario, contentDescription = null) },
            label = { Text(stringResource(R.string.home_calendario)) },
            colors = colores
        )
        NavigationBarItem(
            selected = false,
            onClick = onCrearContenido,
            icon = {
                Box(
                    modifier = Modifier.size(44.dp).clip(CircleShape).background(AmarilloInterfaz),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        IconosHome.Mas,
                        contentDescription = stringResource(R.string.home_crear_contenido),
                        tint = TintaInterfaz
                    )
                }
            },
            colors = colores
        )
        NavigationBarItem(
            selected = false,
            onClick = {},
            enabled = false,
            icon = {
                Icon(
                    painter = painterResource(R.drawable.ic_grafica),
                    contentDescription = stringResource(R.string.home_estadisticas),
                    modifier = Modifier.size(24.dp)
                )
            },
            label = { Text(stringResource(R.string.home_proximamente)) },
            colors = colores
        )
        NavigationBarItem(
            selected = false,
            onClick = onPerfil,
            icon = { Icon(IconosHome.Perfil, contentDescription = null) },
            label = { Text(stringResource(R.string.home_perfil)) },
            colors = colores
        )
    }
}
