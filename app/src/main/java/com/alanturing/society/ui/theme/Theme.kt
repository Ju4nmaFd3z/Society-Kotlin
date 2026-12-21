package com.alanturing.society.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material3.LocalContentColor


private val EsquemaSociety = darkColorScheme(
    primary = Hielo, onPrimary = Tinta,
    secondary = Limon, onSecondary = Tinta,
    background = Fondo, onBackground = TextoClaro,
    surface = Superficie, onSurface = TextoClaro,
    surfaceVariant = CampoFondo, onSurfaceVariant = TextoTenue,
    surfaceContainer = Superficie, surfaceContainerHigh = Superficie,
    outline = CampoBorde, outlineVariant = CampoBorde,
    error = Alerta, onError = Tinta
)

@Composable
fun SocietyTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = EsquemaSociety, typography = Typography) {
        CompositionLocalProvider(LocalContentColor provides TextoClaro, content = content)
    }
}
