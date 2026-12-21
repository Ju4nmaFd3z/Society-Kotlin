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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.alanturing.society.R
import com.alanturing.society.feature.asiteveinternet.model.ColorMarca
import com.alanturing.society.feature.crearcontenidograph.model.Borrador
import com.alanturing.society.feature.crearcontenidograph.model.Referencia
import com.alanturing.society.core.ui.component.BotonCristal
import com.alanturing.society.core.ui.component.PantallaAlta
import com.alanturing.society.core.ui.theme.Alerta
import com.alanturing.society.core.ui.theme.AzulInterfaz
import com.alanturing.society.core.ui.theme.Nunito
import com.alanturing.society.core.ui.theme.TintaInterfaz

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

    PantallaAlta(
        titulo = stringResource(R.string.crear_titulo),
        tituloAzul = stringResource(R.string.crear_titulo_azul),
        mascota = R.drawable.mascota_destellos,
        onVolver = onVolver,
        modifier = modifier
    ) {
        SelectorPasos(pasoActual = 1)

        when (val pantalla = estado.estetica) {
            PantallaEstetica.Cargando -> Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AzulInterfaz)
            }
            PantallaEstetica.Error -> PanelError(onReintentar)
            is PantallaEstetica.ConDatos -> ContenidoEstetica(pantalla.catalogo, subiendo = false, estado, onElegir, onSiguiente) {
                selector.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
            }
            is PantallaEstetica.Subiendo -> ContenidoEstetica(pantalla.catalogo, subiendo = true, estado, onElegir, onSiguiente) {}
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
    onSiguiente: () -> Unit,
    onSubir: () -> Unit
) {
    Column(
        modifier = Modifier
            .weight(1f)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BloqueSubir(subiendo = subiendo, onSubir = onSubir)
        catalogo.local?.let { TarjetaEsteticaLocal(it) }
        Text(stringResource(R.string.estetica_elige).uppercase(), style = estiloEtiqueta)
        RejillaReferencias(
            referencias = catalogo.referencias,
            elegidaId = estado.borrador.referenciaId,
            activa = !subiendo,
            onElegir = onElegir
        )
    }
    PieSiguiente(estado, activo = !subiendo, onSiguiente = onSiguiente)
}

@Composable
private fun BloqueSubir(subiendo: Boolean, onSubir: () -> Unit) {
    Text(stringResource(R.string.estetica_sube).uppercase(), style = estiloEtiqueta)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(formaTarjeta)
                .background(Color.White.copy(alpha = 0.85f))
                .border(1.5.dp, AzulInterfaz.copy(alpha = 0.5f), formaTarjeta)
                .clickable(enabled = !subiendo, role = Role.Button, onClick = onSubir),
            contentAlignment = Alignment.Center
        ) {
            if (subiendo) {
                CircularProgressIndicator(color = AzulInterfaz, modifier = Modifier.size(28.dp), strokeWidth = 3.dp)
            } else {
                Text(
                    text = "+",
                    style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 32.sp, color = AzulInterfaz)
                )
            }
        }
        Text(
            text = stringResource(if (subiendo) R.string.estetica_subiendo else R.string.estetica_sube_ayuda),
            style = estiloAviso,
            modifier = Modifier.weight(1f)
        )
    }
}

// Colores y tonos de la ficha, solo lectura
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TarjetaEsteticaLocal(local: EsteticaLocal) {
    Column(modifier = Modifier.tarjetaBlanca().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(stringResource(R.string.estetica_local).uppercase(), style = estiloEtiqueta)
        if (local.colores.isEmpty() && local.tonos.isEmpty()) {
            Text(stringResource(R.string.estetica_local_vacia), style = estiloAviso)
        }
        if (local.colores.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                local.colores.forEach { CirculoColor(it) }
            }
        }
        if (local.tonos.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                local.tonos.forEach { tono ->
                    Text(
                        text = tono,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(AzulInterfaz.copy(alpha = 0.10f))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = AzulInterfaz)
                    )
                }
            }
        }
    }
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
            .border(1.dp, TintaInterfaz.copy(alpha = 0.12f), CircleShape)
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
            .background(Color.White.copy(alpha = 0.6f))
            .border(if (elegida) 3.dp else 1.dp, if (elegida) AzulInterfaz else Color.White, formaTarjeta)
            .clickable(enabled = activa, role = Role.RadioButton, onClick = onClick)
    ) {
        AsyncImage(
            model = referencia.imagenUrl,
            contentDescription = referencia.titulo,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        if (elegida) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(AzulInterfaz),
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
        BotonCristal(
            texto = stringResource(R.string.estetica_siguiente),
            onClick = onSiguiente,
            enabled = activo,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun PanelError(onReintentar: () -> Unit) {
    Column(modifier = Modifier.tarjetaBlanca().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.estetica_error_cargar), style = estiloTexto)
        BotonCristal(texto = stringResource(R.string.estetica_reintentar), onClick = onReintentar, modifier = Modifier.fillMaxWidth())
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
