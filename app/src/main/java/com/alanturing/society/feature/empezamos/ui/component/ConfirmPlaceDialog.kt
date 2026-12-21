package com.alanturing.society.feature.empezamos.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.alanturing.society.R
import com.alanturing.society.feature.empezamos.ui.ConfirmError
import com.alanturing.society.feature.empezamos.ui.ConfirmPlaceState
import com.alanturing.society.ui.component.Aviso
import com.alanturing.society.ui.component.BotonPrincipal
import com.alanturing.society.ui.component.BotonTexto
import com.alanturing.society.ui.component.Casilla
import com.alanturing.society.ui.component.EstadoOcupado
import com.alanturing.society.ui.theme.Capa
import com.alanturing.society.ui.theme.Nunito
import com.alanturing.society.ui.theme.Superficie
import com.alanturing.society.ui.theme.TextoClaro
import com.alanturing.society.ui.theme.TextoParrafo

/**
 * Modal M02 «¿Es tu local?», sube desde abajo. La casilla de gestor es obligatoria:
 * sin marcarla no se puede confirmar (la API rechaza declaraGestor = false).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmPlaceDialog(
    estado: ConfirmPlaceState,
    photoUrl: String?,
    onConfirmar: () -> Unit,
    onCerrar: () -> Unit
) {
    // Guardada en la pantalla: al girar el móvil no se desmarca
    var esGestor by rememberSaveable(estado.local.id) { mutableStateOf(false) }

    // Mientras se guarda, el modal no se puede cerrar deslizando
    val guardando by rememberUpdatedState(estado.saving)
    val hoja = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { it != SheetValue.Hidden || !guardando }
    )

    ModalBottomSheet(
        onDismissRequest = onCerrar,
        sheetState = hoja,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = Superficie,
        scrimColor = Color(0xC2000000),
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 28.dp, bottom = 20.dp)
                .navigationBarsPadding()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.m02_titulo),
                    modifier = Modifier.weight(1f),
                    style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight(800), fontSize = 24.sp, color = TextoClaro)
                )
                Image(
                    painter = painterResource(R.drawable.escena_selfie),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alignment = BiasAlignment(0.44f, -0.1f), // que se vea la cara de la mascota
                    modifier = Modifier.size(48.dp).clip(CircleShape)
                )
            }

            if (estado.local.hasPhotos) {
                AsyncImage(
                    model = photoUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .padding(top = 16.dp)
                        .fillMaxWidth()
                        .height(152.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Capa)
                )
            }

            Text(
                text = estado.local.name,
                modifier = Modifier.padding(top = 12.dp),
                style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight(800), fontSize = 18.sp, color = TextoClaro)
            )
            Text(
                text = stringResource(R.string.m02_texto),
                modifier = Modifier.padding(top = 4.dp),
                style = TextoParrafo
            )

            Casilla(
                texto = stringResource(R.string.m02_gestor),
                marcada = esGestor,
                onCambio = { esGestor = it },
                enabled = !estado.saving,
                modifier = Modifier.padding(top = 8.dp)
            )

            estado.error?.let { error ->
                Aviso(
                    texto = stringResource(
                        when (error) {
                            ConfirmError.DUPLICATE -> R.string.m02_error_duplicado
                            ConfirmError.CONNECTION -> R.string.m02_error_conexion
                        }
                    ),
                    modifier = Modifier.padding(top = 14.dp)
                )
            }

            if (estado.saving) {
                EstadoOcupado(texto = stringResource(R.string.m02_guardando), modifier = Modifier.padding(top = 18.dp))
            } else {
                BotonPrincipal(
                    texto = stringResource(R.string.m02_confirmar),
                    onClick = onConfirmar,
                    conFlecha = false,
                    enabled = esGestor,
                    modifier = Modifier.padding(top = 18.dp)
                )
            }
            BotonTexto(
                texto = stringResource(R.string.m02_cancelar),
                onClick = onCerrar,
                enabled = !estado.saving,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
