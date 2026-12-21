package com.alanturing.society.feature.empezamos.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alanturing.society.R
import com.alanturing.society.ui.component.BotonRedondo
import com.alanturing.society.ui.theme.AzulBoton
import com.alanturing.society.ui.theme.Crema
import com.alanturing.society.ui.theme.Nunito
import com.alanturing.society.ui.theme.Tinta

// La API de búsqueda acepta de 3 a 100 caracteres
private const val MIN_CARACTERES = 3
private const val MAX_CARACTERES = 100

// Barra crema con la lupa, lo que se escribe y el botón azul de buscar
@Composable
fun BuscadorLocales(
    texto: String,
    cambioTexto: (String) -> Unit, // Función que recibe un string y no devuelve nada
    buscar: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val puedeBuscar = texto.trim().length >= MIN_CARACTERES // trim para que "   " no cuente como texto
    val etiqueta = stringResource(R.string.empezamos_buscador)
    val foco = LocalFocusManager.current
    fun enviar() {
        if (!puedeBuscar) return
        foco.clearFocus()
        buscar(texto.trim())
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 62.dp)
            .shadow(10.dp, CircleShape, ambientColor = Color(0x33000000), spotColor = Color(0x33000000))
            .background(Crema, CircleShape)
            .padding(start = 18.dp, end = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(painterResource(R.drawable.ic_buscar), contentDescription = null, tint = Tinta, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(12.dp))
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (texto.isEmpty()) {
                Text(etiqueta, style = estiloBusqueda.copy(color = Color(0xFF555555)))
            }
            BasicTextField(
                value = texto,
                onValueChange = { cambioTexto(it.take(MAX_CARACTERES)) }, // si se pega un texto largo, se recorta
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).semantics { contentDescription = etiqueta },
                singleLine = true,
                decorationBox = { campo ->
                    Box(Modifier.fillMaxWidth().heightIn(min = 48.dp), contentAlignment = Alignment.CenterStart) { campo() }
                },
                textStyle = estiloBusqueda,
                cursorBrush = SolidColor(Tinta),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search), // la lupa del teclado del móvil
                keyboardActions = KeyboardActions(
                    onSearch = { enviar() }
                )
            )
        }
        Spacer(Modifier.width(12.dp))
        BotonRedondo(
            icono = R.drawable.ic_siguiente,
            descripcion = stringResource(R.string.empezamos_buscar),
            onClick = ::enviar,
            fondo = AzulBoton,
            enabled = puedeBuscar
        )
    }
}

private val estiloBusqueda = TextStyle(fontFamily = Nunito, fontWeight = FontWeight(800), fontSize = 16.sp, color = Tinta)
