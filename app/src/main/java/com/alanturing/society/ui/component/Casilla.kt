package com.alanturing.society.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alanturing.society.R
import com.alanturing.society.ui.theme.Celeste
import com.alanturing.society.ui.theme.Nunito
import com.alanturing.society.ui.theme.TextoClaro
import com.alanturing.society.ui.theme.Tinta

/** Casilla para marcar con su texto al lado. Toda la fila se puede pulsar. */
@Composable
fun Casilla(
    texto: String,
    marcada: Boolean,
    onCambio: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val forma = RoundedCornerShape(3.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .toggleable(value = marcada, enabled = enabled, role = Role.Checkbox, onValueChange = onCambio),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .background(if (marcada) Celeste else CasillaVacia, forma)
                .border(1.dp, if (marcada) Celeste else CasillaBorde, forma),
            contentAlignment = Alignment.Center
        ) {
            if (marcada) {
                Icon(painterResource(R.drawable.ic_tick), contentDescription = null, tint = Tinta, modifier = Modifier.size(17.dp))
            }
        }
        Text(
            text = texto,
            modifier = Modifier.weight(1f),
            style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight(600), fontSize = 15.sp, lineHeight = 21.sp, color = TextoClaro)
        )
    }
}

private val CasillaVacia = Color(0xFF3B3B39)
private val CasillaBorde = Color(0xFF8F8F8A)
