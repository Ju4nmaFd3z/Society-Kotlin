package com.alanturing.society.feature.crearcontenidograph.ui

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickMultipleVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.TakePicture
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.alanturing.society.R
import com.alanturing.society.feature.crearcontenidograph.model.Borrador
import com.alanturing.society.feature.crearcontenidograph.model.Formato
import com.alanturing.society.feature.crearcontenidograph.model.FotoSubida
import com.alanturing.society.feature.crearcontenidograph.model.Procedencia
import com.alanturing.society.feature.crearcontenidograph.model.maxFotos
import com.alanturing.society.feature.crearcontenidograph.model.minFotos
import com.alanturing.society.core.ui.component.BotonCristal
import com.alanturing.society.core.ui.component.PantallaAlta
import com.alanturing.society.core.ui.theme.Alerta
import com.alanturing.society.core.ui.theme.AzulInterfaz
import com.alanturing.society.core.ui.theme.Nunito
import java.io.File

// Pantalla 08 · Fotos del local: elegir de 1 a 5 fotos reales y crear la pieza
@Composable
fun FotosLocalScreen(
    estado: CrearContenidoUiState,
    onVolver: () -> Unit,
    onAnadir: (uris: List<Uri>, procedencia: Procedencia) -> Unit,
    onQuitar: (clave: String) -> Unit,
    onReintentar: (clave: String) -> Unit,
    onAbrirSubidas: () -> Unit,
    onElegirSubida: (FotoSubida) -> Unit,
    onVerMasSubidas: () -> Unit,
    onCerrarSubidas: () -> Unit,
    onDerechos: (Boolean) -> Unit,
    onGenerar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val huecos = estado.huecos

    // Photo Picker del sistema: no pide permisos. maxItems tiene que ser 2 o más
    val galeriaVarias = rememberLauncherForActivityResult(
        remember(huecos) { PickMultipleVisualMedia(maxItems = huecos.coerceAtLeast(2)) }
    ) { uris -> if (uris.isNotEmpty()) onAnadir(uris, Procedencia.GALERIA) }
    val galeriaUna = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) onAnadir(listOf(uri), Procedencia.GALERIA)
    }

    // La app de cámara escribe en una Uri nuestra: así no hace falta el permiso CAMERA.
    // Se guarda como texto para que sobreviva si el sistema cierra la app mientras se hace la foto
    var fotoCamara by rememberSaveable { mutableStateOf<String?>(null) }
    val camara = rememberLauncherForActivityResult(TakePicture()) { hecha ->
        val uri = fotoCamara
        if (hecha && uri != null) onAnadir(listOf(Uri.parse(uri)), Procedencia.CAMARA)
        fotoCamara = null
    }

    PantallaAlta(
        titulo = stringResource(R.string.crear_titulo),
        tituloAzul = stringResource(R.string.crear_titulo_azul),
        mascota = R.drawable.mascota_selfie,
        onVolver = onVolver,
        modifier = modifier
    ) {
        SelectorPasos(pasoActual = 2)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CabeceraFotos(elegidas = estado.fotos.size, maximo = estado.borrador.formato?.maxFotos ?: 0)
            Miniaturas(estado.fotos, activa = !estado.creandoPieza, onQuitar = onQuitar, onReintentar = onReintentar)
            BotonesOrigen(
                anadir = huecos > 0 && !estado.creandoPieza,
                abrirSubidas = !estado.creandoPieza && estado.subidas == PantallaSubidas.Cerrada,
                onGaleria = {
                    val soloImagenes = PickVisualMediaRequest(PickVisualMedia.ImageOnly)
                    if (huecos >= 2) galeriaVarias.launch(soloImagenes) else galeriaUna.launch(soloImagenes)
                },
                onCamara = {
                    val uri = uriParaCamara(context)
                    fotoCamara = uri.toString()
                    camara.launch(uri)
                },
                onSubidas = onAbrirSubidas
            )
            Text(stringResource(R.string.fotos_ayuda), style = estiloAviso)
            if (estado.subidas != PantallaSubidas.Cerrada) {
                PanelSubidas(
                    subidas = estado.subidas,
                    elegidas = estado.recursoIds,
                    activa = !estado.creandoPieza,
                    onElegir = onElegirSubida,
                    onVerMas = onVerMasSubidas,
                    onReintentar = onAbrirSubidas,
                    onCerrar = onCerrarSubidas
                )
            }
            CasillaDerechos(marcada = estado.derechos, activa = !estado.creandoPieza, onDerechos = onDerechos)
        }

        PieGenerar(estado, onGenerar)
    }
}

// Cada foto de la cámara va a su archivo en caché; file_paths.xml solo comparte esa carpeta
private fun uriParaCamara(context: Context): Uri {
    val carpeta = File(context.cacheDir, "camara").apply { mkdirs() }
    val archivo = File(carpeta, "foto_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.fotos", archivo)
}

@Composable
private fun CabeceraFotos(elegidas: Int, maximo: Int) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(R.string.fotos_titulo).uppercase(), style = estiloEtiqueta, modifier = Modifier.weight(1f))
        Text(
            text = stringResource(R.string.fotos_contador, elegidas, maximo),
            style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 16.sp, color = AzulInterfaz)
        )
    }
}

// Va dentro del scroll de la hoja, por eso no es una LazyVerticalGrid
@Composable
private fun Miniaturas(fotos: List<FotoElegida>, activa: Boolean, onQuitar: (String) -> Unit, onReintentar: (String) -> Unit) {
    fotos.chunked(3).forEach { fila ->
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            fila.forEach { foto ->
                Miniatura(foto, activa, onQuitar = { onQuitar(foto.clave) }, onReintentar = { onReintentar(foto.clave) }, modifier = Modifier.weight(1f))
            }
            repeat(3 - fila.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}

@Composable
private fun Miniatura(foto: FotoElegida, activa: Boolean, onQuitar: () -> Unit, onReintentar: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .aspectRatio(4f / 5f)
            .clip(formaTarjeta)
            .background(Color.White.copy(alpha = 0.6f))
            .border(1.dp, Color.White, formaTarjeta)
    ) {
        AsyncImage(
            model = foto.imagen,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        when (val estadoFoto = foto.estado) {
            EstadoFoto.Preparando, EstadoFoto.Subiendo -> Capa {
                CircularProgressIndicator(color = AzulInterfaz, modifier = Modifier.size(26.dp), strokeWidth = 3.dp)
                Text(
                    text = stringResource(if (estadoFoto == EstadoFoto.Preparando) R.string.fotos_preparando else R.string.fotos_subiendo),
                    style = estiloAviso.copy(fontSize = 11.sp)
                )
            }
            is EstadoFoto.Fallida -> Capa {
                Text(
                    text = estadoFoto.mensaje ?: stringResource(textoFallo(estadoFoto.motivo)),
                    textAlign = TextAlign.Center,
                    style = estiloAviso.copy(color = Alerta, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                )
                if (foto.procedencia != null) {
                    Text(
                        text = stringResource(R.string.fotos_reintentar),
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(enabled = activa, role = Role.Button, onClick = onReintentar)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        style = estiloAviso.copy(color = AzulInterfaz, fontWeight = FontWeight.Black, fontSize = 12.sp)
                    )
                }
            }
            is EstadoFoto.Lista -> if (estadoFoto.pixelada) {
                Text(
                    text = stringResource(R.string.fotos_pixelada),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Color.White.copy(alpha = 0.85f))
                        .padding(4.dp),
                    textAlign = TextAlign.Center,
                    style = estiloAviso.copy(fontSize = 11.sp)
                )
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
                .size(24.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.9f))
                .clickable(enabled = activa, role = Role.Button, onClick = onQuitar),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "×",
                style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 16.sp, color = Alerta)
            )
        }
    }
}

@Composable
private fun Capa(contenido: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White.copy(alpha = 0.75f))
            .padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = contenido
    )
}

@Composable
private fun BotonesOrigen(anadir: Boolean, abrirSubidas: Boolean, onGaleria: () -> Unit, onCamara: () -> Unit, onSubidas: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        BotonOrigen(R.string.fotos_galeria, activo = anadir, onClick = onGaleria, modifier = Modifier.weight(1f))
        BotonOrigen(R.string.fotos_camara, activo = anadir, onClick = onCamara, modifier = Modifier.weight(1f))
        BotonOrigen(R.string.fotos_subidas, activo = abrirSubidas, onClick = onSubidas, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun BotonOrigen(@StringRes texto: Int, activo: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(formaTarjeta)
            .background(Color.White.copy(alpha = if (activo) 0.85f else 0.4f))
            .border(1.5.dp, AzulInterfaz.copy(alpha = if (activo) 0.5f else 0.15f), formaTarjeta)
            .clickable(enabled = activo, role = Role.Button, onClick = onClick)
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(texto),
            style = TextStyle(
                fontFamily = Nunito,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                color = AzulInterfaz.copy(alpha = if (activo) 1f else 0.4f)
            )
        )
    }
}

@Composable
private fun PanelSubidas(
    subidas: PantallaSubidas,
    elegidas: List<String>,
    activa: Boolean,
    onElegir: (FotoSubida) -> Unit,
    onVerMas: () -> Unit,
    onReintentar: () -> Unit,
    onCerrar: () -> Unit
) {
    Column(modifier = Modifier.tarjetaBlanca().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.fotos_subidas).uppercase(), style = estiloEtiqueta, modifier = Modifier.weight(1f))
            Text(
                text = stringResource(R.string.fotos_cerrar),
                modifier = Modifier.clickable(role = Role.Button, onClick = onCerrar),
                style = estiloAviso.copy(color = AzulInterfaz, fontWeight = FontWeight.Black)
            )
        }
        when (subidas) {
            PantallaSubidas.Cerrada -> Unit
            PantallaSubidas.Cargando -> Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AzulInterfaz)
            }
            PantallaSubidas.Error -> {
                Text(stringResource(R.string.fotos_subidas_error), style = estiloTexto)
                BotonCristal(texto = stringResource(R.string.fotos_reintentar), onClick = onReintentar, modifier = Modifier.fillMaxWidth())
            }
            is PantallaSubidas.ConFotos -> {
                if (subidas.fotos.isEmpty()) Text(stringResource(R.string.fotos_subidas_vacio), style = estiloAviso)
                subidas.fotos.chunked(3).forEach { fila ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        fila.forEach { subida ->
                            TarjetaSubida(
                                subida = subida,
                                elegida = subida.recursoId in elegidas,
                                activa = activa,
                                onClick = { onElegir(subida) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(3 - fila.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
                if (subidas.hayMas) {
                    Text(
                        text = stringResource(R.string.fotos_ver_mas),
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .clickable(role = Role.Button, onClick = onVerMas)
                            .padding(8.dp),
                        style = estiloAviso.copy(color = AzulInterfaz, fontWeight = FontWeight.Black)
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjetaSubida(subida: FotoSubida, elegida: Boolean, activa: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(formaTarjeta)
            .border(if (elegida) 3.dp else 1.dp, if (elegida) AzulInterfaz else Color.White, formaTarjeta)
            .clickable(enabled = activa, role = Role.Checkbox, onClick = onClick)
    ) {
        AsyncImage(
            model = subida.url,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        if (elegida) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(AzulInterfaz),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = stringResource(R.string.estetica_elegida),
                    tint = Color.White,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}

// Toda la fila se puede tocar, no solo el cuadradito
@Composable
private fun CasillaDerechos(marcada: Boolean, activa: Boolean, onDerechos: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .tarjetaBlanca()
            .toggleable(value = marcada, enabled = activa, role = Role.Checkbox, onValueChange = onDerechos)
            .padding(horizontal = 8.dp, vertical = 10.dp)
    ) {
        Checkbox(checked = marcada, onCheckedChange = null, colors = CheckboxDefaults.colors(checkedColor = AzulInterfaz))
        Text(stringResource(R.string.fotos_derechos), style = estiloTexto, modifier = Modifier.padding(start = 8.dp))
    }
}

@Composable
private fun PieGenerar(estado: CrearContenidoUiState, onGenerar: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val aviso = estado.avisoFotos
        if (aviso != null) {
            Text(
                text = estado.mensajeFotos ?: when (aviso) {
                    AvisoFotos.FALTAN -> stringResource(R.string.fotos_aviso_faltan, estado.borrador.formato?.minFotos ?: 1)
                    else -> stringResource(textoAviso(aviso))
                },
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = estiloAviso.copy(color = Alerta, fontWeight = FontWeight.ExtraBold)
            )
        }
        BotonCristal(
            texto = stringResource(if (estado.creandoPieza) R.string.fotos_creando else R.string.fotos_generar),
            onClick = onGenerar,
            enabled = !estado.creandoPieza,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@StringRes
private fun textoFallo(motivo: MotivoFallo): Int = when (motivo) {
    MotivoFallo.ILEGIBLE -> R.string.fotos_fallo_ilegible
    MotivoFallo.PESADA -> R.string.fotos_fallo_pesada
    MotivoFallo.SUBIDA -> R.string.fotos_fallo_subida
    MotivoFallo.INVALIDA -> R.string.fotos_fallo_invalida
}

@StringRes
private fun textoAviso(aviso: AvisoFotos): Int = when (aviso) {
    AvisoFotos.FALTAN -> R.string.fotos_aviso_faltan
    AvisoFotos.PENDIENTES -> R.string.fotos_aviso_pendientes
    AvisoFotos.REPETIDA -> R.string.fotos_aviso_repetida
    AvisoFotos.DERECHOS -> R.string.fotos_aviso_derechos
    AvisoFotos.INVALIDA -> R.string.fotos_aviso_invalida
    AvisoFotos.LIMITE -> R.string.fotos_aviso_limite
    AvisoFotos.CREAR -> R.string.fotos_aviso_crear
}

private val fotosDeEjemplo = listOf(
    FotoElegida("1", "", Procedencia.GALERIA, EstadoFoto.Lista("rec_1", pixelada = false)),
    FotoElegida("2", "", Procedencia.CAMARA, EstadoFoto.Subiendo),
    FotoElegida("3", "", Procedencia.GALERIA, EstadoFoto.Fallida(MotivoFallo.PESADA)),
    FotoElegida("4", "", null, EstadoFoto.Lista("rec_4", pixelada = true))
)

@Preview(showBackground = true, name = "Eligiendo", heightDp = 1100, widthDp = 390)
@Composable
private fun PreviewEligiendo() {
    FotosLocalScreen(
        estado = CrearContenidoUiState(
            borrador = Borrador(formato = Formato.CARRUSEL),
            fotos = fotosDeEjemplo,
            avisoFotos = AvisoFotos.PENDIENTES
        ),
        onVolver = {}, onAnadir = { _, _ -> }, onQuitar = {}, onReintentar = {}, onAbrirSubidas = {},
        onElegirSubida = {}, onVerMasSubidas = {}, onCerrarSubidas = {}, onDerechos = {}, onGenerar = {}
    )
}

@Preview(showBackground = true, name = "Ya subidas", heightDp = 1100, widthDp = 390)
@Composable
private fun PreviewSubidas() {
    FotosLocalScreen(
        estado = CrearContenidoUiState(
            borrador = Borrador(formato = Formato.HISTORIA),
            fotos = fotosDeEjemplo.take(1),
            derechos = true,
            subidas = PantallaSubidas.ConFotos(
                fotos = listOf(FotoSubida("rec_1", "", 1080, 1350), FotoSubida("rec_9", "", 800, 600)),
                pagina = 1,
                hayMas = true
            )
        ),
        onVolver = {}, onAnadir = { _, _ -> }, onQuitar = {}, onReintentar = {}, onAbrirSubidas = {},
        onElegirSubida = {}, onVerMasSubidas = {}, onCerrarSubidas = {}, onDerechos = {}, onGenerar = {}
    )
}
