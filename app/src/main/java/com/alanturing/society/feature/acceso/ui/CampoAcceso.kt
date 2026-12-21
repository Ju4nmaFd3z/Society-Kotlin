package com.alanturing.society.feature.acceso.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alanturing.society.R
import com.alanturing.society.ui.theme.CampoBorde
import com.alanturing.society.ui.theme.CampoEjemplo
import com.alanturing.society.ui.theme.CampoFondo
import com.alanturing.society.ui.theme.Celeste
import com.alanturing.society.ui.theme.Nunito
import com.alanturing.society.ui.theme.TextoEtiqueta

/**
 * Campo de texto oscuro con la etiqueta dentro, encima de lo que se escribe.
 * Con [contrasena] = true oculta las letras y muestra un ojo para verlas.
 */
@Composable
internal fun CampoAcceso(
    etiqueta: String,
    valor: String,
    onValor: (String) -> Unit,
    ejemplo: String,
    modifier: Modifier = Modifier,
    contrasena: Boolean = false
) {
    var oculta by remember { mutableStateOf(true) }
    val interaccion = remember { MutableInteractionSource() }
    val enfocado by interaccion.collectIsFocusedAsState()
    val forma = RoundedCornerShape(17.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 65.dp)
            .background(CampoFondo, forma)
            // Al escribir, el borde se ilumina en celeste
            .border(if (enfocado) 2.dp else 1.dp, if (enfocado) Celeste else CampoBorde, forma)
    ) {
        BasicTextField(
            value = valor,
            onValueChange = onValor,
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = etiqueta },
            singleLine = true,
            textStyle = estiloEscrito,
            cursorBrush = SolidColor(Color.White),
            interactionSource = interaccion,
            keyboardOptions = KeyboardOptions(
                keyboardType = if (contrasena) KeyboardType.Password else KeyboardType.Email,
                imeAction = if (contrasena) ImeAction.Done else ImeAction.Next
            ),
            visualTransformation = if (contrasena && oculta) PasswordVisualTransformation() else VisualTransformation.None,
            decorationBox = { entrada ->
                Column(
                    modifier = Modifier
                        .heightIn(min = 65.dp)
                        .padding(start = 16.dp, top = 11.dp, bottom = 9.dp, end = if (contrasena) 56.dp else 16.dp)
                ) {
                    Text(etiqueta, style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight(700), fontSize = 13.sp, color = TextoEtiqueta))
                    Box(modifier = Modifier.heightIn(min = 25.dp), contentAlignment = Alignment.CenterStart) {
                        if (valor.isEmpty()) {
                            Text(ejemplo, style = estiloEscrito.copy(fontWeight = FontWeight(500), color = CampoEjemplo))
                        }
                        entrada()
                    }
                }
            }
        )
        if (contrasena) {
            IconButton(
                onClick = { oculta = !oculta },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 6.dp, bottom = 8.dp)
                    .size(48.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_ver),
                    contentDescription = if (oculta) "Mostrar contraseña" else "Ocultar contraseña",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

private val estiloEscrito = TextStyle(fontFamily = Nunito, fontWeight = FontWeight(650), fontSize = 16.sp, color = Color.White)
