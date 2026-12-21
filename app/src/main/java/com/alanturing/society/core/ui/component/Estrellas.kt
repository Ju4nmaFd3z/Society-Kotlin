package com.alanturing.society.core.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.alanturing.society.R
import com.alanturing.society.core.ui.theme.AmarilloInterfaz
import com.alanturing.society.core.ui.theme.TintaInterfaz

/**
 * Cinco estrellas: llenas hasta la nota redondeada y el resto en gris claro.
 * La usan 04 · Así te ve internet y 05 · Home.
 *
 * @param valoracion la nota de Google, de 0 a 5
 */
@Composable
fun Estrellas(valoracion: Double) {
    val llenas = Math.round(valoracion).toInt()
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        for (i in 1..5) {
            Icon(
                painter = painterResource(R.drawable.ic_estrella),
                contentDescription = null,
                tint = if (i <= llenas) AmarilloInterfaz else TintaInterfaz.copy(alpha = 0.15f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
