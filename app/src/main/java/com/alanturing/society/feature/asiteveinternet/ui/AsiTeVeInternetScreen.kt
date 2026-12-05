package com.alanturing.society.feature.asiteveinternet.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alanturing.society.R
import com.alanturing.society.feature.asiteveinternet.model.Canal
import com.alanturing.society.feature.asiteveinternet.model.ColorMarca
import com.alanturing.society.feature.asiteveinternet.model.Ficha
import com.alanturing.society.feature.asiteveinternet.model.Origen
import com.alanturing.society.feature.asiteveinternet.model.ResumenGoogle
import com.alanturing.society.feature.asiteveinternet.model.TipoCanal
import com.alanturing.society.feature.asiteveinternet.model.Tipografia
import com.alanturing.society.feature.asiteveinternet.ui.component.EditarFichaDialog
import com.alanturing.society.ui.component.BotonCristal
import com.alanturing.society.ui.component.PantallaAlta
import com.alanturing.society.ui.theme.Alerta
import com.alanturing.society.ui.theme.AmarilloInterfaz
import com.alanturing.society.ui.theme.AzulInterfaz
import com.alanturing.society.ui.theme.DynaPuff
import com.alanturing.society.ui.theme.Nunito
import com.alanturing.society.ui.theme.TextoSecundario
import com.alanturing.society.ui.theme.TextoTerciario
import com.alanturing.society.ui.theme.TintaInterfaz
import java.util.Locale

// Las tarjetas blancas de la hoja, igual que en 03 · Análisis
private val formaTarjeta = RoundedCornerShape(20.dp)

private fun Modifier.tarjetaBlanca(): Modifier = this
    .fillMaxWidth()
    .clip(formaTarjeta)
    .background(Color.White.copy(alpha = 0.85f))
    .border(1.dp, Color.White, formaTarjeta)

// Estilos de texto que se repiten en las tarjetas
private val estiloEtiqueta = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 12.sp, letterSpacing = 1.sp, color = TextoTerciario)
private val estiloTexto = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, color = TextoSecundario)
private val estiloAviso = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 18.sp, color = TextoTerciario)

/**
 * Pantalla 04 · Así te ve internet, según el Figma: la ficha que ha montado el análisis,
 * en cinco tarjetas. Cada tarjeta dice de dónde sale el dato (Google, Tu web, IA o Tú) y las
 * que se pueden cambiar llevan un lápiz que abre el modal M04. «Todo correcto, seguir»
 * confirma la ficha. Aquí no hay mascota: la ficha necesita el sitio.
 */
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
    PantallaAlta(
        titulo = stringResource(R.string.ficha_titulo),
        tituloAzul = stringResource(R.string.ficha_titulo_azul),
        mascota = null,
        onVolver = onVolver,
        modifier = modifier
    ) {
        when (val pantalla = estado.pantalla) {
            PantallaFicha.Cargando -> Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AzulInterfaz)
            }
            is PantallaFicha.Error -> PanelError(noEncontrado = pantalla.noEncontrado, onReintentar = onReintentar)
            is PantallaFicha.ConDatos -> {
                // Las tarjetas se desplazan; el botón amarillo se queda siempre abajo
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(text = stringResource(R.string.ficha_texto), style = estiloTexto.copy(fontSize = 15.sp))
                    if (estado.avisoConflicto) {
                        Text(text = stringResource(R.string.ficha_aviso_conflicto), style = estiloAviso.copy(color = Alerta))
                    }
                    TarjetaTuLocal(pantalla.ficha, onEditar = { onEditar(BloqueFicha.TU_LOCAL) })
                    TarjetaValoracion(estado.resumen, pantalla.ficha.altaManual)
                    TarjetaComoHablas(pantalla.ficha, onEditar = { onEditar(BloqueFicha.COMO_HABLAS) })
                    TarjetaColoresYLetras(pantalla.ficha)
                    TarjetaDondeTeEncuentran(pantalla.ficha.canales)
                }
                PieConfirmar(estado, onConfirmar)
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

// La cabecera de cada tarjeta: el nombre en mayúsculas, de dónde sale y, si se puede cambiar, el lápiz
@Composable
private fun CabeceraTarjeta(
    titulo: String,
    origen: Origen?,
    onEditar: (() -> Unit)? = null,
    textoOrigen: String? = null
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(text = titulo.uppercase(), style = estiloEtiqueta, modifier = Modifier.weight(1f))
        when {
            textoOrigen != null -> Text(text = textoOrigen, style = estiloAviso.copy(fontSize = 12.sp))
            origen != null -> ChipOrigen(origen)
        }
        if (onEditar != null) {
            IconButton(onClick = onEditar, modifier = Modifier.size(36.dp)) {
                Icon(
                    painter = painterResource(R.drawable.ic_lapiz),
                    contentDescription = stringResource(R.string.ficha_editar),
                    tint = AzulInterfaz,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

// La etiqueta pequeña con el icono y el origen: «Google», «Tu web», «IA» o «Tú»
@Composable
private fun ChipOrigen(origen: Origen) {
    val color = if (origen == Origen.USUARIO) AzulInterfaz else TextoTerciario
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.10f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(painter = painterResource(iconoDeOrigen(origen)), contentDescription = null, tint = color, modifier = Modifier.size(12.dp))
        Text(
            text = stringResource(nombreDeOrigen(origen)),
            style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = color)
        )
    }
}

// TU LOCAL: el nombre grande en DynaPuff y la descripción corta
@Composable
private fun TarjetaTuLocal(ficha: Ficha, onEditar: () -> Unit) {
    Column(modifier = Modifier.tarjetaBlanca().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        CabeceraTarjeta(
            titulo = stringResource(R.string.ficha_tu_local),
            origen = origenDelBloque(ficha, listOf("nombre", "descripcionCorta")),
            onEditar = onEditar
        )
        Text(
            text = ficha.nombre,
            style = TextStyle(fontFamily = DynaPuff, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 28.sp, color = TintaInterfaz)
        )
        Text(
            text = ficha.descripcionCorta ?: stringResource(R.string.ficha_sin_descripcion),
            style = if (ficha.descripcionCorta != null) estiloTexto else estiloAviso
        )
    }
}

// VALORACIÓN: la nota de Google Maps en vivo, con estrellas y número de reseñas
@Composable
private fun TarjetaValoracion(resumen: ResumenGoogle?, altaManual: Boolean) {
    Column(modifier = Modifier.tarjetaBlanca().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        CabeceraTarjeta(
            titulo = stringResource(R.string.ficha_valoracion),
            origen = null,
            textoOrigen = stringResource(R.string.ficha_google_en_vivo)
        )
        if (resumen == null) {
            // Un alta a mano no tiene ficha de Google; si no, Google no ha respondido
            Text(
                text = stringResource(if (altaManual) R.string.ficha_sin_google_manual else R.string.ficha_sin_google),
                style = estiloAviso
            )
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                // 4.8 → «4,8», como se escribe en español
                Text(
                    text = String.format(Locale.forLanguageTag("es-ES"), "%.1f", resumen.valoracion),
                    style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 34.sp, color = TintaInterfaz)
                )
                Estrellas(resumen.valoracion)
            }
            Text(
                text = pluralStringResource(R.plurals.ficha_resenas, resumen.numResenas, resumen.numResenas),
                style = estiloAviso
            )
        }
    }
}

// Cinco estrellas: llenas hasta la nota redondeada y el resto en gris claro
@Composable
private fun Estrellas(valoracion: Double) {
    val llenas = Math.round(valoracion).toInt()
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        for (i in 1..5) {
            Icon(
                painter = painterResource(R.drawable.ic_estrella),
                contentDescription = null,
                tint = if (i <= llenas) AmarilloInterfaz else TintaInterfaz.copy(alpha = 0.15f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

// CÓMO HABLAS: los tonos en chips y la frase de ejemplo
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TarjetaComoHablas(ficha: Ficha, onEditar: () -> Unit) {
    Column(modifier = Modifier.tarjetaBlanca().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        CabeceraTarjeta(
            titulo = stringResource(R.string.ficha_como_hablas),
            origen = origenDelBloque(ficha, listOf("tonos", "fraseEjemplo")),
            onEditar = onEditar
        )
        if (ficha.tonos.isEmpty()) {
            Text(text = stringResource(R.string.ficha_sin_tonos), style = estiloAviso)
        } else {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ficha.tonos.forEach { tono ->
                    Text(
                        text = tono,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(AzulInterfaz.copy(alpha = 0.10f))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = AzulInterfaz)
                    )
                }
            }
        }
        if (ficha.fraseEjemplo != null) {
            Text(text = stringResource(R.string.ficha_frase_ejemplo), style = estiloAviso)
            Text(
                text = stringResource(R.string.ficha_frase_entre_comillas, ficha.fraseEjemplo),
                style = estiloTexto.copy(fontWeight = FontWeight.ExtraBold, color = TintaInterfaz)
            )
        }
    }
}

// TUS COLORES Y LETRAS: los círculos de color y las dos tipografías. No se edita (la API aún no lo admite)
@Composable
private fun TarjetaColoresYLetras(ficha: Ficha) {
    Column(modifier = Modifier.tarjetaBlanca().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        CabeceraTarjeta(
            titulo = stringResource(R.string.ficha_colores_letras),
            origen = origenDelBloque(ficha, listOf("colores", "tipografias"))
        )
        if (ficha.colores.isEmpty() && ficha.tipografias.isEmpty()) {
            Text(text = stringResource(R.string.ficha_sin_colores), style = estiloAviso)
        }
        if (ficha.colores.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
            .border(1.dp, TintaInterfaz.copy(alpha = 0.12f), CircleShape)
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
    Column(modifier = Modifier.tarjetaBlanca().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        CabeceraTarjeta(
            titulo = stringResource(R.string.ficha_donde_te_encuentran),
            origen = null,
            textoOrigen = textoOrigenesCanales(canales)
        )
        if (canales.isEmpty()) {
            Text(text = stringResource(R.string.ficha_sin_canales), style = estiloAviso)
        }
        canales.forEachIndexed { i, canal ->
            if (i > 0) HorizontalDivider(color = TintaInterfaz.copy(alpha = 0.07f))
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
        Icon(painter = painterResource(iconoDeCanal(canal.tipo)), contentDescription = null, tint = AzulInterfaz, modifier = Modifier.size(20.dp))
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

// El texto de error y el botón amarillo, fuera del scroll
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
                CircularProgressIndicator(color = AzulInterfaz, modifier = Modifier.size(32.dp))
            }
        } else {
            BotonCristal(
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
    Column(modifier = Modifier.tarjetaBlanca().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(if (noEncontrado) R.string.ficha_error_no_encontrado else R.string.ficha_error_cargar),
            style = estiloTexto
        )
        BotonCristal(texto = stringResource(R.string.ficha_reintentar), onClick = onReintentar, modifier = Modifier.fillMaxWidth())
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
private fun iconoDeOrigen(origen: Origen): Int = when (origen) {
    Origen.GOOGLE -> R.drawable.ic_pin
    Origen.WEB -> R.drawable.ic_globo
    Origen.INSTAGRAM -> R.drawable.ic_instagram
    Origen.IA -> R.drawable.ic_destello
    Origen.USUARIO -> R.drawable.ic_lapiz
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
