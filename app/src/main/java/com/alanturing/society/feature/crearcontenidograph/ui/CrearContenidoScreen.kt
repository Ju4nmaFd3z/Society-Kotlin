package com.alanturing.society.feature.crearcontenidograph.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alanturing.society.R
import com.alanturing.society.feature.crearcontenidograph.model.Borrador
import com.alanturing.society.feature.crearcontenidograph.model.Condiciones
import com.alanturing.society.feature.crearcontenidograph.model.Formato
import com.alanturing.society.feature.crearcontenidograph.model.TipoPieza
import com.alanturing.society.core.ui.component.BotonCristal
import com.alanturing.society.core.ui.component.PantallaAlta
import com.alanturing.society.core.ui.theme.Alerta
import com.alanturing.society.core.ui.theme.AzulInterfaz
import com.alanturing.society.core.ui.theme.Nunito
import com.alanturing.society.core.ui.theme.TextoSecundario
import com.alanturing.society.core.ui.theme.TextoTerciario
import com.alanturing.society.core.ui.theme.TintaInterfaz

// Estilos y piezas que comparten 06 y 07
internal val formaTarjeta = RoundedCornerShape(20.dp)
internal val estiloEtiqueta = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 12.sp, letterSpacing = 1.sp, color = TextoTerciario)
internal val estiloTexto = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, color = TextoSecundario)
internal val estiloAviso = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 18.sp, color = TextoTerciario)

internal fun Modifier.tarjetaBlanca(): Modifier = this
    .fillMaxWidth()
    .clip(formaTarjeta)
    .background(Color.White.copy(alpha = 0.85f))
    .border(1.dp, Color.White, formaTarjeta)

// Pantalla 06 · Crear contenido: formato, idea, tipo y condiciones. No llama a la API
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

    PantallaAlta(
        titulo = stringResource(R.string.crear_titulo),
        tituloAzul = stringResource(R.string.crear_titulo_azul),
        mascota = R.drawable.mascota_lapiz,
        onVolver = onVolver,
        modifier = modifier
    ) {
        SelectorPasos(pasoActual = 0)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(stringResource(R.string.crear_formato).uppercase(), style = estiloEtiqueta)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Formato.entries.forEach { formato ->
                    TarjetaFormato(
                        formato = formato,
                        elegido = formato == borrador.formato,
                        onClick = { onFormato(formato) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            errores.formato?.let { TextoError(stringResource(R.string.crear_error_formato)) }

            Text(stringResource(R.string.crear_idea).uppercase(), style = estiloEtiqueta)
            CampoIdea(idea = borrador.idea, error = errores.idea, onIdea = onIdea)

            Text(stringResource(R.string.crear_tipo).uppercase(), style = estiloEtiqueta)
            SelectorTipo(elegido = borrador.tipo, onTipo = onTipo)
            errores.tipo?.let { TextoError(stringResource(R.string.crear_error_tipo)) }

            if (borrador.tipo?.pideCondiciones == true) {
                BloqueCondiciones(condiciones = borrador.condiciones, conError = errores.condiciones != null, onCondiciones = onCondiciones)
            }
        }

        BotonCristal(
            texto = stringResource(R.string.crear_siguiente_estetica),
            onClick = onSiguiente,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
internal fun SelectorPasos(pasoActual: Int) {
    val pasos = listOf(R.string.crear_paso_idea, R.string.crear_paso_estetica, R.string.crear_paso_local)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        pasos.forEachIndexed { i, paso ->
            val actual = i == pasoActual
            Text(
                text = stringResource(paso),
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50))
                    .background(if (actual) AzulInterfaz else Color.White.copy(alpha = 0.6f))
                    .padding(vertical = 8.dp),
                textAlign = TextAlign.Center,
                style = TextStyle(
                    fontFamily = Nunito,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    color = when {
                        actual -> Color.White
                        i < pasoActual -> AzulInterfaz
                        else -> TextoTerciario
                    }
                )
            )
        }
    }
}

@Composable
internal fun TextoError(texto: String) {
    Text(texto, style = estiloAviso.copy(color = Alerta, fontWeight = FontWeight.ExtraBold))
}

@Composable
private fun TarjetaFormato(formato: Formato, elegido: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val (nombre, detalle) = when (formato) {
        Formato.CARRUSEL -> R.string.crear_carrusel to R.string.crear_carrusel_detalle
        Formato.HISTORIA -> R.string.crear_historia to R.string.crear_historia_detalle
    }
    Column(
        modifier = modifier
            .clip(formaTarjeta)
            .background(Color.White.copy(alpha = 0.85f))
            .border(if (elegido) 2.dp else 1.dp, if (elegido) AzulInterfaz else Color.White, formaTarjeta)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = stringResource(nombre),
            style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 16.sp, color = if (elegido) AzulInterfaz else TintaInterfaz)
        )
        Text(text = stringResource(detalle), style = estiloAviso)
    }
}

@Composable
private fun CampoIdea(idea: String, error: ErrorIdea?, onIdea: (String) -> Unit) {
    OutlinedTextField(
        value = idea,
        onValueChange = onIdea,
        placeholder = { Text(stringResource(R.string.crear_idea_ayuda)) },
        isError = error != null,
        supportingText = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = when (error) {
                        ErrorIdea.OBLIGATORIO -> stringResource(R.string.crear_error_idea_vacia)
                        ErrorIdea.CORTA -> stringResource(R.string.crear_error_idea_corta, IDEA_MIN)
                        null -> ""
                    },
                    modifier = Modifier.weight(1f)
                )
                Text(stringResource(R.string.crear_contador, idea.length, IDEA_MAX))
            }
        },
        minLines = 3,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        modifier = Modifier.fillMaxWidth()
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SelectorTipo(elegido: TipoPieza?, onTipo: (TipoPieza) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TipoPieza.entries.forEach { tipo ->
            FilterChip(
                selected = tipo == elegido,
                onClick = { onTipo(tipo) },
                label = { Text(stringResource(nombreDeTipo(tipo))) }
            )
        }
    }
}

@Composable
private fun BloqueCondiciones(condiciones: Condiciones, conError: Boolean, onCondiciones: (Condiciones) -> Unit) {
    Column(modifier = Modifier.tarjetaBlanca().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.crear_condiciones).uppercase(), style = estiloEtiqueta)
        Text(stringResource(R.string.crear_condiciones_ayuda), style = estiloAviso)
        CampoCondicion(condiciones.precio, R.string.crear_precio, conError) { onCondiciones(condiciones.copy(precio = it)) }
        CampoCondicion(condiciones.fechas, R.string.crear_fechas, conError) { onCondiciones(condiciones.copy(fechas = it)) }
        CampoCondicion(condiciones.limites, R.string.crear_limites, conError) { onCondiciones(condiciones.copy(limites = it)) }
        if (conError) TextoError(stringResource(R.string.crear_error_condiciones))
    }
}

@Composable
private fun CampoCondicion(valor: String, @StringRes etiqueta: Int, conError: Boolean, onCambio: (String) -> Unit) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(stringResource(etiqueta)) },
        isError = conError,
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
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
