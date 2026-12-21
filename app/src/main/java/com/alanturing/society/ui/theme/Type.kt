package com.alanturing.society.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.alanturing.society.R

// Las dos fuentes son variables: un solo archivo cada una sirve para cualquier grosor
@OptIn(ExperimentalTextApi::class)
private fun variable(fuente: Int, vararg grosores: Int) = FontFamily(
    grosores.map { grosor ->
        Font(fuente, FontWeight(grosor), variationSettings = FontVariation.Settings(FontVariation.weight(grosor)))
    }
)

// DynaPuff solo para títulos grandes y el logo
val DynaPuff = variable(R.font.dynapuff_variable, 520, 550, 600, 700)
val Nunito = variable(R.font.nunito_variable, 400, 500, 550, 600, 650, 700, 750, 800, 850, 900)

// Estilos que se repiten en varias pantallas
val TextoParrafo = TextStyle(fontFamily = Nunito, fontWeight = FontWeight(550), fontSize = 16.sp, lineHeight = 23.2.sp, color = TextoTenue)
val TituloSeccion = TextStyle(fontFamily = Nunito, fontWeight = FontWeight(800), fontSize = 22.sp, lineHeight = 24.2.sp, letterSpacing = (-0.99).sp, color = TextoClaro)

val Typography = Typography(
    // Título del resto de pantallas: «Busca tu local», «Analizando tu local»
    displaySmall = TextStyle(fontFamily = DynaPuff, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 34.sp),
    // Cifra grande, como el «3 de 5» del análisis
    headlineLarge = TextStyle(fontFamily = DynaPuff, fontWeight = FontWeight.Bold, fontSize = 34.sp),
    // Cifra pequeña, dentro de tarjetas
    headlineSmall = TextStyle(fontFamily = DynaPuff, fontWeight = FontWeight.Bold, fontSize = 22.sp),
    // Nombre de un local, de una ventaja o de un paso
    titleMedium = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, lineHeight = 20.sp),
    // Texto de formularios
    bodyLarge = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    // Detalles grises
    bodySmall = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
    // Texto de los botones
    labelLarge = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, lineHeight = 20.sp),
    // Chips y estado de cada paso: «Hecho», «Ahora», «Pendiente»
    labelMedium = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 12.5.sp),
    // Sobretítulo
    labelSmall = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 11.5.sp, letterSpacing = 0.06.em)
)
