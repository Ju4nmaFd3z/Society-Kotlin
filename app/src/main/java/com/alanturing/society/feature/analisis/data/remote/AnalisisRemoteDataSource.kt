package com.alanturing.society.feature.analisis.data.remote

import com.alanturing.society.core.network.SocietyApi
import com.google.gson.JsonParseException
import retrofit2.Response
import java.io.IOException
import javax.inject.Inject

class AnalisisRemoteDataSource @Inject constructor(
    private val api: SocietyApi
) : AnalisisDataSource {

    override suspend fun obtenerAnalisis(analisisId: String): RespuestaAnalisis =
        llamar { api.obtenerAnalisis(analisisId) }

    override suspend fun cancelarAnalisis(analisisId: String): RespuestaAnalisis =
        llamar { api.cancelarAnalisis(analisisId) }

    // Las dos rutas responden con un Analisis, así que se traducen igual
    private suspend fun llamar(llamada: suspend () -> Response<AnalisisResponse>): RespuestaAnalisis {
        return try {
            val respuesta = llamada() // el interceptor pone el token y renueva si hace falta
            val modelo = respuesta.body()?.toModel()
            when {
                respuesta.isSuccessful && modelo != null -> RespuestaAnalisis.Ok(modelo)
                respuesta.code() == 404 -> RespuestaAnalisis.NoEncontrado
                respuesta.code() == 401 -> RespuestaAnalisis.SesionCaducada
                else -> RespuestaAnalisis.Error
            }
        } catch (e: IOException) {
            // Sin conexión o sin llegar al servidor
            RespuestaAnalisis.Error
        } catch (e: JsonParseException) {
            // La API respondió con algo que no se puede leer
            RespuestaAnalisis.Error
        }
    }
}
