package com.alanturing.society.feature.asiteveinternet.ui.component

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.res.*
import com.alanturing.society.R
import com.alanturing.society.feature.asiteveinternet.model.Ficha
import com.alanturing.society.feature.asiteveinternet.ui.*
import com.alanturing.society.ui.component.*
import com.alanturing.society.ui.theme.*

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

    val local = bloque == BloqueFicha.TU_LOCAL
    DialogoSociety(
        stringResource(if (local) R.string.m04_titulo_tu_local else R.string.m04_titulo_como_hablas),
        stringResource(R.string.m04_guardar), stringResource(R.string.m04_cancelar), guardando,
        onConfirmar = {
            if (local) onGuardarTuLocal(campo1, campo2)
            else onGuardarComoHablas(separarTonos(campo1), campo2)
        },
        onCerrar = onCerrar, activo = sePuedeGuardar
    ) {
        Campo(campo1, { campo1 = it }, stringResource(if (local) R.string.m04_nombre else R.string.m04_tonos),
            !guardando, error1?.let { stringResource(textoErrorCampo(it)) })
        if (!local && error1 == null) Text(stringResource(R.string.m04_tonos_ayuda), style = TextoParrafo)
        Campo(campo2, { campo2 = it }, stringResource(if (local) R.string.m04_descripcion else R.string.m04_frase),
            !guardando, error2?.let { stringResource(textoErrorCampo(it)) }, lineas = 3)
        if (error != null) Aviso(
            if (error == ErrorGuardar.INVALIDO && mensajeApi != null) mensajeApi
            else stringResource(textoErrorGuardar(error))
        )
    }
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
