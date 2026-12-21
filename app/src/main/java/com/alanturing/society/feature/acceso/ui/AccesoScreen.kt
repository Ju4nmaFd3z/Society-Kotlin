package com.alanturing.society.feature.acceso.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.alanturing.society.R
import com.alanturing.society.feature.acceso.model.ErrorAcceso
import com.alanturing.society.ui.component.Aviso
import com.alanturing.society.ui.component.BotonPrincipal
import com.alanturing.society.ui.component.BotonRedondo
import com.alanturing.society.ui.component.BotonTexto
import com.alanturing.society.ui.component.MarcaSociety
import com.alanturing.society.ui.component.Casilla
import com.alanturing.society.ui.component.EstadoOcupado
import com.alanturing.society.ui.component.PreguntaConEnlace
import com.alanturing.society.ui.theme.Celeste
import com.alanturing.society.ui.theme.DynaPuff
import com.alanturing.society.ui.theme.Hoja
import com.alanturing.society.ui.theme.SocietyTheme
import com.alanturing.society.ui.theme.TextoClaro

// Los dos modos de la pantalla. (Registro o login)
enum class ModoAcceso { CREAR_CUENTA, INICIAR_SESION }

@Composable
fun AccesoScreen(
    estado: AccesoUiState,
    onContinuar: (creando: Boolean, email: String, password: String) -> Unit,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
    empiezaIniciandoSesion: Boolean = false // «Ya tengo cuenta» abre la pantalla en iniciar sesión
) {
    // Compose redibuja la pantalla al cambiar el estado. rememberSaveable conserva el valor al rotar el móvil.
    var modo by rememberSaveable {
        mutableStateOf(if (empiezaIniciandoSesion) ModoAcceso.INICIAR_SESION else ModoAcceso.CREAR_CUENTA)
    }
    val creando = modo == ModoAcceso.CREAR_CUENTA

    var aceptaTerminos by rememberSaveable { mutableStateOf(false) }
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    // Comprueba si los campos están rellenos y se han aceptado los términos
    val esValido = email.isNotBlank() && password.isNotBlank() && (aceptaTerminos || !creando)
    val enviando = estado == AccesoUiState.Enviando

    BoxWithConstraints(modifier = modifier.fillMaxSize().background(Hoja)) {
        val cw = maxWidth / 100
        val alturaIlustracion = (maxHeight * 0.46f).coerceIn(cw * 78, cw * 103)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
        ) {
            Ilustracion(creando = creando, altura = alturaIlustracion, cw = cw, onVolver = onVolver)

            // Hoja oscura que sube 30 dp sobre la ilustración
            Column(
                modifier = Modifier
                    .offset(y = (-30).dp)
                    .background(Hoja, RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp))
                    .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 16.dp)
                    .navigationBarsPadding()
            ) {
                Text(
                    text = if (creando) "Crear cuenta" else "Iniciar sesión",
                    modifier = Modifier.padding(bottom = 20.dp),
                    style = TextStyle(
                        fontFamily = DynaPuff,
                        fontWeight = FontWeight(520),
                        fontSize = (cw * 8).value.sp,
                        lineHeight = 1.08.em,
                        letterSpacing = (-0.015).em,
                        color = TextoClaro
                    )
                )

                if (estado is AccesoUiState.Error) {
                    Aviso(texto = mensajeDe(estado.error), modifier = Modifier.padding(bottom = 14.dp))
                }

                CampoAcceso(
                    etiqueta = "Correo electrónico",
                    valor = email,
                    onValor = { email = it },
                    ejemplo = "hola@ejemplo.com"
                )
                Spacer(Modifier.height(14.dp))
                CampoAcceso(
                    etiqueta = "Contraseña",
                    valor = password,
                    onValor = { password = it },
                    ejemplo = "Mínimo 8 caracteres",
                    contrasena = true
                )

                if (creando) {
                    // Los términos solo se aceptan al crear la cuenta
                    Casilla(
                        texto = "Acepto los términos y la política de privacidad.",
                        marcada = aceptaTerminos,
                        onCambio = { aceptaTerminos = it },
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                } else {
                    Spacer(Modifier.height(4.dp))
                    BotonTexto(
                        texto = "¿Olvidaste la contraseña?",
                        onClick = { /* TODO: pantalla o flujo de recuperar contraseña */ },
                        color = TextoClaro,
                        tamano = 14.sp,
                        grosor = 700,
                        margenLateral = 0.dp,
                        modifier = Modifier.align(Alignment.End)
                    )
                    Spacer(Modifier.height(13.dp))
                }

                if (enviando) {
                    EstadoOcupado(texto = "Comprobando…")
                } else {
                    BotonPrincipal(
                        texto = if (creando) "Crear cuenta" else "Entrar",
                        onClick = { onContinuar(creando, email, password) },
                        enabled = esValido
                    )
                }

                PreguntaConEnlace(
                    pregunta = if (creando) "¿Ya tienes cuenta?" else "¿Eres nuevo?",
                    enlace = if (creando) "Iniciar sesión" else "Crear cuenta",
                    onEnlace = { modo = if (creando) ModoAcceso.INICIAR_SESION else ModoAcceso.CREAR_CUENTA },
                    tamano = 15.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun Ilustracion(creando: Boolean, altura: Dp, cw: Dp, onVolver: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(altura)
            .background(Celeste)
            .clipToBounds()
    ) {
        Image(
            painter = painterResource(if (creando) R.drawable.escena_registro else R.drawable.escena_selfie),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = BiasAlignment(0f, -0.1f),
            modifier = Modifier.fillMaxSize()
        )
        BotonRedondo(
            icono = R.drawable.ic_atras,
            descripcion = "Volver",
            onClick = onVolver,
            fondo = Color(0xAD131313),
            modifier = Modifier.statusBarsPadding().padding(start = 20.dp, top = 4.dp)
        )
        if (!creando) {
            MarcaSociety(
                tamano = cw * 10,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(end = 20.dp)
            )
        }
    }
}

private fun mensajeDe(error: ErrorAcceso): String = when (error) {
    ErrorAcceso.DATOS_INVALIDOS -> "Revisa el correo y usa al menos 8 caracteres."
    ErrorAcceso.CREDENCIALES_INCORRECTAS -> "El correo o la contraseña no coinciden."
    ErrorAcceso.EMAIL_DUPLICADO -> "Ese correo ya tiene cuenta. Inicia sesión."
    ErrorAcceso.DEMASIADOS_INTENTOS -> "Demasiados intentos. Espera un poco y vuelve a probar."
    ErrorAcceso.SIN_CONEXION -> "Sin conexión. Revisa tu red y vuelve a intentarlo."
    ErrorAcceso.SERVIDOR -> "No hemos podido acceder. Inténtalo más tarde."
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun AccesoCrearCuentaPreview() {
    SocietyTheme {
        AccesoScreen(AccesoUiState.Formulario, onContinuar = { _, _, _ -> }, onVolver = {})
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun AccesoIniciarSesionPreview() {
    SocietyTheme {
        AccesoScreen(
            AccesoUiState.Error(ErrorAcceso.CREDENCIALES_INCORRECTAS),
            onContinuar = { _, _, _ -> },
            onVolver = {},
            empiezaIniciandoSesion = true
        )
    }
}
