package com.alanturing.society.feature.home.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.*
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.alanturing.society.R
import com.alanturing.society.feature.asiteveinternet.model.ResumenGoogle
import com.alanturing.society.feature.home.data.remote.*
import com.alanturing.society.feature.home.model.*
import com.alanturing.society.feature.home.ui.component.*
import com.alanturing.society.ui.component.*
import com.alanturing.society.ui.theme.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val espanol = Locale.forLanguageTag("es-ES")

// «4 dic»
private val formatoFecha = DateTimeFormatter.ofPattern("d MMM", espanol)

private val estiloAviso = TextoParrafo.copy(fontSize = 14.sp, lineHeight = 19.sp)

@Composable
fun HomeScreen(
    estado: HomeUiState,
    onReintentar: () -> Unit,
    onCrearContenido: () -> Unit,
    onOportunidad: (String) -> Unit,
    onPieza: (String) -> Unit,
    onCampanaMedida: () -> Unit,
    onCalendario: () -> Unit,
    onPerfil: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize().background(Fondo).statusBarsPadding()) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when (estado) {
                HomeUiState.Cargando -> EsqueletoHome()
                HomeUiState.Error -> Aviso(stringResource(R.string.home_error), Modifier.padding(20.dp),
                    stringResource(R.string.home_reintentar), onReintentar)
                is HomeUiState.ConDatos -> LazyColumn(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    val hoy = LocalDate.now()
                    item { CabeceraHome(estado, hoy, onPerfil) }
                    item {
                        val ideas = estado.oportunidades
                        if (ideas.isEmpty()) TarjetaOportunidad(null, onCrearContenido)
                        else {
                            val pager = rememberPagerState { ideas.size }
                            HorizontalPager(pager, pageSpacing = 12.dp) { i ->
                                val idea = ideas[i]
                                TarjetaOportunidad(idea) { onOportunidad(idea.id) }
                            }
                            Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                ideas.getOrNull(pager.currentPage)?.let { EtiquetaConfianza(it.confianza) }
                                if (ideas.size > 1) {
                                    Text(stringResource(R.string.contenido_posicion, pager.currentPage + 1, ideas.size),
                                        style = MaterialTheme.typography.labelMedium, color = TextoTenue)
                                }
                            }
                        }
                    }
                    item { Semana(hoy, estado.piezasRecientes, onCalendario) }
                    item { Text(stringResource(R.string.home_plan), style = TituloSeccion) }
                    item { Plan(estado.estilos, onCrearContenido, onCampanaMedida) }
                    if (estado.estilos.isNotEmpty()) item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(estado.estilos, key = { it.id }) { estilo ->
                                Column(Modifier.width(116.dp)) {
                                    MiniaturaPieza(estilo.imagenUrl)
                                    Text(estilo.titulo, style = MaterialTheme.typography.titleMedium)
                                }
                            }
                        }
                    }
                    item { Text(stringResource(R.string.home_piezas_recientes), style = TituloSeccion) }
                    item { FilaPiezasRecientes(estado.piezasRecientes, onPieza) }
                }
            }
        }
        BarraInferiorHome(onCalendario, onCrearContenido, onPerfil)
    }
}

@Composable
private fun CabeceraHome(estado: HomeUiState.ConDatos, hoy: LocalDate, onPerfil: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        val nombre = estado.nombreLocal ?: stringResource(R.string.home_tu_local)
        val perfil = stringResource(R.string.home_perfil)
        // Todavía no guardamos la foto del local, así que va la inicial
        Box(
            Modifier.size(48.dp).clip(CircleShape).background(Crema).clickable(onClick = onPerfil)
                .semantics { contentDescription = perfil },
            contentAlignment = Alignment.Center
        ) {
            Text(nombre.take(1).uppercase(), style = TituloSeccion, color = Tinta)
        }
        Column(Modifier.weight(1f).padding(horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(nombre, style = TituloSeccion,
                fontSize = 20.sp, textAlign = TextAlign.Center)
            val fecha = hoy.format(DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", espanol)).replaceFirstChar { it.uppercase() }
            val nota = estado.resumen?.let { String.format(espanol, " · ★ %.1f", it.valoracion) }.orEmpty()
            Text(fecha + nota, style = MaterialTheme.typography.bodyMedium, color = TextoTenue)
        }
        Icon(IconosHome.Campana, stringResource(R.string.home_notificaciones), Modifier.size(48.dp).padding(12.dp))
    }
}

@Composable
private fun Semana(hoy: LocalDate, piezas: List<PiezaReciente>, onCalendario: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onCalendario),
        horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        for (i in -2L..4L) {
            val fecha = hoy.plusDays(i)
            val actual = fecha == hoy
            val color = if (actual) Tinta else Crema
            Column(Modifier.weight(1f).clip(CircleShape).background(if (actual) Crema else Fondo)
                .border(1.dp, if (actual) Crema else CampoBorde, CircleShape).padding(vertical = 9.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                val marcado = piezas.any { it.fecha == fecha }
                Spacer(Modifier.size(5.dp).background(if (actual) Tinta else if (marcado) Limon else Fondo, CircleShape))
                Text(fecha.format(DateTimeFormatter.ofPattern("EEE", espanol)).removeSuffix(".").replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.labelMedium, color = color)
                Text(fecha.dayOfMonth.toString(), style = MaterialTheme.typography.labelLarge, color = color)
            }
        }
    }
}

@Composable
private fun Plan(estilos: List<Estilo>, crear: () -> Unit, campana: () -> Unit) {
    Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(20.dp)).background(CelesteMapa)
            .clickable(role = Role.Button, onClick = crear).padding(14.dp)) {
            Text(stringResource(R.string.home_crear_contenido).replace(" ", "\n"), style = TituloSeccion, color = Tinta)
            Text(stringResource(R.string.home_formatos), style = MaterialTheme.typography.labelMedium, color = Tinta)
            Image(painterResource(R.drawable.escena_camara), null, Modifier.fillMaxWidth().height(150.dp))
            Icon(IconosHome.Mas, null, Modifier.size(38.dp).background(Tinta, CircleShape).padding(8.dp), tint = Crema)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Crema)
                .clickable(role = Role.Button, onClick = campana).padding(14.dp)) {
                Text(stringResource(R.string.home_campana_medida), style = TituloSeccion, color = Tinta)
                Image(painterResource(R.drawable.escena_megafono), null, Modifier.fillMaxWidth().height(130.dp))
            }
            if (estilos.isNotEmpty()) Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                .background(CampoFondo).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.home_estilos), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                AsyncImage(estilos.first().imagenUrl, null, Modifier.size(32.dp).clip(CircleShape).background(Capa),
                    contentScale = ContentScale.Crop)
            }
        }
    }
}

@Composable
private fun FilaPiezasRecientes(piezas: List<PiezaReciente>, onPieza: (String) -> Unit) {
    if (piezas.isEmpty()) {
        Text(text = stringResource(R.string.home_sin_piezas), style = estiloAviso)
        return
    }
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(piezas, key = { it.id }) { pieza ->
            Column(
                modifier = Modifier
                    .width(110.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onPieza(pieza.id) },
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                MiniaturaPieza(pieza.miniaturaUrl)
                Text(
                    text = stringResource(nombreDeFormato(pieza.formato)),
                    style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = TextoClaro)
                )
                Text(
                    text = "${stringResource(nombreDeEstado(pieza.estado))} · ${pieza.fecha.format(formatoFecha)}",
                    style = estiloAviso.copy(fontSize = 12.sp)
                )
            }
        }
    }
}

// Sin miniatura, un cuadro del mismo tamaño para que las piezas queden alineadas
@Composable
private fun MiniaturaPieza(miniaturaUrl: String?) {
    val cuadro = Modifier
        .size(110.dp)
        .clip(RoundedCornerShape(16.dp))
        .background(CampoFondo)
    if (miniaturaUrl != null) {
        AsyncImage(model = miniaturaUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = cuadro)
    } else {
        Box(modifier = cuadro)
    }
}

@StringRes
private fun nombreDeFormato(formato: FormatoPieza): Int = when (formato) {
    FormatoPieza.CARRUSEL -> R.string.home_formato_carrusel
    FormatoPieza.HISTORIA -> R.string.home_formato_historia
}

@StringRes
private fun nombreDeEstado(estado: EstadoPieza): Int = when (estado) {
    EstadoPieza.BORRADOR -> R.string.home_estado_borrador
    EstadoPieza.PUBLICADA -> R.string.home_estado_publicada
}

private val homeDeEjemplo = HomeUiState.ConDatos(
    nombreLocal = "Bar El Boquerón Dorado",
    resumen = ResumenGoogle(valoracion = 4.6, numResenas = 312),
    oportunidades = oportunidadesFicticias,
    piezasRecientes = piezasFicticias,
    estilos = estilosFicticios
)

@Composable
private fun PreviewHome(estado: HomeUiState) {
    HomeScreen(
        estado = estado,
        onReintentar = {}, onCrearContenido = {}, onOportunidad = {}, onPieza = {},
        onCampanaMedida = {}, onCalendario = {}, onPerfil = {}
    )
}

@Preview(showBackground = true, name = "Con datos", heightDp = 1500, widthDp = 390)
@Composable
private fun PreviewConDatos() = PreviewHome(homeDeEjemplo)

@Preview(showBackground = true, name = "Sin oportunidades", heightDp = 1100, widthDp = 390)
@Composable
private fun PreviewSinOportunidades() =
    PreviewHome(homeDeEjemplo.copy(resumen = null, oportunidades = emptyList(), piezasRecientes = emptyList()))

@Preview(showBackground = true, name = "Cargando", heightDp = 844, widthDp = 390)
@Composable
private fun PreviewCargando() = PreviewHome(HomeUiState.Cargando)

@Preview(showBackground = true, name = "Error", heightDp = 844, widthDp = 390)
@Composable
private fun PreviewError() = PreviewHome(HomeUiState.Error)
