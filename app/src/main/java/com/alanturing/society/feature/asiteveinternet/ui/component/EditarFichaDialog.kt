package com.alanturing.society.feature.asiteveinternet.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.alanturing.society.R
import com.alanturing.society.feature.asiteveinternet.model.Ficha
import com.alanturing.society.feature.asiteveinternet.ui.BloqueFicha
import com.alanturing.society.feature.asiteveinternet.ui.ErrorCampo
import com.alanturing.society.feature.asiteveinternet.ui.ErrorGuardar
import com.alanturing.society.feature.asiteveinternet.ui.errorNombre
import com.alanturing.society.feature.asiteveinternet.ui.errorTexto
import com.alanturing.society.feature.asiteveinternet.ui.errorTonos
import com.alanturing.society.feature.asiteveinternet.ui.separarTonos

/**
 * Modal M04 · Edición de un bloque de la ficha. Se abre con el lápiz de «Tu local» o de
 * «Cómo hablas», empieza con lo que hay ahora y solo deja guardar si los campos cumplen las
 * reglas de la API. Mientras guarda, los botones se bloquean.
 */
@Composable
fun EditarFichaDialog(
    bloque: BloqueFicha,
    ficha: Ficha,
    guardando: Boolean,
    error: ErrorGuardar?,
    mensajeApi: String?,
    onGuardarTuLocal: (nombre: String, descripcion: String) -> Unit,
    onGuardarComoHablas: (tonos: List<String>, frase: String) -> Unit,
    onCerrar: () -> Unit
) {
    // Los dos campos del modal. rememberSaveable los guarda si se gira el móvil
    var campo1 by rememberSaveable(bloque) {
        mutableStateOf(if (bloque == BloqueFicha.TU_LOCAL) ficha.nombre else ficha.tonos.joinToString(", "))
    }
    var campo2 by rememberSaveable(bloque) {
        mutableStateOf((if (bloque == BloqueFicha.TU_LOCAL) ficha.descripcionCorta else ficha.fraseEjemplo).orEmpty())
    }

    // Se valida mientras se escribe, con las mismas reglas que la API
    val error1: ErrorCampo? = if (bloque == BloqueFicha.TU_LOCAL) errorNombre(campo1) else errorTonos(separarTonos(campo1))
    val error2: ErrorCampo? = if (bloque == BloqueFicha.TU_LOCAL) {
        errorTexto(campo2, habiaTexto = ficha.descripcionCorta != null)
    } else {
        errorTexto(campo2, habiaTexto = ficha.fraseEjemplo != null)
    }
    val sePuedeGuardar = error1 == null && error2 == null && !guardando

    AlertDialog(
        onDismissRequest = onCerrar,
        title = {
            Text(stringResource(if (bloque == BloqueFicha.TU_LOCAL) R.string.m04_titulo_tu_local else R.string.m04_titulo_como_hablas))
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = campo1,
                    onValueChange = { campo1 = it },
                    label = { Text(stringResource(if (bloque == BloqueFicha.TU_LOCAL) R.string.m04_nombre else R.string.m04_tonos)) },
                    isError = error1 != null,
                    supportingText = {
                        when {
                            error1 != null -> Text(stringResource(textoErrorCampo(error1)))
                            bloque == BloqueFicha.COMO_HABLAS -> Text(stringResource(R.string.m04_tonos_ayuda))
                        }
                    },
                    singleLine = true,
                    enabled = !guardando,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = campo2,
                    onValueChange = { campo2 = it },
                    label = { Text(stringResource(if (bloque == BloqueFicha.TU_LOCAL) R.string.m04_descripcion else R.string.m04_frase)) },
                    isError = error2 != null,
                    supportingText = { if (error2 != null) Text(stringResource(textoErrorCampo(error2))) },
                    minLines = 2,
                    maxLines = 4,
                    enabled = !guardando,
                    modifier = Modifier.fillMaxWidth()
                )
                // Por qué no se ha guardado: el mensaje de la API si lo hay, o uno nuestro
                if (error != null) {
                    Text(
                        text = if (error == ErrorGuardar.INVALIDO && mensajeApi != null) mensajeApi else stringResource(textoErrorGuardar(error)),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (bloque == BloqueFicha.TU_LOCAL) onGuardarTuLocal(campo1, campo2)
                    else onGuardarComoHablas(separarTonos(campo1), campo2)
                },
                enabled = sePuedeGuardar
            ) {
                if (guardando) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Text(stringResource(R.string.m04_guardar))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onCerrar, enabled = !guardando) {
                Text(stringResource(R.string.m04_cancelar))
            }
        }
    )
}

private fun textoErrorCampo(error: ErrorCampo): Int = when (error) {
    ErrorCampo.NOMBRE_LONGITUD -> R.string.m04_error_nombre
    ErrorCampo.TEXTO_VACIO -> R.string.m04_error_vacio
    ErrorCampo.TEXTO_LARGO -> R.string.m04_error_largo
    ErrorCampo.TONOS_VACIOS -> R.string.m04_error_tonos_vacios
    ErrorCampo.TONOS_DEMASIADOS -> R.string.m04_error_tonos_demasiados
    ErrorCampo.TONO_LARGO -> R.string.m04_error_tono_largo
    ErrorCampo.TONOS_REPETIDOS -> R.string.m04_error_tonos_repetidos
}

// En M04 no se usa SIN_TONOS (eso es al confirmar), pero el when tiene que cubrirlo
private fun textoErrorGuardar(error: ErrorGuardar): Int = when (error) {
    ErrorGuardar.CONEXION -> R.string.ficha_error_conexion
    ErrorGuardar.CONFLICTO -> R.string.ficha_error_conflicto
    ErrorGuardar.INVALIDO -> R.string.ficha_error_invalido
    ErrorGuardar.SIN_TONOS -> R.string.ficha_error_sin_tonos
}
