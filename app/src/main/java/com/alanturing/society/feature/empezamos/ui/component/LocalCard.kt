package com.alanturing.society.feature.empezamos.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.alanturing.society.R
import com.alanturing.society.feature.empezamos.model.Local
import com.alanturing.society.feature.empezamos.model.PlacePhoto
import com.alanturing.society.ui.theme.Crema
import com.alanturing.society.ui.theme.Limon
import com.alanturing.society.ui.theme.Nunito
import com.alanturing.society.ui.theme.Superficie
import com.alanturing.society.ui.theme.Tinta

// Tarjeta de cada local: la foto a toda la tarjeta, el nombre y la calle encima, y la nota arriba a la derecha
@Composable
fun LocalCard(
    local: Local,
    photoUrl: String?, // null mientras llega o si el local no tiene fotos
    esMiLocalClick: (Local) -> Unit,
    modifier: Modifier = Modifier,
    altura: Dp = 287.dp
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = altura)
            .clip(RoundedCornerShape(26.dp))
            .background(Superficie)
    ) {
        if (local.hasPhotos) {
            // Mientras llega la URL se ve el fondo de la tarjeta, así no da saltos
            AsyncImage(
                model = photoUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
        }
        // Oscurece la parte de abajo para que el texto se lea sobre cualquier foto
        Box(modifier = Modifier.matchParentSize().background(Velo))

        local.ratingText?.let { nota ->
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp)
                    .background(Limon, CircleShape)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(painterResource(R.drawable.ic_estrella_llena), contentDescription = null, tint = Tinta, modifier = Modifier.size(16.dp))
                Text(nota, style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight(900), fontSize = 15.sp, color = Tinta))
            }
        }

        Column(modifier = Modifier.align(Alignment.BottomStart).padding(start = 20.dp, end = 20.dp, top = 66.dp, bottom = 20.dp)) {
            Text(
                text = local.name,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight(800), fontSize = 25.sp, lineHeight = 28.sp, letterSpacing = (-0.625).sp, color = Color.White)
            )
            Text(
                text = local.address,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
                style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight(550), fontSize = 14.sp, color = TextoFoto)
            )
            Row(verticalAlignment = Alignment.Bottom) {
                BotonEsMiLocal(onClick = { esMiLocalClick(local) })
                AtribucionGoogle(local = local, modifier = Modifier.weight(1f).padding(start = 12.dp))
            }
        }
    }
}

// Botón crema pequeño con la flecha
@Composable
private fun BotonEsMiLocal(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .background(Crema)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(stringResource(R.string.local_es_mi_local), style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight(800), fontSize = 15.sp, color = Tinta))
        Icon(painterResource(R.drawable.ic_chevron), contentDescription = null, tint = Tinta, modifier = Modifier.size(21.dp))
    }
}

// Autor de la foto y «Google Maps»: las políticas de Places obligan a mostrarlos
@Composable
private fun AtribucionGoogle(local: Local, modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    val autores = local.photos.firstOrNull()?.authors.orEmpty()
    val estilo = TextStyle(fontFamily = Nunito, fontWeight = FontWeight(600), fontSize = 11.sp, color = TextoFoto.copy(alpha = 0.8f))

    Column(modifier = modifier, horizontalAlignment = Alignment.End) {
        if (autores.isNotEmpty()) {
            Text(
                text = stringResource(R.string.local_foto_de, autores.joinToString()),
                style = estilo,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        // Si hay enlace, abre el local en Google Maps
        val mapsUri = local.googleMapsUri
        Text(
            text = stringResource(R.string.local_google_maps),
            style = estilo,
            textDecoration = if (mapsUri != null) TextDecoration.Underline else null,
            modifier = if (mapsUri != null) Modifier.clickable { uriHandler.openUri(mapsUri) } else Modifier
        )
    }
}

private val TextoFoto = Color(0xFFF4F4F3)
private val Velo = Brush.verticalGradient(
    0.24f to Color.Transparent,
    0.35f to Color(0x11000000),
    0.99f to Color(0xDD000000)
)

@Preview(name = "Con foto")
@Composable
private fun PreviewConFoto() {
    LocalCard(
        local = Local(
            id = "1",
            name = "El Boquerón Dorado",
            address = "Calle Larios, 12 · Málaga",
            rating = 4.8,
            userRatingCount = 1280,
            photos = listOf(PlacePhoto(name = "places/1/photos/1", authors = listOf("Ana López"))),
            googleMapsUri = "https://maps.google.com/?cid=1"
        ),
        photoUrl = "https://picsum.photos/seed/boqueron1/800/600",
        esMiLocalClick = {}
    )
}

@Preview(name = "Sin foto ni reseñas")
@Composable
private fun PreviewSinFoto() {
    LocalCard(
        local = Local(
            id = "2",
            name = "El Boquerón Dorado",
            address = "Calle Larios, 12 · Málaga",
            rating = 0.0,
            userRatingCount = 0,
            photos = emptyList(),
            googleMapsUri = null
        ),
        photoUrl = null,
        esMiLocalClick = {}
    )
}
