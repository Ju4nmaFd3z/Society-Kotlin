package com.alanturing.society.ui.component

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.em
import com.alanturing.society.R
import com.alanturing.society.ui.theme.DynaPuff

@Composable
fun MarcaSociety(tamano: Dp, color: Color, modifier: Modifier = Modifier) {
    // La marca forma parte de la ilustración y conserva sus proporciones.
    Text(
        text = stringResource(R.string.app_name),
        modifier = modifier,
        style = TextStyle(
            fontFamily = DynaPuff,
            fontWeight = FontWeight(600),
            fontSize = with(LocalDensity.current) { tamano.toSp() },
            letterSpacing = (-0.045).em,
            color = color
        )
    )
}
