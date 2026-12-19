package com.alanturing.society.feature.home.ui.component

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * Iconos de trazo de la barra inferior, la campana y el corazón de favoritas. Van en código porque la app no
 * incluye material-icons y la issue no toca res/drawable. Icon los tiñe con su tint.
 */
object IconosHome {
    val Inicio: ImageVector by lazy {
        icono("Inicio", "M4 10.5L12 4l8 6.5V19a1 1 0 0 1-1 1h-4v-6h-6v6H5a1 1 0 0 1-1-1z")
    }
    val Calendario: ImageVector by lazy {
        icono(
            "Calendario",
            "M5 6h14a1 1 0 0 1 1 1v12a1 1 0 0 1-1 1H5a1 1 0 0 1-1-1V7a1 1 0 0 1 1-1z",
            "M4 10h16", "M8 4v4", "M16 4v4"
        )
    }
    val Mas: ImageVector by lazy {
        icono("Mas", "M12 5v14", "M5 12h14")
    }
    val Perfil: ImageVector by lazy {
        icono("Perfil", "M12 4a4 4 0 1 1 0 8a4 4 0 1 1 0-8z", "M4.5 20a7.5 7.5 0 0 1 15 0")
    }
    val Campana: ImageVector by lazy {
        icono("Campana", "M6 16v-5a6 6 0 0 1 12 0v5l1.5 2h-15z", "M10 20.5a2 2 0 0 0 4 0")
    }
    val Corazon: ImageVector by lazy {
        icono("Corazon", CORAZON)
    }
    val CorazonRelleno: ImageVector by lazy {
        icono("CorazonRelleno", CORAZON, relleno = true)
    }
}

private const val CORAZON = "M12 20s-7-4.4-7-10a4 4 0 0 1 7-2.6A4 4 0 0 1 19 10c0 5.6-7 10-7 10z"

// Un icono de 24 dp hecho con trazos redondeados, como los de res/drawable
private fun icono(nombre: String, vararg trazos: String, relleno: Boolean = false): ImageVector =
    ImageVector.Builder(
        name = nombre,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        trazos.forEach { trazo ->
            addPath(
                pathData = addPathNodes(trazo),
                fill = if (relleno) SolidColor(Color.Black) else null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            )
        }
    }.build()
