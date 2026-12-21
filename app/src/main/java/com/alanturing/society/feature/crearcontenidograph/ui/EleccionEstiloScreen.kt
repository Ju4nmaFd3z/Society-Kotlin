package com.alanturing.society.feature.crearcontenidograph.ui

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.alanturing.society.R
import com.alanturing.society.feature.asiteveinternet.model.ColorMarca
import com.alanturing.society.feature.crearcontenidograph.model.Borrador
import com.alanturing.society.feature.crearcontenidograph.model.Referencia
import com.alanturing.society.ui.component.*
import com.alanturing.society.ui.theme.*

// Pantalla 07 · Elección de estilo: subir o elegir una única referencia
@Composable
fun EleccionEstiloScreen(
    estado: CrearContenidoUiState,
    onVolver: () -> Unit,
    onReintentar: () -> Unit,
    onElegir: (referenciaId: String) -> Unit,
    onSubir: (uri: Uri, mime: String?, tamano: Long?, titulo: String) -> Unit,
    onSiguiente: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentResolver = LocalContext.current.contentResolver
    val tituloPorDefecto = stringResource(R.string.estetica_titulo_subida)
    // Photo Picker del sistema: no pide permisos
    val selector = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) {
            val datos = leerDatosImagen(contentResolver, uri)
            onSubir(uri, contentResolver.getType(uri), datos.tamano, datos.nombre ?: tituloPorDefecto)
        }
    }

    PantallaSociety(
        stringResource(R.string.estetica_titulo), R.drawable.escena_estilo, onVolver, modifier,
        pasos = { SelectorPasos(1) },
        pie = {
            if (estado.estetica is PantallaEstetica.ConDatos || estado.estetica is PantallaEstetica.Subiendo)
                PieSiguiente(estado, estado.estetica is PantallaEstetica.ConDatos, onSiguiente)
        }
    ) {
        when (val pantalla = estado.estetica) {
            PantallaEstetica.Cargando -> Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Hielo)
            }
            PantallaEstetica.Error -> PanelError(onReintentar)
            is PantallaEstetica.ConDatos -> ContenidoEstetica(pantalla.catalogo, subiendo = false, estado, onElegir) {
                selector.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
            }
            is PantallaEstetica.Subiendo -> ContenidoEstetica(pantalla.catalogo, subiendo = true, estado, onElegir) {}
        }
    }
}

// Subiendo se ve lo mismo, pero nada se puede tocar
@Composable
private fun ColumnScope.ContenidoEstetica(
    catalogo: Catalogo,
    subiendo: Boolean,
    estado: CrearContenidoUiState,
    onElegir: (String) -> Unit,
    onSubir: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().clip(formaTarjeta).background(Crema)
            .clickable(enabled = !subiendo, role = Role.Button, onClick = onSubir).padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically
    ) {
        if (subiendo) CircularProgressIndicator(Modifier.size(28.dp), color = AzulBoton)
        else Icon(painterResource(R.drawable.ic_mas), null, Modifier.size(32.dp), tint = Tinta)
        Column {
            Text(stringResource(if (subiendo) R.string.estetica_subiendo else R.string.estetica_sube),
                style = MaterialTheme.typography.labelLarge, color = Tinta)
            Text(stringResource(R.string.estetica_archivos), style = estiloAviso, color = Tinta)
        }
    }
    Text(stringResource(R.string.estetica_sube_ayuda), style = estiloAviso)
    catalogo.local?.let { local ->
        Text(stringResource(R.string.estetica_local), style = estiloEtiqueta)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            local.colores.forEach { CirculoColor(it) }
            Text(local.tonos.joinToString(", ").ifEmpty {
                if (local.colores.isEmpty()) stringResource(R.string.estetica_local_vacia) else ""
            }, style = estiloAviso)
        }
    }
    Text(stringResource(R.string.estetica_elige), style = estiloEtiqueta)
    RejillaReferencias(catalogo.referencias, estado.borrador.referenciaId, !subiendo, onElegir)
}

@Composable
private fun CirculoColor(color: ColorMarca) {
    // El hex ya viene comprobado desde FichaApiModels
    val relleno = Color(android.graphics.Color.parseColor(color.hex))
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(relleno)
            .border(1.dp, TextoClaro.copy(alpha = 0.12f), CircleShape)
    )
}

// Va dentro del scroll de la hoja, por eso no es una LazyVerticalGrid
@Composable
private fun RejillaReferencias(referencias: List<Referencia>, elegidaId: String?, activa: Boolean, onElegir: (String) -> Unit) {
    if (referencias.isEmpty()) {
        Text(stringResource(R.string.estetica_vacio), style = estiloAviso)
        return
    }
    referencias.chunked(2).forEach { fila ->
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            fila.forEach { referencia ->
                TarjetaReferencia(
                    referencia = referencia,
                    elegida = referencia.id == elegidaId,
                    activa = activa,
                    onClick = { onElegir(referencia.id) },
                    modifier = Modifier.weight(1f)
                )
            }
            if (fila.size == 1) Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun TarjetaReferencia(referencia: Referencia, elegida: Boolean, activa: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .aspectRatio(4f / 5f)
            .clip(formaTarjeta)
            .background(CampoFondo)
            .border(if (elegida) 3.dp else 1.dp, if (elegida) Hielo else CampoBorde, formaTarjeta)
            .selectable(elegida, enabled = activa, role = Role.RadioButton, onClick = onClick)
    ) {
        AsyncImage(
            model = referencia.imagenUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Text(referencia.titulo, Modifier.align(Alignment.BottomStart).fillMaxWidth()
            .background(Fondo.copy(alpha = 0.78f)).padding(12.dp), style = MaterialTheme.typography.titleMedium)
        if (elegida) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(AzulBoton),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = stringResource(R.string.estetica_elegida),
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun PieSiguiente(estado: CrearContenidoUiState, activo: Boolean, onSiguiente: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val aviso = estado.avisoEstetica
        if (aviso != null) {
            Text(
                text = if (aviso == AvisoEstetica.INVALIDA && estado.mensajeApi != null) estado.mensajeApi
                else stringResource(textoAviso(aviso)),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = estiloAviso.copy(color = Alerta, fontWeight = FontWeight.ExtraBold)
            )
        }
        BotonPrincipal(
            texto = stringResource(R.string.estetica_siguiente),
            onClick = onSiguiente,
            enabled = activo,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun PanelError(onReintentar: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.estetica_error_cargar), style = estiloTexto)
        BotonPrincipal(texto = stringResource(R.string.estetica_reintentar), onClick = onReintentar, modifier = Modifier.fillMaxWidth())
    }
}

@StringRes
private fun textoAviso(aviso: AvisoEstetica): Int = when (aviso) {
    AvisoEstetica.SIN_REFERENCIA -> R.string.estetica_aviso_sin_referencia
    AvisoEstetica.FORMATO -> R.string.estetica_aviso_formato
    AvisoEstetica.TAMANO -> R.string.estetica_aviso_tamano
    AvisoEstetica.SUBIDA -> R.string.estetica_aviso_subida
    AvisoEstetica.INVALIDA -> R.string.estetica_aviso_invalida
}

private class DatosImagen(val tamano: Long?, val nombre: String?)

// El nombre sin extensión sirve de título de la referencia
private fun leerDatosImagen(contentResolver: ContentResolver, uri: Uri): DatosImagen {
    val cursor = contentResolver.query(uri, arrayOf(OpenableColumns.SIZE, OpenableColumns.DISPLAY_NAME), null, null, null)
        ?: return DatosImagen(null, null)
    return cursor.use {
        if (!it.moveToFirst()) return DatosImagen(null, null)
        val columnaTamano = it.getColumnIndex(OpenableColumns.SIZE)
        val columnaNombre = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        DatosImagen(
            tamano = if (columnaTamano >= 0 && !it.isNull(columnaTamano)) it.getLong(columnaTamano) else null,
            nombre = if (columnaNombre >= 0) it.getString(columnaNombre)?.substringBeforeLast('.')?.takeIf { n -> n.isNotBlank() } else null
        )
    }
}

private val catalogoDeEjemplo = Catalogo(
    referencias = listOf(
        Referencia("ref_1", "Taberna cálida", "", listOf("cálido")),
        Referencia("ref_2", "Mediterráneo", "", listOf("luz")),
        Referencia("ref_3", "Neón", "", listOf("noche"))
    ),
    local = EsteticaLocal(listOf(ColorMarca("#1F4E79"), ColorMarca("#F5C518")), listOf("Cercano", "Tradicional"))
)

@Preview(showBackground = true, name = "Con datos", heightDp = 1100, widthDp = 390)
@Composable
private fun PreviewConDatos() {
    EleccionEstiloScreen(
        estado = CrearContenidoUiState(
            borrador = Borrador(referenciaId = "ref_2"),
            estetica = PantallaEstetica.ConDatos(catalogoDeEjemplo)
        ),
        onVolver = {}, onReintentar = {}, onElegir = {}, onSubir = { _, _, _, _ -> }, onSiguiente = {}
    )
}

@Preview(showBackground = true, name = "Subiendo", heightDp = 1100, widthDp = 390)
@Composable
private fun PreviewSubiendo() {
    EleccionEstiloScreen(
        estado = CrearContenidoUiState(
            estetica = PantallaEstetica.Subiendo(catalogoDeEjemplo.copy(local = null)),
            avisoEstetica = AvisoEstetica.SIN_REFERENCIA
        ),
        onVolver = {}, onReintentar = {}, onElegir = {}, onSubir = { _, _, _, _ -> }, onSiguiente = {}
    )
}
