package com.alanturing.society.feature.analisis.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.alanturing.society.R
import com.alanturing.society.feature.analisis.model.*
import com.alanturing.society.feature.analisis.ui.component.CancelarAnalisisDialog
import com.alanturing.society.ui.component.*
import com.alanturing.society.ui.theme.*

@Composable
fun AnalisisScreen(
    estado: AnalisisUiState,
    onAtras: () -> Unit,
    onReintentar: () -> Unit,
    onSeguirAMano: () -> Unit,
    onConfirmarCancelar: () -> Unit,
    onCerrarCancelar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pantalla = estado.pantalla
    PantallaSociety(
        stringResource(R.string.analisis_titulo), R.drawable.escena_recuento,
        if (pantalla is PantallaAnalisis.Error) null else onAtras, modifier, cerrar = true
    ) {
        when (pantalla) {
            PantallaAnalisis.Cargando -> EstadoOcupado(stringResource(R.string.cargando))
            is PantallaAnalisis.EnCurso -> {
                val progreso = pantalla.terminados.toFloat() / FuentePaso.entries.size
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(estado.nombreLocal ?: stringResource(R.string.ficha_tu_local), style = TituloSeccion)
                        pantalla.minutosRestantes?.let {
                            Text(textoTiempo(it), style = MaterialTheme.typography.bodyMedium, color = TextoTenue)
                        }
                    }
                    Text(stringResource(R.string.analisis_progreso, (progreso * 100).toInt()),
                        style = MaterialTheme.typography.headlineLarge)
                }
                LinearProgressIndicator(
                    progress = { progreso }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                    color = Hielo, trackColor = Capa, gapSize = 0.dp, drawStopIndicator = {}
                )
                Column {
                    pantalla.pasos.forEachIndexed { i, paso ->
                        if (i > 0) HorizontalDivider(color = Capa)
                        FilaPaso(paso)
                    }
                }
                Text(stringResource(R.string.analisis_no_salgas), Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center, color = TextoTenue, style = MaterialTheme.typography.bodyMedium)
            }
            is PantallaAnalisis.Error -> {
                Text(stringResource(R.string.analisis_error_titulo), style = TituloSeccion)
                Text(stringResource(when (pantalla.motivo) {
                    MotivoError.ANALISIS_FALLIDO -> R.string.analisis_error_fallido
                    MotivoError.TIEMPO_AGOTADO -> R.string.analisis_error_tiempo
                    MotivoError.NO_ENCONTRADO -> R.string.analisis_error_no_encontrado
                }), style = TextoParrafo)
                if (estado.errorConexion) Aviso(stringResource(R.string.analisis_error_conexion))
                if (estado.ocupado) EstadoOcupado(stringResource(R.string.cargando))
                else BotonPrincipal(stringResource(R.string.analisis_reintentar), onReintentar)
                BotonTexto(stringResource(R.string.analisis_seguir_a_mano), onSeguirAMano, Modifier.fillMaxWidth(), enabled = !estado.ocupado)
            }
        }
    }

    if (estado.mostrarCancelar) {
        CancelarAnalisisDialog(
            cancelando = estado.cancelando,
            error = estado.errorCancelar,
            onConfirmar = onConfirmarCancelar,
            onCerrar = onCerrarCancelar
        )
    }
}

@Composable
private fun textoTiempo(minutos: Int?): String = when (minutos) {
    null -> "" // la API todavía no lo sabe: mejor no decir nada
    0 -> stringResource(R.string.analisis_casi_listo)
    else -> pluralStringResource(R.plurals.analisis_quedan, minutos, minutos)
}

@Composable
private fun FilaPaso(paso: PasoAnalisis) {
    val acento = when (paso.estado) {
        EstadoPaso.HECHO -> Hielo
        EstadoPaso.EN_CURSO -> Limon
        EstadoPaso.ERROR -> Alerta
        else -> TextoTenue
    }
    Row(Modifier.fillMaxWidth().padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(28.dp).background(CampoFondo, CircleShape), contentAlignment = Alignment.Center) {
            when (paso.estado) {
                EstadoPaso.HECHO -> Icon(painterResource(R.drawable.ic_tick), null,
                    Modifier.fillMaxSize().background(Hielo, CircleShape).padding(5.dp), tint = Tinta)
                EstadoPaso.EN_CURSO -> CircularProgressIndicator(Modifier.size(26.dp), color = acento, strokeWidth = 3.dp)
                EstadoPaso.OMITIDO -> Text("−")
                EstadoPaso.ERROR -> Icon(painterResource(R.drawable.ic_aviso), null, tint = acento)
                EstadoPaso.PENDIENTE -> Text(paso.orden.toString(), style = MaterialTheme.typography.bodyMedium)
            }
        }
        Column(Modifier.weight(1f)) {
            Text(stringResource(nombreDeFuente(paso.fuente)), style = MaterialTheme.typography.titleMedium)
            Text(paso.detalle ?: stringResource(descripcionDeFuente(paso.fuente)),
                style = MaterialTheme.typography.bodyMedium, color = TextoTenue)
        }
        Text(stringResource(nombreDeEstado(paso.estado)), color = acento, style = MaterialTheme.typography.labelMedium)
    }
}

@StringRes
private fun nombreDeFuente(fuente: FuentePaso): Int = when (fuente) {
    FuentePaso.GOOGLE_MAPS -> R.string.analisis_fuente_google_maps
    FuentePaso.WEB -> R.string.analisis_fuente_web
    FuentePaso.INSTAGRAM -> R.string.analisis_fuente_instagram
    FuentePaso.COLORES -> R.string.analisis_fuente_colores
    FuentePaso.FICHA_IA -> R.string.analisis_fuente_ficha
}

@StringRes
private fun descripcionDeFuente(fuente: FuentePaso): Int = when (fuente) {
    FuentePaso.GOOGLE_MAPS -> R.string.analisis_desc_google_maps
    FuentePaso.WEB -> R.string.analisis_desc_web
    FuentePaso.INSTAGRAM -> R.string.analisis_desc_instagram
    FuentePaso.COLORES -> R.string.analisis_desc_colores
    FuentePaso.FICHA_IA -> R.string.analisis_desc_ficha
}

@StringRes
private fun nombreDeEstado(estado: EstadoPaso): Int = when (estado) {
    EstadoPaso.PENDIENTE -> R.string.analisis_paso_pendiente
    EstadoPaso.EN_CURSO -> R.string.analisis_paso_en_curso
    EstadoPaso.HECHO -> R.string.analisis_paso_hecho
    EstadoPaso.OMITIDO -> R.string.analisis_paso_omitido
    EstadoPaso.ERROR -> R.string.analisis_paso_error
}

@Preview(showBackground = true, name = "En curso", heightDp = 844, widthDp = 390)
@Composable
private fun PreviewEnCurso() {
    AnalisisScreen(
        estado = AnalisisUiState(
            nombreLocal = "Bar El Boquerón Dorado",
            pantalla = PantallaAnalisis.EnCurso(
                pasos = listOf(
                    PasoAnalisis(1, FuentePaso.GOOGLE_MAPS, EstadoPaso.HECHO, "695 reseñas leídas"),
                    PasoAnalisis(2, FuentePaso.WEB, EstadoPaso.HECHO, "Carta y redes encontradas"),
                    PasoAnalisis(3, FuentePaso.INSTAGRAM, EstadoPaso.OMITIDO, null),
                    PasoAnalisis(4, FuentePaso.COLORES, EstadoPaso.EN_CURSO, null),
                    PasoAnalisis(5, FuentePaso.FICHA_IA, EstadoPaso.PENDIENTE, null)
                ),
                terminados = 3,
                minutosRestantes = 2
            )
        ),
        onAtras = {}, onReintentar = {}, onSeguirAMano = {}, onConfirmarCancelar = {}, onCerrarCancelar = {}
    )
}

@Preview(showBackground = true, name = "Error", heightDp = 844, widthDp = 390)
@Composable
private fun PreviewError() {
    AnalisisScreen(
        estado = AnalisisUiState(
            nombreLocal = "Bar El Boquerón Dorado",
            pantalla = PantallaAnalisis.Error(MotivoError.ANALISIS_FALLIDO)
        ),
        onAtras = {}, onReintentar = {}, onSeguirAMano = {}, onConfirmarCancelar = {}, onCerrarCancelar = {}
    )
}
