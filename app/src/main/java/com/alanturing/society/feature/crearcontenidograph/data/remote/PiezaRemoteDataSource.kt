package com.alanturing.society.feature.crearcontenidograph.data.remote

import com.alanturing.society.core.network.SocietyApi
import com.alanturing.society.feature.acceso.data.remote.ErrorResponse
import com.google.gson.Gson
import com.google.gson.JsonParseException
import retrofit2.Response
import java.io.IOException
import javax.inject.Inject

class PiezaRemoteDataSource @Inject constructor(
    private val api: SocietyApi
) : PiezaDataSource {

    override suspend fun crear(peticion: PiezaRequest): RespuestaPieza {
        return try {
            val respuesta = api.crearPieza(peticion)
            val piezaId = respuesta.body()?.id?.takeIf { it.isNotBlank() }
            if (respuesta.isSuccessful && piezaId != null) RespuestaPieza.Ok(piezaId) else fallo(respuesta)
        } catch (e: IOException) {
            RespuestaPieza.Error
        } catch (e: JsonParseException) {
            RespuestaPieza.Error
        }
    }

    override suspend fun generar(piezaId: String): RespuestaPieza {
        return try {
            val respuesta = api.generarPieza(piezaId)
            when {
                respuesta.isSuccessful -> RespuestaPieza.Ok(piezaId)
                // 409: un intento anterior ya la generó; S09 enseña en qué estado está
                respuesta.code() == 409 -> RespuestaPieza.Ok(piezaId)
                else -> fallo(respuesta)
            }
        } catch (e: IOException) {
            RespuestaPieza.Error
        } catch (e: JsonParseException) {
            RespuestaPieza.Error
        }
    }

    private fun fallo(respuesta: Response<*>): RespuestaPieza = when (respuesta.code()) {
        400 -> RespuestaPieza.Invalida(mensajeDeError(respuesta))
        401 -> RespuestaPieza.SesionCaducada
        429 -> RespuestaPieza.Limite(mensajeDeError(respuesta))
        else -> RespuestaPieza.Error
    }

    private fun mensajeDeError(respuesta: Response<*>): String? {
        val cuerpo = respuesta.errorBody()?.string() ?: return null
        return try {
            Gson().fromJson(cuerpo, ErrorResponse::class.java)?.error?.message
        } catch (e: JsonParseException) {
            null
        }
    }
}
