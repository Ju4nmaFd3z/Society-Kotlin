package com.alanturing.society.feature.asiteveinternet.data.remote

import com.alanturing.society.feature.asiteveinternet.model.Ficha
import com.alanturing.society.feature.asiteveinternet.model.ResumenGoogle

// Lo que devuelve el DataSource al leer o cambiar la ficha: la ficha, o el motivo por el que no se pudo
sealed interface RespuestaFicha {
    data class Ok(val ficha: Ficha) : RespuestaFicha
    data object NoEncontrado : RespuestaFicha                // 404: el local no existe o es de otra cuenta
    data object Conflicto : RespuestaFicha                   // 409: otro cambio llegó antes, o aún no se puede confirmar
    data class Invalida(val mensaje: String?) : RespuestaFicha // 400: la API no acepta el cambio; trae su mensaje
    data object SesionCaducada : RespuestaFicha              // 401 incluso tras intentar renovar
    data object Error : RespuestaFicha                       // sin conexión, 5xx o respuesta ilegible
}

interface FichaDataSource {
    // GET /restaurantes/{id}/ficha
    suspend fun obtenerFicha(restauranteId: String): RespuestaFicha

    // PATCH /restaurantes/{id}/ficha: cambia campos o confirma. Devuelve la ficha como ha quedado
    suspend fun cambiarFicha(restauranteId: String, cambio: CambioFichaRequest): RespuestaFicha

    // GET /restaurantes/{id}/resumen-google. null si no hay datos de Google o si falla:
    // la valoración es un extra y la pantalla funciona sin ella
    suspend fun resumenGoogle(restauranteId: String): ResumenGoogle?
}
