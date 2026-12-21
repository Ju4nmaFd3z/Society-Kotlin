package com.alanturing.society.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.*
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.alanturing.society.R
import com.alanturing.society.ui.theme.*

/** La ilustración se desplaza junto con el formulario. La acción queda sobre el teclado. */
@Composable
fun PantallaSociety(
    titulo: String,
    @DrawableRes escena: Int,
    onVolver: (() -> Unit)?,
    modifier: Modifier = Modifier,
    cerrar: Boolean = false,
    pasos: (@Composable () -> Unit)? = null,
    pie: (@Composable ColumnScope.() -> Unit)? = null,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Column(modifier.fillMaxSize().background(Fondo).safeDrawingPadding().imePadding()) {
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
            if (pasos != null) {
                Row(
                    Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (onVolver != null) BotonRedondo(
                        R.drawable.ic_atras, stringResource(R.string.empezamos_volver), onVolver, CampoFondo
                    )
                    pasos()
                }
            }
            BoxWithConstraints(
                Modifier.fillMaxWidth()
                    .padding(horizontal = if (pasos != null) 20.dp else 0.dp)
                    .clip(if (pasos == null) RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp) else RoundedCornerShape(22.dp))
                    .background(CelesteMapa)
            ) {
                val ancho = maxWidth
                Image(painterResource(escena), null, Modifier.matchParentSize(), contentScale = ContentScale.Crop)
                Column(
                    Modifier.fillMaxWidth().heightIn(min = maxWidth * 9 / 16)
                        .padding(start = if (pasos == null) 20.dp else 16.dp, top = 14.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    if (pasos == null && onVolver != null) {
                        BotonRedondo(
                            if (cerrar) R.drawable.ic_cerrar else R.drawable.ic_atras,
                            stringResource(if (cerrar) R.string.fotos_cerrar else R.string.empezamos_volver),
                            onVolver, Tinta
                        )
                    }
                    Text(
                        titulo, Modifier.semantics { heading() }.padding(vertical = 12.dp),
                        style = MaterialTheme.typography.displaySmall,
                        fontSize = (ancho.value * 0.079f).coerceIn(23f, 32f).sp,
                        lineHeight = 1.04.em, letterSpacing = (-0.045).em, color = Tinta
                    )
                    if (pasos == null && onVolver != null) Spacer(Modifier.height(32.dp))
                }
            }
            Column(
                Modifier.fillMaxWidth().padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                content = contenido
            )
        }
        if (pie != null) Column(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            content = pie
        )
    }
}
