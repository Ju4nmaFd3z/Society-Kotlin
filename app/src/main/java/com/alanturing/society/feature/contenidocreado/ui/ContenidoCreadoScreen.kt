package com.alanturing.society.feature.contenidocreado.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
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
import com.alanturing.society.feature.contenidocreado.model.CAMBIOS_MAX
import com.alanturing.society.feature.contenidocreado.model.COMENTARIO_MAX
import com.alanturing.society.feature.contenidocreado.model.Diapositiva
import com.alanturing.society.feature.contenidocreado.model.ErrorDiapositiva
import com.alanturing.society.feature.contenidocreado.model.EstadoDiapositiva
import com.alanturing.society.feature.contenidocreado.model.EstadoPieza
import com.alanturing.society.feature.contenidocreado.model.PiezaGenerada
import com.alanturing.society.feature.crearcontenidograph.model.Formato
import com.alanturing.society.ui.component.*
import com.alanturing.society.ui.theme.*

private val formaTarjeta = RoundedCornerShape(20.dp)
private val estiloEtiqueta = TituloSeccion.copy(fontSize = 18.sp)
private val estiloTexto = TextoParrafo.copy(color = TextoClaro)
private val estiloAviso = TextoParrafo.copy(fontSize = 14.sp, lineHeight = 19.sp)

/**
 * Pantalla 09 · Contenido creado: el progreso mientras se genera, la diapositiva elegida en
 * grande y la tira con todas, «¿Cambiar algo?» para pedir hasta 3 cambios por diapositiva y
 * «Descripción y hashtags», que lleva a 09P cuando todas están generadas.
 */
@Composable
fun ContenidoCreadoScreen(
    estado: ContenidoCreadoUiState,
    onVolver: () -> Unit,
    onElegir: (posicion: Int) -> Unit,
    onComentario: (String) -> Unit,
    onRegenerar: () -> Unit,
    onPublicar: () -> Unit,
    onReintentar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pieza = estado.pieza
    val titulo = when {
        pieza == null -> R.string.contenido_titulo
        pieza.enMarcha() -> R.string.contenido_creando
        pieza.formato == Formato.HISTORIA -> R.string.contenido_historia
        else -> R.string.contenido_carrusel
    }
    PantallaSociety(
        stringResource(titulo), R.drawable.escena_listo, onVolver, modifier,
        pie = {
            if (pieza != null) {
                if (pieza.todasGeneradas()) {
                    BotonPrincipal(stringResource(R.string.contenido_publicar), onPublicar, enabled = !estado.enviandoCambio)
                }
                BotonTexto(stringResource(R.string.contenido_seguir_luego), onVolver)
            }
        }
    ) {
        when (val pantalla = estado.pantalla) {
            PantallaContenido.Cargando -> EstadoOcupado(stringResource(R.string.cargando))
            is PantallaContenido.Error -> PanelError(pantalla.motivo, onReintentar, onVolver)
            is PantallaContenido.ConPieza -> {
                val actual = pantalla.pieza
                if (actual.enMarcha()) TarjetaProgreso(actual)
                estado.diapositivaActual?.let { diapositiva ->
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        DiapositivaGrande(diapositiva, actual.formato, actual.diapositivas.size)
                        TiraDiapositivas(actual, estado.actual, onElegir)
                    }
                    PanelCambio(estado, actual, diapositiva, onComentario, onRegenerar)
                }
            }
        }
    }
}

// «Generando 2 de 4», el tiempo restante y la barra. Sin plan todavía, «Preparando el plan…»
@Composable
private fun TarjetaProgreso(pieza: PiezaGenerada) {
    val total = pieza.diapositivas.size
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (total == 0) {
                    stringResource(R.string.contenido_preparando)
                } else {
                    stringResource(R.string.contenido_progreso, minOf(pieza.generadas() + 1, total), total)
                },
                modifier = Modifier.weight(1f),
                style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 20.sp, color = TextoClaro)
            )
            // D-19: tiempo estimado, solo si la API lo manda
            pieza.tiempoRestanteSeg?.let {
                Text(stringResource(R.string.contenido_quedan, it.coerceAtLeast(0)), style = estiloAviso)
            }
        }
        if (total > 0) {
            LinearProgressIndicator(
                progress = { pieza.generadas() / total.toFloat() },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                color = Hielo,
                trackColor = Capa, gapSize = 0.dp, drawStopIndicator = {}
            )
        }
        // D-19: no hay «Avisarme cuando termine», así que se pide no salir
        Text(stringResource(R.string.contenido_no_salgas), style = estiloAviso)
    }
}

// La diapositiva elegida en 4:5 (carrusel) o 9:16 (historia), con su estado encima si no está lista
@Composable
private fun DiapositivaGrande(diapositiva: Diapositiva, formato: Formato, total: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth(if (formato == Formato.HISTORIA) 0.49f else 0.76f)
            .aspectRatio(if (formato == Formato.HISTORIA) 9f / 16f else 4f / 5f)
            .clip(formaTarjeta)
            .background(CampoFondo)
            .border(1.dp, CampoBorde, formaTarjeta),
        contentAlignment = Alignment.Center
    ) {
        if (diapositiva.imagenUrl != null) {
            AsyncImage(
                model = diapositiva.imagenUrl,
                contentDescription = stringResource(R.string.contenido_diapositiva, diapositiva.posicion),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        when (diapositiva.estado) {
            EstadoDiapositiva.GENERADA -> Unit
            EstadoDiapositiva.GENERANDO -> Capa {
                CircularProgressIndicator(color = Hielo)
                Text(stringResource(R.string.contenido_estado_generando), style = estiloAviso)
            }
            EstadoDiapositiva.PENDIENTE -> Capa {
                Text(stringResource(R.string.contenido_estado_pendiente), style = estiloAviso)
            }
            EstadoDiapositiva.ERROR -> Capa {
                Text(
                    text = stringResource(textoError(diapositiva.error)),
                    textAlign = TextAlign.Center,
                    style = estiloAviso.copy(color = Alerta, fontWeight = FontWeight.ExtraBold)
                )
            }
        }
        Text(
            text = stringResource(R.string.contenido_posicion, diapositiva.posicion, total),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
                .clip(RoundedCornerShape(50))
                .background(Fondo.copy(alpha = 0.90f))
                .padding(horizontal = 10.dp, vertical = 4.dp),
            style = estiloAviso.copy(color = TextoClaro, fontWeight = FontWeight.Black)
        )
    }
    if (diapositiva.estado == EstadoDiapositiva.GENERADA && (diapositiva.funcion != null || diapositiva.texto != null)) {
        Column(modifier = Modifier.fillMaxWidth()) {
            diapositiva.funcion?.let { Text(it, style = estiloEtiqueta) }
            diapositiva.texto?.let { Text(it, style = estiloTexto) }
        }
    }
}

@Composable
private fun Capa(contenido: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo.copy(alpha = 0.82f))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = contenido
    )
}

// Todas las diapositivas en pequeño; tocar una la pone en grande
@Composable
private fun TiraDiapositivas(pieza: PiezaGenerada, actual: Int, onElegir: (Int) -> Unit) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        pieza.diapositivas.forEach { diapositiva ->
            Miniatura(
                diapositiva = diapositiva,
                formato = pieza.formato,
                elegida = diapositiva.posicion == actual,
                onClick = { onElegir(diapositiva.posicion) }
            )
        }
    }
}

@Composable
private fun Miniatura(diapositiva: Diapositiva, formato: Formato, elegida: Boolean, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier
                .width(56.dp)
                .aspectRatio(if (formato == Formato.HISTORIA) 9f / 16f else 4f / 5f)
                .clip(formaTarjeta)
                .background(CampoFondo)
                .border(if (elegida) 3.dp else 1.dp, if (elegida) Hielo else CampoBorde, formaTarjeta)
                .selectable(elegida, role = Role.Tab, onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            if (diapositiva.imagenUrl != null) {
                AsyncImage(
                    model = diapositiva.imagenUrl,
                    contentDescription = stringResource(R.string.contenido_diapositiva, diapositiva.posicion),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            if (diapositiva.estado == EstadoDiapositiva.GENERANDO) {
                CircularProgressIndicator(color = Hielo, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            }
        }
        Text(
            text = stringResource(nombreDeEstado(diapositiva.estado)),
            style = estiloAviso.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = when (diapositiva.estado) {
                    EstadoDiapositiva.GENERADA -> Hielo
                    EstadoDiapositiva.GENERANDO -> Hielo
                    EstadoDiapositiva.ERROR -> Alerta
                    EstadoDiapositiva.PENDIENTE -> TextoTenue
                }
            )
        )
    }
}

// «¿Cambiar algo?» de la diapositiva elegida, con sus «N/3 cambios» (D-17)
@Composable
private fun PanelCambio(
    estado: ContenidoCreadoUiState,
    pieza: PiezaGenerada,
    diapositiva: Diapositiva,
    onComentario: (String) -> Unit,
    onRegenerar: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.contenido_cambiar), style = estiloEtiqueta, modifier = Modifier.weight(1f))
            Text(
                text = stringResource(R.string.contenido_cambios, diapositiva.regeneracionesUsadas, CAMBIOS_MAX),
                style = estiloAviso.copy(color = Hielo, fontWeight = FontWeight.Black)
            )
        }
        when {
            diapositiva.regeneracionesUsadas >= CAMBIOS_MAX -> Text(stringResource(R.string.contenido_sin_cambios), style = estiloAviso)
            pieza.estado != EstadoPieza.LISTA -> Text(stringResource(R.string.contenido_espera_pieza), style = estiloAviso)
            diapositiva.estado == EstadoDiapositiva.GENERANDO -> Text(stringResource(R.string.contenido_espera_diapositiva), style = estiloAviso)
            else -> {
                Campo(estado.comentario, onComentario, stringResource(R.string.contenido_comentario),
                    activo = !estado.enviandoCambio, ejemplo = stringResource(R.string.contenido_cambio_ayuda), lineas = 2)
                Text(stringResource(R.string.contenido_contador, estado.comentario.length, COMENTARIO_MAX),
                    Modifier.align(Alignment.End), style = estiloAviso)
                estado.avisoCambio?.let { aviso ->
                    Text(
                        text = estado.mensajeCambio ?: stringResource(textoAviso(aviso)),
                        style = estiloAviso.copy(color = Alerta, fontWeight = FontWeight.ExtraBold)
                    )
                }
                BotonPrincipal(
                    fondo = CampoFondo, conFlecha = false,
                    texto = stringResource(if (estado.enviandoCambio) R.string.contenido_regenerando else R.string.contenido_regenerar),
                    enabled = pieza.puedeCambiar(diapositiva) && !estado.enviandoCambio,
                    onClick = onRegenerar
                )
            }
        }
    }
}

@Composable
private fun PanelError(motivo: MotivoError, onReintentar: () -> Unit, onVolver: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = stringResource(R.string.contenido_error_titulo),
            style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 18.sp, color = TextoClaro)
        )
        Text(stringResource(textoMotivo(motivo)), style = estiloTexto)
        // Solo tiene sentido volver a mirar si la pieza puede seguir generándose en el servidor
        if (motivo == MotivoError.TIEMPO_AGOTADO) {
            BotonPrincipal(texto = stringResource(R.string.contenido_reintentar), onClick = onReintentar, modifier = Modifier.fillMaxWidth())
        }
        TextButton(onClick = onVolver, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text(stringResource(R.string.contenido_volver), style = estiloAviso.copy(color = Hielo, fontWeight = FontWeight.Black))
        }
    }
}

@StringRes
private fun nombreDeEstado(estado: EstadoDiapositiva): Int = when (estado) {
    EstadoDiapositiva.PENDIENTE -> R.string.contenido_estado_pendiente
    EstadoDiapositiva.GENERANDO -> R.string.contenido_estado_generando
    EstadoDiapositiva.GENERADA -> R.string.contenido_estado_generada
    EstadoDiapositiva.ERROR -> R.string.contenido_estado_error
}

@StringRes
private fun textoError(error: ErrorDiapositiva?): Int = when (error) {
    ErrorDiapositiva.MODERACION -> R.string.contenido_error_moderacion
    ErrorDiapositiva.PROVEEDOR_NO_DISPONIBLE -> R.string.contenido_error_proveedor
    ErrorDiapositiva.INTERNO, null -> R.string.contenido_error_interno
}

@StringRes
private fun textoAviso(aviso: AvisoCambio): Int = when (aviso) {
    AvisoCambio.COMENTARIO -> R.string.contenido_aviso_comentario
    AvisoCambio.INVALIDO -> R.string.contenido_aviso_invalido
    AvisoCambio.LIMITE -> R.string.contenido_aviso_limite
    AvisoCambio.CONFLICTO -> R.string.contenido_aviso_conflicto
    AvisoCambio.CONEXION -> R.string.contenido_aviso_conexion
}

@StringRes
private fun textoMotivo(motivo: MotivoError): Int = when (motivo) {
    MotivoError.GENERACION_FALLIDA -> R.string.contenido_error_fallida
    MotivoError.SIN_GENERAR -> R.string.contenido_error_sin_generar
    MotivoError.TIEMPO_AGOTADO -> R.string.contenido_error_tiempo
    MotivoError.NO_ENCONTRADO -> R.string.contenido_error_no_encontrado
}

private fun diapositivaDeEjemplo(posicion: Int, estado: EstadoDiapositiva, cambios: Int = 0, error: ErrorDiapositiva? = null) =
    Diapositiva(posicion, estado, funcion = "Portada", texto = "Llegan los boquerones de la lonja", imagenUrl = null, regeneracionesUsadas = cambios, error = error)

private val piezaDeEjemplo = PiezaGenerada(
    id = "p1",
    formato = Formato.CARRUSEL,
    estado = EstadoPieza.GENERANDO,
    tiempoRestanteSeg = 40,
    diapositivas = listOf(
        diapositivaDeEjemplo(1, EstadoDiapositiva.GENERADA),
        diapositivaDeEjemplo(2, EstadoDiapositiva.GENERANDO),
        diapositivaDeEjemplo(3, EstadoDiapositiva.PENDIENTE),
        diapositivaDeEjemplo(4, EstadoDiapositiva.PENDIENTE)
    )
)

@Preview(showBackground = true, name = "Generando", heightDp = 1100, widthDp = 390)
@Composable
private fun PreviewGenerando() {
    ContenidoCreadoScreen(
        estado = ContenidoCreadoUiState(pantalla = PantallaContenido.ConPieza(piezaDeEjemplo)),
        onVolver = {}, onElegir = {}, onComentario = {}, onRegenerar = {}, onPublicar = {}, onReintentar = {}
    )
}

@Preview(showBackground = true, name = "Lista con un cambio", heightDp = 1100, widthDp = 390)
@Composable
private fun PreviewLista() {
    val lista = piezaDeEjemplo.copy(
        estado = EstadoPieza.LISTA,
        tiempoRestanteSeg = null,
        diapositivas = listOf(
            diapositivaDeEjemplo(1, EstadoDiapositiva.GENERADA, cambios = 1),
            diapositivaDeEjemplo(2, EstadoDiapositiva.ERROR, error = ErrorDiapositiva.MODERACION),
            diapositivaDeEjemplo(3, EstadoDiapositiva.GENERADA, cambios = 3)
        )
    )
    ContenidoCreadoScreen(
        estado = ContenidoCreadoUiState(pantalla = PantallaContenido.ConPieza(lista), comentario = "Que se vea más la tapa"),
        onVolver = {}, onElegir = {}, onComentario = {}, onRegenerar = {}, onPublicar = {}, onReintentar = {}
    )
}

@Preview(showBackground = true, name = "Error", heightDp = 900, widthDp = 390)
@Composable
private fun PreviewError() {
    ContenidoCreadoScreen(
        estado = ContenidoCreadoUiState(pantalla = PantallaContenido.Error(MotivoError.TIEMPO_AGOTADO)),
        onVolver = {}, onElegir = {}, onComentario = {}, onRegenerar = {}, onPublicar = {}, onReintentar = {}
    )
}
