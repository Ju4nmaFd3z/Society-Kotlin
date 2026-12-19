package com.alanturing.society.feature.favoritos.ui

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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.alanturing.society.R
import com.alanturing.society.feature.home.data.remote.piezasFicticias
import com.alanturing.society.feature.home.model.EstadoPieza
import com.alanturing.society.feature.home.model.FormatoPieza
import com.alanturing.society.feature.home.model.PiezaReciente
import com.alanturing.society.feature.home.ui.component.IconosHome
import com.alanturing.society.ui.component.BotonVolver
import com.alanturing.society.ui.theme.AzulInterfaz
import com.alanturing.society.ui.theme.DynaPuff
import com.alanturing.society.ui.theme.Nunito
import com.alanturing.society.ui.theme.PapelInterfaz
import com.alanturing.society.ui.theme.Piedra
import com.alanturing.society.ui.theme.TextoTerciario
import com.alanturing.society.ui.theme.TintaInterfaz
import java.time.format.DateTimeFormatter
import java.util.Locale

// «4 dic», igual que en la Home
private val formatoFecha = DateTimeFormatter.ofPattern("d MMM", Locale.forLanguageTag("es-ES"))

private val estiloAviso = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 18.sp, color = TextoTerciario)

/**
 * Favoritas (SOCIETY-167): las piezas marcadas con el corazón en la Home, guardadas en Room.
 * Se ven sin conexión; la miniatura solo si Coil la tiene en caché. Al tocar una se abre 09.
 */
@Composable
fun FavoritosScreen(
    estado: FavoritosUiState,
    onPieza: (String) -> Unit,
    onQuitar: (String) -> Unit,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PapelInterfaz)
            .systemBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BotonVolver(onClick = onVolver)
            Text(
                text = stringResource(R.string.favoritos_titulo),
                style = TextStyle(fontFamily = DynaPuff, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 32.sp, color = TintaInterfaz)
            )
        }
        when (estado) {
            // La primera consulta a Room tarda milisegundos: no merece esqueleto
            FavoritosUiState.Cargando -> Unit
            FavoritosUiState.Vacia -> Text(text = stringResource(R.string.favoritos_vacia), style = estiloAviso)
            is FavoritosUiState.ConFavoritas -> ListaFavoritas(estado.piezas, onPieza, onQuitar)
        }
    }
}

@Composable
private fun ListaFavoritas(piezas: List<PiezaReciente>, onPieza: (String) -> Unit, onQuitar: (String) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items(piezas, key = { it.id }) { pieza ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onPieza(pieza.id) },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Miniatura(pieza.miniaturaUrl)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(nombreDeFormato(pieza.formato)),
                        style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = TintaInterfaz)
                    )
                    Text(
                        text = "${stringResource(nombreDeEstado(pieza.estado))} · ${pieza.fecha.format(formatoFecha)}",
                        style = estiloAviso
                    )
                }
                IconButton(onClick = { onQuitar(pieza.id) }) {
                    Icon(
                        imageVector = IconosHome.CorazonRelleno,
                        contentDescription = stringResource(R.string.home_quitar_favorita),
                        tint = AzulInterfaz
                    )
                }
            }
        }
    }
}

// Sin miniatura o sin red y sin caché, un cuadro del mismo tamaño para que la lista quede alineada
@Composable
private fun Miniatura(miniaturaUrl: String?) {
    val cuadro = Modifier
        .size(72.dp)
        .clip(RoundedCornerShape(14.dp))
        .background(Piedra)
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

@Composable
private fun PreviewFavoritos(estado: FavoritosUiState) {
    FavoritosScreen(estado = estado, onPieza = {}, onQuitar = {}, onVolver = {})
}

@Preview(showBackground = true, name = "Con favoritas", heightDp = 844, widthDp = 390)
@Composable
private fun PreviewConFavoritas() = PreviewFavoritos(FavoritosUiState.ConFavoritas(piezasFicticias))

@Preview(showBackground = true, name = "Vacía", heightDp = 844, widthDp = 390)
@Composable
private fun PreviewVacia() = PreviewFavoritos(FavoritosUiState.Vacia)
