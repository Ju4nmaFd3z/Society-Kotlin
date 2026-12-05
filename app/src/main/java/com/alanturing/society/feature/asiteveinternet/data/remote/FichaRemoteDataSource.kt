package com.alanturing.society.feature.asiteveinternet.data.remote

import com.alanturing.society.core.network.SocietyApi
import com.alanturing.society.feature.acceso.data.remote.ErrorResponse
import com.alanturing.society.feature.asiteveinternet.model.ResumenGoogle
import com.google.gson.Gson
import com.google.gson.JsonParseException
import retrofit2.Response
import java.io.IOException
import javax.inject.Inject

class FichaRemoteDataSource @Inject constructor(
    private val api: SocietyApi
) : FichaDataSource {

    override suspend fun obtenerFicha(restauranteId: String): RespuestaFicha =
        llamar { api.obtenerFicha(restauranteId) }

    override suspend fun cambiarFicha(restauranteId: String, cambio: CambioFichaRequest): RespuestaFicha =
        llamar { api.cambiarFicha(restauranteId, cambio) }

    override suspend fun resumenGoogle(restauranteId: String): ResumenGoogle? {
        return try {
            val respuesta = api.resumenGoogle(restauranteId)
            if (respuesta.isSuccessful) respuesta.body()?.toModel() else null
        } catch (e: IOException) {
            null
        } catch (e: JsonParseException) {
            null
        }
    }

    // GET y PATCH responden con una Ficha, así que se traducen igual
    private suspend fun llamar(llamada: suspend () -> Response<FichaResponse>): RespuestaFicha {
        return try {
            val respuesta = llamada() // el interceptor pone el token y renueva si hace falta
            val modelo = respuesta.body()?.toModel()
            when {
                respuesta.isSuccessful && modelo != null -> RespuestaFicha.Ok(modelo)
                respuesta.code() == 400 -> RespuestaFicha.Invalida(mensajeDeError(respuesta))
                respuesta.code() == 401 -> RespuestaFicha.SesionCaducada
                respuesta.code() == 404 -> RespuestaFicha.NoEncontrado
                respuesta.code() == 409 -> RespuestaFicha.Conflicto
                else -> RespuestaFicha.Error
            }
        } catch (e: IOException) {
            // Sin conexión o sin llegar al servidor
            RespuestaFicha.Error
        } catch (e: JsonParseException) {
            // La API respondió con algo que no se puede leer
            RespuestaFicha.Error
        }
    }

    // Saca el mensaje del cuerpo de error de la API: {"error": {"code", "message", "retryable"}}
    private fun mensajeDeError(respuesta: Response<FichaResponse>): String? {
        val cuerpo = respuesta.errorBody()?.string() ?: return null
        return try {
            Gson().fromJson(cuerpo, ErrorResponse::class.java)?.error?.message
        } catch (e: JsonParseException) {
            null
        }
    }
}
