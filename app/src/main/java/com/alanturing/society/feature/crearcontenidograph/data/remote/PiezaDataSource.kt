package com.alanturing.society.feature.crearcontenidograph.data.remote

sealed interface RespuestaPieza {
    data class Ok(val piezaId: String) : RespuestaPieza
    data class Invalida(val mensaje: String?) : RespuestaPieza // 400, con el mensaje de la API
    data class Limite(val mensaje: String?) : RespuestaPieza   // 429: 40 imágenes en 24 horas (D-32)
    data object SesionCaducada : RespuestaPieza
    data object Error : RespuestaPieza                         // sin conexión, 404, 5xx o respuesta ilegible
}

interface PiezaDataSource {
    // POST /piezas: la deja en BORRADOR
    suspend fun crear(peticion: PiezaRequest): RespuestaPieza

    // POST /piezas/{id}/generar: la pasa a GENERANDO
    suspend fun generar(piezaId: String): RespuestaPieza
}
