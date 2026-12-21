package com.alanturing.society.core.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alanturing.society.core.ui.theme.AzulInterfaz
import com.alanturing.society.core.ui.theme.CristalAbajo
import com.alanturing.society.core.ui.theme.CristalArriba
import com.alanturing.society.core.ui.theme.DynaPuff
import com.alanturing.society.core.ui.theme.TintaInterfaz

/**
 * Esquema de las pantallas del alta (02, 02M, 03 y 04), como en el Figma: fondo de grafiti,
 * cabecera con «Atrás», el título en dos líneas (la segunda en azul) y la mascota a la derecha,
 * y debajo la hoja de cristal con el contenido de la pantalla.
 *
 * @param titulo      primera línea del título, en negro («Busca», «Estudiando»...)
 * @param tituloAzul  segunda línea, en azul («tu local»)
 * @param mascota     imagen de la mascota de la cabecera (R.drawable.mascota_...); null si no lleva, como 04
 * @param onVolver    qué hace «Atrás»; null si la pantalla no lo tiene
 * @param contenido   lo que va dentro de la hoja, colocado en columna
 */
@Composable
fun PantallaAlta(
    titulo: String,
    tituloAzul: String,
    @DrawableRes mascota: Int?,
    onVolver: (() -> Unit)?,
    modifier: Modifier = Modifier,
    contenido: @Composable ColumnScope.() -> Unit
) {
    FondoGrafiti(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding() // La cabecera empieza debajo de la barra de estado
        ) {
            CabeceraAlta(titulo, tituloAzul, mascota, onVolver)
            HojaCristal(
                modifier = Modifier
                    .weight(1f) // Ocupa todo lo que queda hasta abajo
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp),
                contenido = contenido
            )
        }
    }
}

// «Atrás» y el título a la izquierda, la mascota a la derecha
@Composable
private fun CabeceraAlta(
    titulo: String,
    tituloAzul: String,
    @DrawableRes mascota: Int?,
    onVolver: (() -> Unit)?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .padding(start = 16.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (onVolver != null) BotonVolver(onClick = onVolver)
            Text(
                text = buildAnnotatedString {
                    append(titulo)
                    append("\n")
                    withStyle(SpanStyle(color = AzulInterfaz)) { append(tituloAzul) }
                },
                style = TextStyle(
                    fontFamily = DynaPuff,
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp,
                    lineHeight = 34.sp,
                    letterSpacing = (-0.3).sp,
                    color = TintaInterfaz
                )
            )
        }
        if (mascota != null) {
            Image(
                painter = painterResource(mascota),
                contentDescription = null,
                modifier = Modifier.size(width = 100.dp, height = 134.dp),
                contentScale = ContentScale.Fit
            )
        }
    }
}

/**
 * Hoja de cristal con su asa arriba. Llega hasta el borde de abajo de la pantalla y aparta
 * su contenido de la barra de navegación y, si está abierto, del teclado.
 */
@Composable
fun HojaCristal(
    modifier: Modifier = Modifier,
    contenido: @Composable ColumnScope.() -> Unit
) {
    val forma = RoundedCornerShape(32.dp)
    Column(
        modifier = modifier
            .clip(forma)
            .background(Brush.verticalGradient(listOf(CristalArriba, CristalAbajo)))
            .border(1.25.dp, Color.White.copy(alpha = 0.9f), forma)
            // Se queda con la más alta de las dos: la barra de navegación o el teclado
            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
            .padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // El asa
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .size(width = 36.dp, height = 5.dp)
                .clip(RoundedCornerShape(50))
                .background(TintaInterfaz.copy(alpha = 0.15f))
        )
        contenido()
    }
}
