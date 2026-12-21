package com.alanturing.society.feature.analisis.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alanturing.society.R
import com.alanturing.society.feature.analisis.model.EstadoPaso
import com.alanturing.society.feature.analisis.model.FuentePaso
import com.alanturing.society.feature.analisis.model.PasoAnalisis
import com.alanturing.society.feature.analisis.ui.component.CancelarAnalisisDialog
import com.alanturing.society.core.ui.component.BotonCristal
import com.alanturing.society.core.ui.component.PantallaAlta
import com.alanturing.society.core.ui.theme.Alerta
import com.alanturing.society.core.ui.theme.AzulInterfaz
import com.alanturing.society.core.ui.theme.Nunito
import com.alanturing.society.core.ui.theme.TextoSecundario
import com.alanturing.society.core.ui.theme.TextoTerciario
import com.alanturing.society.core.ui.theme.TintaInterfaz

// Los cinco pasos del análisis: el «5» de «3 de 5»
private val TOTAL_PASOS = FuentePaso.entries.size

// Las tarjetas blancas de dentro de la hoja (progreso y pasos), como en el Figma
private val formaTarjeta = RoundedCornerShape(20.dp)

private fun Modifier.tarjetaBlanca(): Modifier = this
    .fillMaxWidth()
    .clip(formaTarjeta)
    .background(Color.White.copy(alpha = 0.85f))
    .border(1.dp, Color.White, formaTarjeta)

/**
 * Pantalla 03 · Análisis («Estudiando tu local»), según el Figma: el esquema del alta con la
 * mascota del portátil y, en la hoja, la tarjeta «3 de 5» con el tiempo restante, la lista de
 * los cinco pasos con su estado a la derecha y el aviso de no salir. Si falla, ofrece reintentar
 * o seguir a mano. «Atrás» abre el modal M03.
 */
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
    PantallaAlta(
        titulo = stringResource(R.string.analisis_titulo),
        tituloAzul = stringResource(R.string.alta_tu_local),
        mascota = R.drawable.mascota_portatil,
        // En la pantalla de error no hay «Atrás»: se elige con sus dos botones
        onVolver = if (estado.pantalla is PantallaAnalisis.Error) null else onAtras,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val nombre = estado.nombreLocal ?: stringResource(R.string.alta_tu_local)
            Text(
                text = stringResource(R.string.analisis_texto, nombre),
                style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Medium, fontSize = 15.sp, lineHeight = 22.sp, color = TextoSecundario)
            )

            when (val pantalla = estado.pantalla) {
                PantallaAnalisis.Cargando -> Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AzulInterfaz)
                }
                is PantallaAnalisis.EnCurso -> {
                    TarjetaProgreso(pantalla)
                    ListaPasos(pantalla.pasos)
                    // D-19: no hay «Avisarme cuando termine», así que se pide no salir
                    Text(
                        text = stringResource(R.string.analisis_no_salgas),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TextoTerciario)
                    )
                }
                is PantallaAnalisis.Error -> PanelError(
                    motivo = pantalla.motivo,
                    ocupado = estado.ocupado,
                    errorConexion = estado.errorConexion,
                    onReintentar = onReintentar,
                    onSeguirAMano = onSeguirAMano
                )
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

// «3 de 5», el tiempo restante a la derecha y la barra debajo
@Composable
private fun TarjetaProgreso(pantalla: PantallaAnalisis.EnCurso) {
    Column(
        modifier = Modifier.tarjetaBlanca().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.analisis_progreso, pantalla.terminados, TOTAL_PASOS),
                modifier = Modifier.weight(1f),
                style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 24.sp, color = TintaInterfaz)
            )
            Text(
                text = textoTiempo(pantalla.minutosRestantes),
                style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TextoTerciario)
            )
        }
        LinearProgressIndicator(
            progress = { pantalla.terminados / TOTAL_PASOS.toFloat() },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
            color = AzulInterfaz,
            trackColor = AzulInterfaz.copy(alpha = 0.12f)
        )
    }
}

@Composable
private fun textoTiempo(minutos: Int?): String = when (minutos) {
    null -> "" // la API todavía no lo sabe: mejor no decir nada
    0 -> stringResource(R.string.analisis_casi_listo)
    else -> pluralStringResource(R.plurals.analisis_quedan, minutos, minutos)
}

// Los cinco pasos en una tarjeta, separados por una línea fina
@Composable
private fun ListaPasos(pasos: List<PasoAnalisis>) {
    Column(modifier = Modifier.tarjetaBlanca().padding(horizontal = 14.dp)) {
        pasos.forEachIndexed { i, paso ->
            if (i > 0) HorizontalDivider(color = TintaInterfaz.copy(alpha = 0.07f))
            FilaPaso(paso)
        }
    }
}

// Un paso: icono de estado, nombre y detalle, y a la derecha el estado en texto
@Composable
private fun FilaPaso(paso: PasoAnalisis) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IconoPaso(paso.estado)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(nombreDeFuente(paso.fuente)),
                style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = TintaInterfaz)
            )
            // El detalle que manda la API o, si aún no hay, qué se mira en ese paso
            Text(
                text = paso.detalle ?: stringResource(descripcionDeFuente(paso.fuente)),
                style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Medium, fontSize = 12.5.sp, color = TextoTerciario)
            )
        }
        Text(
            text = stringResource(nombreDeEstado(paso.estado)),
            style = TextStyle(
                fontFamily = Nunito,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                color = when (paso.estado) {
                    EstadoPaso.EN_CURSO -> AzulInterfaz
                    EstadoPaso.ERROR -> Alerta
                    else -> TextoSecundario
                }
            )
        )
    }
}

// El círculo de la izquierda: azul con ✓ si está hecho, gris con – si se omite, aro azul si va ahora...
@Composable
private fun IconoPaso(estado: EstadoPaso) {
    val base = Modifier.size(26.dp)
    when (estado) {
        EstadoPaso.HECHO -> Box(base.background(AzulInterfaz, CircleShape), contentAlignment = Alignment.Center) {
            Text("✓", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
        EstadoPaso.OMITIDO -> Box(base.background(TintaInterfaz.copy(alpha = 0.12f), CircleShape), contentAlignment = Alignment.Center) {
            Text("–", color = TextoSecundario, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
        EstadoPaso.EN_CURSO -> Box(base.border(2.dp, AzulInterfaz, CircleShape), contentAlignment = Alignment.Center) {
            Box(Modifier.size(10.dp).background(AzulInterfaz, CircleShape))
        }
        EstadoPaso.ERROR -> Box(base.background(Alerta, CircleShape), contentAlignment = Alignment.Center) {
            Text("!", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
        EstadoPaso.PENDIENTE -> Box(base.border(1.5.dp, TintaInterfaz.copy(alpha = 0.25f), CircleShape))
    }
}

// «No hemos podido terminar el análisis», el motivo y las dos salidas
@Composable
private fun PanelError(
    motivo: MotivoError,
    ocupado: Boolean,
    errorConexion: Boolean,
    onReintentar: () -> Unit,
    onSeguirAMano: () -> Unit
) {
    Column(
        modifier = Modifier.tarjetaBlanca().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(R.string.analisis_error_titulo),
            style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 17.sp, color = TintaInterfaz)
        )
        Text(
            text = stringResource(
                when (motivo) {
                    MotivoError.ANALISIS_FALLIDO -> R.string.analisis_error_fallido
                    MotivoError.TIEMPO_AGOTADO -> R.string.analisis_error_tiempo
                    MotivoError.NO_ENCONTRADO -> R.string.analisis_error_no_encontrado
                }
            ),
            style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Medium, fontSize = 14.sp, color = TextoSecundario)
        )
        if (errorConexion) {
            Text(
                text = stringResource(R.string.analisis_error_conexion),
                style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = Alerta)
            )
        }
        BotonCristal(
            texto = stringResource(R.string.analisis_reintentar),
            onClick = onReintentar,
            enabled = !ocupado,
            modifier = Modifier.fillMaxWidth()
        )
        TextButton(onClick = onSeguirAMano, enabled = !ocupado, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.analisis_seguir_a_mano),
                style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = TextoTerciario)
            )
        }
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
