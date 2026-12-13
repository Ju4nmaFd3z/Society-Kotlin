package com.alanturing.society.feature.contenidocreado.data.remote

import com.alanturing.society.feature.contenidocreado.model.Diapositiva
import com.alanturing.society.feature.contenidocreado.model.PiezaGenerada

// Lo que devuelve GET /piezas/{id}: la pieza, o el motivo por el que no se pudo leer
sealed interface RespuestaContenido {
    data class Ok(val pieza: PiezaGenerada) : RespuestaContenido
    data object NoEncontrado : RespuestaContenido   // 404: no existe o es de otra cuenta
    data object SesionCaducada : RespuestaContenido // 401 incluso tras intentar renovar
    data object Error : RespuestaContenido          // sin conexión, 5xx o respuesta ilegible
}

// Lo que devuelve pedir un cambio en una diapositiva
sealed interface RespuestaCambio {
    // 202. diapositiva es null si el cuerpo no se puede leer: la siguiente consulta la traerá
    data class Ok(val diapositiva: Diapositiva?) : RespuestaCambio
    data class Invalido(val mensaje: String?) : RespuestaCambio // 400, con el mensaje de la API
    data class Limite(val mensaje: String?) : RespuestaCambio   // 429: 3 cambios (D-17) o 40 imágenes hoy (D-32)
    data object Conflicto : RespuestaCambio                     // 409: la pieza no está LISTA
    data object NoEncontrado : RespuestaCambio
    data object SesionCaducada : RespuestaCambio
    data object Error : RespuestaCambio
}

interface ContenidoDataSource {
    // GET /piezas/{id}: estado, diapositivas y tiempo restante
    suspend fun obtenerPieza(piezaId: String): RespuestaContenido

    // POST /piezas/{id}/diapositivas/{n}/regenerar: la diapositiva vuelve a GENERANDO
    suspend fun regenerar(piezaId: String, posicion: Int, comentario: String): RespuestaCambio
}
