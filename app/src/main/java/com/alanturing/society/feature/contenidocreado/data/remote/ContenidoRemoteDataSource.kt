package com.alanturing.society.feature.contenidocreado.data.remote

import com.alanturing.society.core.network.SocietyApi
import com.alanturing.society.feature.acceso.data.remote.ErrorResponse
import com.google.gson.Gson
import com.google.gson.JsonParseException
import retrofit2.Response
import java.io.IOException
import javax.inject.Inject

class ContenidoRemoteDataSource @Inject constructor(
    private val api: SocietyApi
) : ContenidoDataSource {

    override suspend fun obtenerPieza(piezaId: String): RespuestaContenido {
        return try {
            val respuesta = api.obtenerPieza(piezaId) // el interceptor pone el token y renueva si hace falta
            val pieza = respuesta.body()?.toModel()
            when {
                respuesta.isSuccessful && pieza != null -> RespuestaContenido.Ok(pieza)
                respuesta.code() == 404 -> RespuestaContenido.NoEncontrado
                respuesta.code() == 401 -> RespuestaContenido.SesionCaducada
                else -> RespuestaContenido.Error
            }
        } catch (e: IOException) {
            // Sin conexión o sin llegar al servidor
            RespuestaContenido.Error
        } catch (e: JsonParseException) {
            // La API respondió con algo que no se puede leer
            RespuestaContenido.Error
        }
    }

    override suspend fun regenerar(piezaId: String, posicion: Int, comentario: String): RespuestaCambio {
        return try {
            val respuesta = api.regenerarDiapositiva(piezaId, posicion, RegenerarRequest(comentario))
            if (respuesta.isSuccessful) return RespuestaCambio.Ok(respuesta.body()?.toModel())
            when (respuesta.code()) {
                400 -> RespuestaCambio.Invalido(mensajeDeError(respuesta))
                401 -> RespuestaCambio.SesionCaducada
                404 -> RespuestaCambio.NoEncontrado
                409 -> RespuestaCambio.Conflicto
                429 -> RespuestaCambio.Limite(mensajeDeError(respuesta))
                else -> RespuestaCambio.Error
            }
        } catch (e: IOException) {
            RespuestaCambio.Error
        } catch (e: JsonParseException) {
            RespuestaCambio.Error
        }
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
