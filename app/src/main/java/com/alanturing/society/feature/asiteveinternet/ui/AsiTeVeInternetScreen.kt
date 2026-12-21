package com.alanturing.society.feature.asiteveinternet.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alanturing.society.R
import com.alanturing.society.feature.asiteveinternet.model.*
import com.alanturing.society.feature.asiteveinternet.ui.component.EditarFichaDialog
import com.alanturing.society.ui.component.*
import com.alanturing.society.ui.theme.*
import java.util.Locale

private val estiloTexto = TextoParrafo.copy(color = TextoClaro)
private val estiloAviso = TextoParrafo.copy(fontSize = 14.sp, lineHeight = 19.sp)

@Composable
fun AsiTeVeInternetScreen(
    estado: AsiTeVeInternetUiState,
    onVolver: (() -> Unit)?,
    onReintentar: () -> Unit,
    onEditar: (BloqueFicha) -> Unit,
    onCerrarEdicion: () -> Unit,
    onGuardarTuLocal: (nombre: String, descripcion: String) -> Unit,
    onGuardarComoHablas: (tonos: List<String>, frase: String) -> Unit,
    onConfirmar: () -> Unit,
    modifier: Modifier = Modifier
) {
    PantallaSociety(
        stringResource(R.string.ficha_titulo), R.drawable.escena_libro, onVolver, modifier,
        pie = { if (estado.pantalla is PantallaFicha.ConDatos) PieConfirmar(estado, onConfirmar) }
    ) {
        when (val pantalla = estado.pantalla) {
            PantallaFicha.Cargando -> EstadoOcupado(stringResource(R.string.cargando))
            is PantallaFicha.Error -> PanelError(pantalla.noEncontrado, onReintentar)
            is PantallaFicha.ConDatos -> {
                val ficha = pantalla.ficha
                if (estado.avisoConflicto) Aviso(stringResource(R.string.ficha_aviso_conflicto))
                TuLocal(ficha, estado.resumen) { onEditar(BloqueFicha.TU_LOCAL) }
                CabeceraTarjeta(stringResource(R.string.ficha_como_hablas),
                    origenDelBloque(ficha, listOf("tonos", "fraseEjemplo"))) { onEditar(BloqueFicha.COMO_HABLAS) }
                Text(ficha.tonos.joinToString(", ").ifEmpty { stringResource(R.string.ficha_sin_tonos) },
                    style = estiloTexto, color = Hielo)
                ficha.fraseEjemplo?.let {
                    Row(Modifier.height(IntrinsicSize.Min)) {
                        Spacer(Modifier.fillMaxHeight().width(3.dp).background(Hielo))
                        Text(stringResource(R.string.ficha_frase_entre_comillas, it), Modifier.padding(start = 12.dp),
                            style = estiloTexto, fontWeight = FontWeight.Bold)
                    }
                }
                HorizontalDivider(color = Capa)
                TarjetaColoresYLetras(ficha)
                HorizontalDivider(color = Capa)
                TarjetaDondeTeEncuentran(ficha.canales)
            }
        }
    }

    // M04 se abre encima de la pantalla con los datos del bloque que se está editando
    val ficha = (estado.pantalla as? PantallaFicha.ConDatos)?.ficha
    val bloque = estado.edicion
    if (ficha != null && bloque != null) {
        EditarFichaDialog(
            bloque = bloque,
            ficha = ficha,
            guardando = estado.guardando,
            error = estado.errorGuardar,
            mensajeApi = estado.mensajeApi,
            onGuardarTuLocal = onGuardarTuLocal,
            onGuardarComoHablas = onGuardarComoHablas,
            onCerrar = onCerrarEdicion
        )
    }
}

@Composable
private fun CabeceraTarjeta(
    titulo: String, origen: Origen?, textoOrigen: String? = null, onEditar: (() -> Unit)? = null
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(titulo, Modifier.weight(1f), style = TituloSeccion)
        (textoOrigen ?: origen?.let { stringResource(nombreDeOrigen(it)) })?.let {
            Text(it, style = estiloAviso, modifier = Modifier.widthIn(max = 110.dp))
        }
        if (onEditar != null) BotonRedondo(R.drawable.ic_lapiz, stringResource(R.string.ficha_editar), onEditar, CampoFondo)
    }
}

@Composable
private fun TuLocal(ficha: Ficha, resumen: ResumenGoogle?, onEditar: () -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Crema)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(ficha.nombre, Modifier.weight(1f), style = TituloSeccion, color = Tinta)
                BotonRedondo(R.drawable.ic_lapiz, stringResource(R.string.ficha_editar), onEditar, CelesteMapa, colorIcono = Tinta)
            }
            Text(ficha.descripcionCorta ?: stringResource(R.string.ficha_sin_descripcion), style = TextoParrafo, color = Tinta)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (resumen != null && !ficha.altaManual) {
                    Icon(painterResource(R.drawable.ic_estrella_llena), null, Modifier.size(18.dp), tint = Tinta)
                    Text(String.format(Locale.forLanguageTag("es"), "%.1f", resumen.valoracion), color = Tinta, fontWeight = FontWeight.Bold)
                    Text(pluralStringResource(R.plurals.ficha_resenas, resumen.numResenas, resumen.numResenas),
                        style = MaterialTheme.typography.bodyMedium, color = Tinta)
                } else {
                    Text(stringResource(if (ficha.altaManual) R.string.ficha_sin_google_manual else R.string.ficha_sin_google),
                        style = MaterialTheme.typography.bodyMedium, color = Tinta)
                }
            }
        }
    }
}

// TUS COLORES Y LETRAS: los círculos de color y las dos tipografías. No se edita (la API aún no lo admite)
@Composable
private fun TarjetaColoresYLetras(ficha: Ficha) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        CabeceraTarjeta(
            titulo = stringResource(R.string.ficha_colores_letras),
            origen = origenDelBloque(ficha, listOf("colores", "tipografias"))
        )
        if (ficha.colores.isEmpty() && ficha.tipografias.isEmpty()) {
            Text(text = stringResource(R.string.ficha_sin_colores), style = estiloAviso)
        }
        if (ficha.colores.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ficha.colores.forEach { CirculoColor(it) }
            }
        }
        ficha.tipografias.forEach { tipografia ->
            Text(text = textoTipografia(tipografia), style = estiloTexto)
        }
    }
}

@Composable
private fun CirculoColor(color: ColorMarca) {
    // El hex ya viene comprobado (#RRGGBB) desde FichaApiModels, así que parseColor no falla
    val relleno = Color(android.graphics.Color.parseColor(color.hex))
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(relleno)
            .border(1.dp, TextoClaro.copy(alpha = 0.12f), CircleShape)
    )
}

// «Títulos · Playfair Display (coincidencia alta)»
@Composable
private fun textoTipografia(tipografia: Tipografia): String {
    val rol = stringResource(if (tipografia.rol == "TITULOS") R.string.ficha_tipografia_titulos else R.string.ficha_tipografia_texto)
    val coincidencia = tipografia.coincidencia ?: return "$rol · ${tipografia.familia}"
    val nivel = stringResource(
        when {
            coincidencia >= 0.8 -> R.string.ficha_coincidencia_alta
            coincidencia >= 0.5 -> R.string.ficha_coincidencia_media
            else -> R.string.ficha_coincidencia_baja
        }
    )
    return "$rol · ${tipografia.familia} ($nivel)"
}

// DÓNDE TE ENCUENTRAN: web, teléfono y redes. Instagram se conectará en el sprint 7
@Composable
private fun TarjetaDondeTeEncuentran(canales: List<Canal>) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        CabeceraTarjeta(
            titulo = stringResource(R.string.ficha_donde_te_encuentran),
            origen = null,
            textoOrigen = textoOrigenesCanales(canales)
        )
        if (canales.isEmpty()) {
            Text(text = stringResource(R.string.ficha_sin_canales), style = estiloAviso)
        }
        canales.forEachIndexed { i, canal ->
            if (i > 0) HorizontalDivider(color = TextoClaro.copy(alpha = 0.07f))
            FilaCanal(canal)
        }
        // Visible pero desactivado hasta el sprint 7
        OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
            Icon(painter = painterResource(R.drawable.ic_instagram), contentDescription = null, modifier = Modifier.size(18.dp))
            Text(
                text = stringResource(R.string.ficha_conectar_instagram),
                modifier = Modifier.padding(start = 8.dp),
                style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
            )
        }
    }
}

@Composable
private fun FilaCanal(canal: Canal) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(painter = painterResource(iconoDeCanal(canal.tipo)), contentDescription = null, tint = Hielo, modifier = Modifier.size(20.dp))
        Text(text = canal.valor, style = estiloTexto, modifier = Modifier.weight(1f))
        // La cuenta de Instagram se ha encontrado, pero todavía no está conectada a Society
        if (canal.tipo == TipoCanal.INSTAGRAM) {
            Text(text = stringResource(R.string.ficha_sin_conectar), style = estiloAviso.copy(fontSize = 12.sp))
        }
    }
}

// «Google y tu web»: de dónde salen los canales, sin repetir
@Composable
private fun textoOrigenesCanales(canales: List<Canal>): String? {
    val nombres = canales.mapNotNull { it.origen }.distinct().mapIndexed { i, origen ->
        // Solo el primero va con mayúscula: «Google y tu web»
        stringResource(if (i == 0) nombreDeOrigen(origen) else nombreDeOrigenMinuscula(origen))
    }
    return when (nombres.size) {
        0 -> null
        1 -> nombres[0]
        else -> stringResource(R.string.ficha_y, nombres.dropLast(1).joinToString(", "), nombres.last())
    }
}

// El texto de error y el botón principal, fuera del scroll
@Composable
private fun PieConfirmar(estado: AsiTeVeInternetUiState, onConfirmar: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val error = estado.errorConfirmar
        if (error != null) {
            Text(
                text = if (error == ErrorGuardar.INVALIDO && estado.mensajeApi != null) estado.mensajeApi
                else stringResource(textoErrorConfirmar(error)),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = estiloAviso.copy(color = Alerta, fontWeight = FontWeight.ExtraBold)
            )
        }
        if (estado.confirmando) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Hielo, modifier = Modifier.size(32.dp))
            }
        } else {
            BotonPrincipal(
                texto = stringResource(R.string.ficha_seguir),
                onClick = onConfirmar,
                enabled = !estado.guardando,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

// No se ha podido cargar la ficha: el motivo y «Reintentar»
@Composable
private fun PanelError(noEncontrado: Boolean, onReintentar: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(if (noEncontrado) R.string.ficha_error_no_encontrado else R.string.ficha_error_cargar),
            style = estiloTexto
        )
        BotonPrincipal(texto = stringResource(R.string.ficha_reintentar), onClick = onReintentar, modifier = Modifier.fillMaxWidth())
    }
}

// El origen que se enseña en un bloque: si el usuario cambió algún campo, «Tú»; si no, el del primer campo
private fun origenDelBloque(ficha: Ficha, campos: List<String>): Origen? {
    val origenes = campos.mapNotNull { ficha.origenPorCampo[it] }
    return if (Origen.USUARIO in origenes) Origen.USUARIO else origenes.firstOrNull()
}

@StringRes
private fun nombreDeOrigen(origen: Origen): Int = when (origen) {
    Origen.GOOGLE -> R.string.ficha_origen_google
    Origen.WEB -> R.string.ficha_origen_web
    Origen.INSTAGRAM -> R.string.ficha_origen_instagram
    Origen.IA -> R.string.ficha_origen_ia
    Origen.USUARIO -> R.string.ficha_origen_usuario
}

// Igual, pero para ir detrás de «y»: «Google y tu web»
@StringRes
private fun nombreDeOrigenMinuscula(origen: Origen): Int = when (origen) {
    Origen.WEB -> R.string.ficha_origen_web_minuscula
    Origen.USUARIO -> R.string.ficha_origen_usuario_minuscula
    else -> nombreDeOrigen(origen) // Google, Instagram e IA son nombres propios
}

@DrawableRes
private fun iconoDeCanal(tipo: TipoCanal): Int = when (tipo) {
    TipoCanal.WEB -> R.drawable.ic_globo
    TipoCanal.INSTAGRAM, TipoCanal.TIKTOK -> R.drawable.ic_instagram
    TipoCanal.WHATSAPP, TipoCanal.TELEFONO -> R.drawable.ic_telefono
}

@StringRes
private fun textoErrorConfirmar(error: ErrorGuardar): Int = when (error) {
    ErrorGuardar.SIN_TONOS -> R.string.ficha_error_sin_tonos
    ErrorGuardar.CONFLICTO -> R.string.ficha_error_conflicto
    ErrorGuardar.INVALIDO -> R.string.ficha_error_invalido
    ErrorGuardar.CONEXION -> R.string.ficha_error_conexion
}

private val fichaDeEjemplo = Ficha(
    nombre = "Bar El Boquerón Dorado",
    descripcionCorta = "Pescaíto frito y tapas de toda la vida en el centro de Málaga.",
    tonos = listOf("Cercano", "Tradicional", "Apetitoso"),
    fraseEjemplo = "¡Hoy hay boquerones recién traídos de la lonja!",
    colores = listOf(ColorMarca("#1F4E79"), ColorMarca("#F5C518"), ColorMarca("#FFFFFF")),
    tipografias = listOf(Tipografia("TITULOS", "Playfair Display", 0.9), Tipografia("TEXTO", "Nunito", null)),
    canales = listOf(
        Canal(TipoCanal.WEB, "elboquerondorado.es", Origen.GOOGLE),
        Canal(TipoCanal.TELEFONO, "952 00 00 00", Origen.GOOGLE),
        Canal(TipoCanal.INSTAGRAM, "@elboquerondorado", Origen.WEB)
    ),
    origenPorCampo = mapOf("nombre" to Origen.GOOGLE, "descripcionCorta" to Origen.GOOGLE, "tonos" to Origen.IA, "colores" to Origen.WEB),
    version = 1,
    altaManual = false
)

@Preview(showBackground = true, name = "Con datos", heightDp = 1170, widthDp = 390)
@Composable
private fun PreviewConDatos() {
    AsiTeVeInternetScreen(
        estado = AsiTeVeInternetUiState(
            pantalla = PantallaFicha.ConDatos(fichaDeEjemplo),
            resumen = ResumenGoogle(valoracion = 4.8, numResenas = 695)
        ),
        onVolver = null, onReintentar = {}, onEditar = {}, onCerrarEdicion = {},
        onGuardarTuLocal = { _, _ -> }, onGuardarComoHablas = { _, _ -> }, onConfirmar = {}
    )
}

@Preview(showBackground = true, name = "Error", heightDp = 844, widthDp = 390)
@Composable
private fun PreviewError() {
    AsiTeVeInternetScreen(
        estado = AsiTeVeInternetUiState(pantalla = PantallaFicha.Error(noEncontrado = false)),
        onVolver = null, onReintentar = {}, onEditar = {}, onCerrarEdicion = {},
        onGuardarTuLocal = { _, _ -> }, onGuardarComoHablas = { _, _ -> }, onConfirmar = {}
    )
}
