package com.alanturing.society.feature.crearcontenidograph.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.*
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alanturing.society.R
import com.alanturing.society.feature.crearcontenidograph.model.*
import com.alanturing.society.ui.component.*
import com.alanturing.society.ui.theme.*

internal val formaTarjeta = RoundedCornerShape(20.dp)
internal val estiloEtiqueta = TituloSeccion.copy(fontSize = 20.sp)
internal val estiloTexto = TextoParrafo.copy(color = TextoClaro)
internal val estiloAviso = TextoParrafo.copy(fontSize = 14.sp, lineHeight = 19.sp)

@Composable
fun CrearContenidoScreen(
    estado: CrearContenidoUiState,
    onVolver: () -> Unit,
    onFormato: (Formato) -> Unit,
    onIdea: (String) -> Unit,
    onTipo: (TipoPieza) -> Unit,
    onCondiciones: (Condiciones) -> Unit,
    onSiguiente: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borrador = estado.borrador
    val errores = estado.erroresIdea

    PantallaSociety(
        stringResource(R.string.crear_titulo), R.drawable.escena_claqueta, onVolver, modifier,
        pasos = { SelectorPasos(0) },
        pie = { BotonPrincipal(stringResource(R.string.crear_siguiente_estetica), onSiguiente) }
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Formato.entries.forEach { formato ->
                TarjetaFormato(formato, formato == borrador.formato, { onFormato(formato) }, Modifier.weight(1f))
            }
        }
        if (errores.formato != null) TextoError(stringResource(R.string.crear_error_formato))
        Column {
            Campo(
                borrador.idea, onIdea, stringResource(R.string.crear_idea),
                error = when (errores.idea) {
                    ErrorIdea.OBLIGATORIO -> stringResource(R.string.crear_error_idea_vacia)
                    ErrorIdea.CORTA -> stringResource(R.string.crear_error_idea_corta, IDEA_MIN)
                    null -> null
                },
                ejemplo = stringResource(R.string.crear_idea_ayuda), lineas = 3,
                teclado = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
            )
            Text(stringResource(R.string.crear_contador, borrador.idea.length, IDEA_MAX),
                Modifier.align(Alignment.End), style = estiloAviso)
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.crear_tipo), style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TipoPieza.entries.forEach { tipo ->
                    Opcion(stringResource(nombreDeTipo(tipo)), tipo == borrador.tipo) { onTipo(tipo) }
                }
            }
            if (errores.tipo != null) TextoError(stringResource(R.string.crear_error_tipo))
        }
        if (borrador.tipo?.pideCondiciones == true) {
            val datos = borrador.condiciones
            Text(stringResource(R.string.crear_condiciones), style = estiloEtiqueta)
            Text(stringResource(R.string.crear_condiciones_ayuda), style = estiloAviso)
            Campo(datos.precio, { onCondiciones(datos.copy(precio = it)) }, stringResource(R.string.crear_precio))
            Campo(datos.fechas, { onCondiciones(datos.copy(fechas = it)) }, stringResource(R.string.crear_fechas))
            Campo(datos.limites, { onCondiciones(datos.copy(limites = it)) }, stringResource(R.string.crear_limites))
            if (errores.condiciones != null) TextoError(stringResource(R.string.crear_error_condiciones))
        }
    }
}

@Composable
internal fun SelectorPasos(pasoActual: Int) {
    val pasos = listOf(R.string.crear_paso_idea, R.string.crear_paso_estetica, R.string.crear_paso_local)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        pasos.forEachIndexed { i, paso ->
            Column(Modifier.weight(1f).semantics { selected = i == pasoActual },
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text(stringResource(paso), style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (i == pasoActual) FontWeight.Black else FontWeight.Medium)
                Spacer(Modifier.height(6.dp))
                Spacer(Modifier.fillMaxWidth().height(3.dp).background(
                    when { i == pasoActual -> Limon; i < pasoActual -> AzulBoton; else -> CampoBorde },
                    CircleShape
                ))
            }
        }
    }
}

@Composable
internal fun TextoError(texto: String) {
    Text(texto, color = Alerta, style = estiloAviso)
}

@Composable
private fun TarjetaFormato(formato: Formato, elegido: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val carrusel = formato == Formato.CARRUSEL
    val tinta = if (elegido) Tinta else TextoClaro
    Column(modifier.clip(formaTarjeta).background(if (elegido) Hielo else CampoFondo)
        .selectable(elegido, role = Role.RadioButton, onClick = onClick).padding(12.dp)) {
        Box(Modifier.fillMaxWidth().height(85.dp), contentAlignment = Alignment.Center) {
            val foto = if (carrusel) R.drawable.foto_boquerones else R.drawable.foto_terraza
            repeat(if (carrusel) 3 else 1) { i ->
                val giro = if (carrusel) 8f - i * 7f else 9f
                Image(painterResource(foto), null,
                    Modifier.rotate(giro).size(if (carrusel) 82.dp else 52.dp, 72.dp)
                        .clip(RoundedCornerShape(12.dp)).border(3.dp, Crema, RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop)
            }
            if (elegido) Icon(painterResource(R.drawable.ic_tick), null,
                Modifier.align(Alignment.TopEnd).size(26.dp).background(AzulBoton, CircleShape).padding(5.dp), tint = Crema)
        }
        Text(stringResource(if (carrusel) R.string.crear_carrusel else R.string.crear_historia),
            style = estiloEtiqueta, color = tinta)
        Text(stringResource(if (carrusel) R.string.crear_carrusel_detalle else R.string.crear_historia_detalle),
            style = MaterialTheme.typography.bodyMedium, color = tinta)
    }
}

@StringRes
private fun nombreDeTipo(tipo: TipoPieza): Int = when (tipo) {
    TipoPieza.PLATO_ESTRELLA -> R.string.crear_tipo_plato_estrella
    TipoPieza.NOVEDAD -> R.string.crear_tipo_novedad
    TipoPieza.OFERTA -> R.string.crear_tipo_oferta
    TipoPieza.EVENTO -> R.string.crear_tipo_evento
}

@Preview(showBackground = true, name = "Oferta sin condiciones", heightDp = 1000, widthDp = 390)
@Composable
private fun PreviewOfertaSinCondiciones() {
    val borrador = Borrador(formato = Formato.CARRUSEL, idea = "2x1 en cañas", tipo = TipoPieza.OFERTA)
    CrearContenidoScreen(
        estado = CrearContenidoUiState(borrador = borrador, erroresIdea = borrador.validarIdea()),
        onVolver = {}, onFormato = {}, onIdea = {}, onTipo = {}, onCondiciones = {}, onSiguiente = {}
    )
}
