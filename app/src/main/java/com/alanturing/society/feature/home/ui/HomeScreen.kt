package com.alanturing.society.feature.home.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.alanturing.society.R
import com.alanturing.society.feature.asiteveinternet.model.ResumenGoogle
import com.alanturing.society.feature.home.data.remote.estilosFicticios
import com.alanturing.society.feature.home.data.remote.oportunidadesFicticias
import com.alanturing.society.feature.home.data.remote.piezasFicticias
import com.alanturing.society.feature.home.model.EstadoPieza
import com.alanturing.society.feature.home.model.Estilo
import com.alanturing.society.feature.home.model.FormatoPieza
import com.alanturing.society.feature.home.model.PiezaReciente
import com.alanturing.society.feature.home.ui.component.BarraInferiorHome
import com.alanturing.society.feature.home.ui.component.EsqueletoHome
import com.alanturing.society.feature.home.ui.component.IconosHome
import com.alanturing.society.feature.home.ui.component.TarjetaOportunidad
import com.alanturing.society.ui.component.BotonCristal
import com.alanturing.society.ui.component.Estrellas
import com.alanturing.society.ui.component.TarjetaCristal
import com.alanturing.society.ui.theme.AzulInterfaz
import com.alanturing.society.ui.theme.Blanco
import com.alanturing.society.ui.theme.DynaPuff
import com.alanturing.society.ui.theme.Nunito
import com.alanturing.society.ui.theme.PapelInterfaz
import com.alanturing.society.ui.theme.Piedra
import com.alanturing.society.ui.theme.TextoSecundario
import com.alanturing.society.ui.theme.TextoTerciario
import com.alanturing.society.ui.theme.TintaInterfaz
import java.time.format.DateTimeFormatter
import java.util.Locale

private val espanol = Locale.forLanguageTag("es-ES")

// «4 dic»
private val formatoFecha = DateTimeFormatter.ofPattern("d MMM", espanol)

// Estilos de texto que se repiten en la Home
private val estiloSeccion = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 12.sp, letterSpacing = 1.sp, color = TextoTerciario)
private val estiloTexto = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, color = TextoSecundario)
private val estiloAviso = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 18.sp, color = TextoTerciario)

/**
 * Pantalla 05 · Home: el local con su valoración de Google, sus oportunidades con la etiqueta
 * de confianza, «Crea algo nuevo», los estilos que funcionan y las piezas recientes.
 * Abajo, la barra con Inicio, Calendario, +, Estadísticas (próximamente) y Perfil.
 */
@Composable
fun HomeScreen(
    estado: HomeUiState,
    onReintentar: () -> Unit,
    onCrearContenido: () -> Unit,
    onOportunidad: (String) -> Unit,
    onPieza: (String) -> Unit,
    favoritas: Set<String>,                // ids de las piezas marcadas
    onFavorita: (PiezaReciente) -> Unit,
    onCampanaMedida: () -> Unit,
    onCalendario: () -> Unit,
    onPerfil: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Scaffold aparta el contenido de la barra de estado y de la barra inferior
    Scaffold(
        modifier = modifier,
        containerColor = PapelInterfaz,
        bottomBar = { BarraInferiorHome(onCalendario = onCalendario, onCrearContenido = onCrearContenido, onPerfil = onPerfil) }
    ) { relleno ->
        when (estado) {
            HomeUiState.Cargando -> EsqueletoHome(Modifier.padding(relleno))
            HomeUiState.Error -> PanelError(onReintentar, Modifier.padding(relleno))
            is HomeUiState.ConDatos -> ContenidoHome(
                estado = estado,
                onCrearContenido = onCrearContenido,
                onOportunidad = onOportunidad,
                onPieza = onPieza,
                favoritas = favoritas,
                onFavorita = onFavorita,
                onCampanaMedida = onCampanaMedida,
                modifier = Modifier.padding(relleno)
            )
        }
    }
}

@Composable
private fun ContenidoHome(
    estado: HomeUiState.ConDatos,
    onCrearContenido: () -> Unit,
    onOportunidad: (String) -> Unit,
    onPieza: (String) -> Unit,
    favoritas: Set<String>,
    onFavorita: (PiezaReciente) -> Unit,
    onCampanaMedida: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { CabeceraHome(estado.nombreLocal, estado.resumen) }

        item { TituloSeccion(R.string.home_oportunidades) }
        if (estado.oportunidades.isEmpty()) {
            item { TarjetaPrimeraPieza(onCrearContenido) }
        } else {
            items(estado.oportunidades, key = { it.id }) { oportunidad ->
                TarjetaOportunidad(oportunidad, onClick = onOportunidad)
            }
        }

        item { TituloSeccion(R.string.home_crea_algo_nuevo) }
        item { CreaAlgoNuevo(onCrearContenido, onCampanaMedida) }

        // Sin catálogo, el bloque no se enseña
        if (estado.estilos.isNotEmpty()) {
            item { TituloSeccion(R.string.home_estilos) }
            item { FilaEstilos(estado.estilos) }
        }

        item { TituloSeccion(R.string.home_piezas_recientes) }
        item { FilaPiezasRecientes(estado.piezasRecientes, favoritas, onPieza, onFavorita) }
    }
}

// El nombre del local y, si Google tiene datos, la nota, las estrellas y las reseñas
@Composable
private fun CabeceraHome(nombreLocal: String?, resumen: ResumenGoogle?) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = nombreLocal ?: stringResource(R.string.home_tu_local),
                style = TextStyle(fontFamily = DynaPuff, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 32.sp, color = TintaInterfaz)
            )
            if (resumen != null) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // 4.8 → «4,8», como se escribe en español
                    Text(
                        text = String.format(espanol, "%.1f", resumen.valoracion),
                        style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 16.sp, color = TintaInterfaz)
                    )
                    Estrellas(resumen.valoracion)
                    Text(
                        text = pluralStringResource(R.plurals.home_resenas, resumen.numResenas, resumen.numResenas),
                        style = estiloAviso
                    )
                }
            }
        }
        // 10 · Notificaciones queda fuera del MVP: la campana se ve, pero no hace nada
        IconButton(onClick = {}, enabled = false) {
            Icon(IconosHome.Campana, contentDescription = stringResource(R.string.home_notificaciones))
        }
    }
}

@Composable
private fun TituloSeccion(@StringRes texto: Int) {
    Text(
        text = stringResource(texto).uppercase(),
        style = estiloSeccion,
        modifier = Modifier.padding(top = 12.dp)
    )
}

// Sin oportunidades todavía: se invita a crear la primera pieza
@Composable
private fun TarjetaPrimeraPieza(onCrearContenido: () -> Unit) {
    TarjetaCristal(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.home_primera_pieza_titulo),
            style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = TintaInterfaz)
        )
        Text(text = stringResource(R.string.home_primera_pieza_texto), style = estiloTexto)
        BotonCristal(
            texto = stringResource(R.string.home_primera_pieza_boton),
            onClick = onCrearContenido,
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
        )
    }
}

@Composable
private fun CreaAlgoNuevo(onCrearContenido: () -> Unit, onCampanaMedida: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        BotonCristal(
            texto = stringResource(R.string.home_crear_contenido),
            onClick = onCrearContenido,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedButton(onClick = onCampanaMedida, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.home_campana_medida),
                style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = AzulInterfaz)
            )
        }
    }
}

@Composable
private fun FilaEstilos(estilos: List<Estilo>) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(estilos, key = { it.id }) { estilo ->
            Column(modifier = Modifier.width(130.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                // Mientras llega la imagen se ve el fondo, así la fila no da saltos
                AsyncImage(
                    model = estilo.imagenUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(width = 130.dp, height = 160.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Piedra)
                )
                Text(text = estilo.titulo, style = estiloAviso, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun FilaPiezasRecientes(
    piezas: List<PiezaReciente>,
    favoritas: Set<String>,
    onPieza: (String) -> Unit,
    onFavorita: (PiezaReciente) -> Unit
) {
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
                Box {
                    MiniaturaPieza(pieza.miniaturaUrl)
                    // Botón propio encima de la miniatura: tocar el corazón no abre la pieza
                    BotonFavorita(
                        esFavorita = pieza.id in favoritas,
                        onClick = { onFavorita(pieza) },
                        modifier = Modifier.align(Alignment.TopEnd).padding(4.dp)
                    )
                }
                Text(
                    text = stringResource(nombreDeFormato(pieza.formato)),
                    style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = TintaInterfaz)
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
        .background(Piedra)
    if (miniaturaUrl != null) {
        AsyncImage(model = miniaturaUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = cuadro)
    } else {
        Box(modifier = cuadro)
    }
}

@Composable
private fun BotonFavorita(esFavorita: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(32.dp)
            .background(Blanco.copy(alpha = 0.85f), CircleShape)
    ) {
        Icon(
            imageVector = if (esFavorita) IconosHome.CorazonRelleno else IconosHome.Corazon,
            contentDescription = stringResource(if (esFavorita) R.string.home_quitar_favorita else R.string.home_marcar_favorita),
            tint = if (esFavorita) AzulInterfaz else TintaInterfaz,
            modifier = Modifier.size(18.dp)
        )
    }
}

// No se ha podido saber qué local es o traer sus oportunidades: el motivo y «Reintentar»
@Composable
private fun PanelError(onReintentar: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
        TarjetaCristal(modifier = Modifier.fillMaxWidth()) {
            Text(text = stringResource(R.string.home_error), style = estiloTexto)
            BotonCristal(
                texto = stringResource(R.string.home_reintentar),
                onClick = onReintentar,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
            )
        }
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
        favoritas = setOf(piezasFicticias.first().id), onFavorita = {},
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
