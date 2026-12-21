package com.alanturing.society.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alanturing.society.R
import com.alanturing.society.ui.theme.Capa
import com.alanturing.society.ui.theme.Limon
import com.alanturing.society.ui.theme.Nunito
import com.alanturing.society.ui.theme.TextoClaro

/**
 * Recuadro con un icono de alerta y un mensaje, para errores y avisos.
 * Si se pasa [accion], muestra a la derecha un botón de texto (por ejemplo «Reintentar»).
 */
@Composable
fun Aviso(
    texto: String,
    modifier: Modifier = Modifier,
    accion: String? = null,
    onAccion: () -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .background(Capa, RoundedCornerShape(16.dp))
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(painterResource(R.drawable.ic_aviso), contentDescription = null, tint = Limon, modifier = Modifier.size(22.dp))
        Text(
            text = texto,
            modifier = Modifier.weight(1f),
            style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight(750), fontSize = 14.sp, color = TextoClaro)
        )
        if (accion != null) {
            BotonTexto(texto = accion, onClick = onAccion, tamano = 14.sp, margenLateral = 0.dp)
        }
    }
}
