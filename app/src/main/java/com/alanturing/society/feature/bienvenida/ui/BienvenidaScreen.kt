package com.alanturing.society.feature.bienvenida.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.alanturing.society.R
import com.alanturing.society.ui.component.BotonPrincipal
import com.alanturing.society.ui.component.BotonTexto
import com.alanturing.society.ui.component.MarcaSociety
import com.alanturing.society.ui.theme.DynaPuff
import com.alanturing.society.ui.theme.Fondo
import com.alanturing.society.ui.theme.Hielo
import com.alanturing.society.ui.theme.Limon
import com.alanturing.society.ui.theme.SocietyTheme
import com.alanturing.society.ui.theme.TextoClaro
import com.alanturing.society.ui.theme.TextoParrafo
import com.alanturing.society.ui.theme.Tinta

@Composable
fun BienvenidaScreen(
    onCrearCuenta: () -> Unit,
    onYaTengoCuenta: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize().background(Fondo)) {
        // cw = 1 % del ancho, así la portada escala igual en cualquier móvil
        val cw = maxWidth / 100
        val alturaPortada = (maxHeight - 285.dp).coerceIn(cw * 101, cw * 125)

        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Portada(altura = alturaPortada, cw = cw)

            Column(
                modifier = Modifier
                    .padding(start = 24.dp, end = 24.dp, top = 15.dp, bottom = 16.dp)
                    .navigationBarsPadding()
            ) {
                Text(
                    text = buildAnnotatedString {
                        append("Ideas que\nllenan ")
                        withStyle(SpanStyle(color = Limon)) { append("tu local.") }
                    },
                    style = TextStyle(
                        fontFamily = DynaPuff,
                        fontWeight = FontWeight(550),
                        fontSize = (cw * 10.4f).coerceIn(34.dp, 47.dp).value.sp,
                        lineHeight = 1.04.em,
                        letterSpacing = (-0.02).em,
                        color = TextoClaro
                    )
                )
                Text(
                    text = "De tus fotos a una campaña para tu restaurante, con ayuda de la IA.",
                    modifier = Modifier.padding(top = 12.dp, bottom = 21.dp).widthIn(max = 306.dp),
                    style = TextoParrafo
                )
                BotonPrincipal(texto = "Crear mi cuenta", onClick = onCrearCuenta, fondo = Limon, contenido = Tinta)
                BotonTexto(
                    texto = "Ya tengo cuenta",
                    onClick = onYaTengoCuenta,
                    color = TextoClaro,
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                )
            }
        }
    }
}

// Ilustración de arriba con el logo. Su borde de abajo es oscuro y deja un hueco para que asome la zapatilla
@Composable
private fun Portada(altura: Dp, cw: Dp) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(altura)
            .background(Hielo)
            .clipToBounds()
    ) {
        Image(
            painter = painterResource(R.drawable.escena_bienvenida),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.BottomCenter,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(cw * 125)
        )
        MarcaSociety(
            tamano = cw * 9.6f,
            color = Tinta,
            modifier = Modifier
                .statusBarsPadding()
                .padding(start = cw * 6, top = cw * 5.2f)
        )
        Canvas(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(cw * 21.667f)
        ) {
            // Borde dibujado sobre 600 x 130 y escalado al hueco
            val x = size.width / 600f
            val y = size.height / 130f
            val borde = Path().apply {
                moveTo(0f, 49 * y)
                quadraticTo(0f, 14 * y, 38 * x, 14 * y)
                lineTo(113 * x, 14 * y)
                quadraticTo(125 * x, 16 * y, 132 * x, 28 * y)
                quadraticTo(147 * x, 48 * y, 202 * x, 53 * y)
                quadraticTo(216 * x, 55 * y, 217 * x, 42 * y)
                lineTo(221 * x, 18 * y)
                quadraticTo(222 * x, 14 * y, 231 * x, 14 * y)
                lineTo(562 * x, 14 * y)
                quadraticTo(600 * x, 14 * y, 600 * x, 49 * y)
                lineTo(600 * x, 130 * y)
                lineTo(0f, 130 * y)
                close()
            }
            drawPath(borde, Fondo)
        }
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun BienvenidaScreenPreview() {
    SocietyTheme {
        BienvenidaScreen(onCrearCuenta = {}, onYaTengoCuenta = {})
    }
}
