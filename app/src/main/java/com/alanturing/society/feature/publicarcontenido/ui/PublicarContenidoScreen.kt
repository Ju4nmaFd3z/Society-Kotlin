package com.alanturing.society.feature.publicarcontenido.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.*
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.alanturing.society.R
import com.alanturing.society.feature.contenidocreado.model.PiezaGenerada
import com.alanturing.society.feature.contenidocreado.ui.todasGeneradas
import com.alanturing.society.feature.crearcontenidograph.model.Formato
import com.alanturing.society.ui.component.*
import com.alanturing.society.ui.theme.*

/** Solo vista previa. El texto y los hashtags se quedan en esta pantalla. */
@Composable
fun PublicarContenidoScreen(
    pieza: PiezaGenerada?,
    onVolver: () -> Unit,
    onSalir: () -> Unit,
    modifier: Modifier = Modifier
) {
    var descripcion by rememberSaveable(pieza?.id) { mutableStateOf("") }
    var etiquetas by rememberSaveable(pieza?.id) { mutableStateOf("") }
    var simulada by rememberSaveable(pieza?.id) { mutableStateOf(false) }
    PantallaSociety(
        stringResource(R.string.publicacion_titulo), R.drawable.escena_visto, onVolver, modifier,
        pie = {
            if (pieza?.todasGeneradas() == true && !simulada) {
                BotonPrincipal(stringResource(R.string.publicacion_simular), { simulada = true },
                    fondo = Limon, contenido = Tinta)
            }
            BotonTexto(stringResource(if (simulada) R.string.contenido_volver else R.string.contenido_seguir_luego), onSalir)
        }
    ) {
        if (pieza == null || !pieza.todasGeneradas()) {
            Aviso(stringResource(R.string.contenido_espera_pieza), accion = stringResource(R.string.publicacion_volver),
                onAccion = onVolver)
        } else {
            val formato = stringResource(if (pieza.formato == Formato.HISTORIA) R.string.crear_historia else R.string.crear_carrusel)
            val cantidad = pieza.diapositivas.size
            Row(
                Modifier.fillMaxWidth().background(Crema, RoundedCornerShape(20.dp)).padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(pieza.diapositivas.first().imagenUrl, null, Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop)
                Column {
                    Text(stringResource(R.string.publicacion_resumen), style = TituloSeccion, color = Tinta)
                    Text(stringResource(if (cantidad == 1) R.string.publicacion_foto else R.string.publicacion_fotos,
                        formato, cantidad), style = MaterialTheme.typography.bodyMedium, color = Tinta)
                }
            }
            Campo(descripcion, { descripcion = it }, stringResource(R.string.publicacion_descripcion), !simulada, lineas = 2)
            Campo(etiquetas, { etiquetas = it }, stringResource(R.string.publicacion_etiquetas), !simulada, lineas = 2)
        }
        Aviso(stringResource(if (simulada) R.string.publicacion_simulada else R.string.publicacion_aviso))
    }
}
