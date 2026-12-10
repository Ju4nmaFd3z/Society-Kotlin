package com.alanturing.society.feature.crearcontenidograph.data.remote

import com.alanturing.society.core.network.SocietyApi
import com.alanturing.society.feature.acceso.data.remote.ErrorResponse
import com.google.gson.Gson
import com.google.gson.JsonParseException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Response
import java.io.IOException
import javax.inject.Inject
import javax.inject.Named

class RecursoRemoteDataSource @Inject constructor(
    private val api: SocietyApi,
    // Sin AuthInterceptor: la URL firmada ya autoriza la subida
    @Named("subida") private val clienteSubida: OkHttpClient
) : RecursoDataSource {

    override suspend fun referencias(): RespuestaReferencias {
        return try {
            val respuesta = api.referenciasEsteticas()
            val referencias = respuesta.body()?.mapNotNull { it.toModel() }
            when {
                respuesta.isSuccessful && referencias != null -> RespuestaReferencias.Ok(referencias)
                respuesta.code() == 401 -> RespuestaReferencias.SesionCaducada
                else -> RespuestaReferencias.Error
            }
        } catch (e: IOException) {
            RespuestaReferencias.Error
        } catch (e: JsonParseException) {
            RespuestaReferencias.Error
        }
    }

    override suspend fun subirReferencia(bytes: ByteArray, mime: String, titulo: String): RespuestaSubida {
        return try {
            val subida = api.pedirSubida(SubidaRequest(destino = "REFERENCIA", mime = mime))
            val url = subida.body()?.urlSubida?.toHttpUrlOrNull()
            val storagePath = subida.body()?.storagePath
            if (!subida.isSuccessful || url == null || storagePath == null) return fallo(subida)

            if (!subirBytes(url, mime, bytes)) return RespuestaSubida.Error

            val creada = api.crearReferencia(ReferenciaRequest(storagePath = storagePath, titulo = titulo))
            val referencia = creada.body()?.toModel()
            if (creada.isSuccessful && referencia != null) RespuestaSubida.Ok(referencia) else fallo(creada)
        } catch (e: IOException) {
            RespuestaSubida.Error
        } catch (e: JsonParseException) {
            RespuestaSubida.Error
        }
    }

    // execute() bloquea, por eso va en IO
    private suspend fun subirBytes(url: HttpUrl, mime: String, bytes: ByteArray): Boolean =
        withContext(Dispatchers.IO) {
            val peticion = Request.Builder()
                .url(url)
                .put(bytes.toRequestBody(mime.toMediaType()))
                .build()
            clienteSubida.newCall(peticion).execute().use { it.isSuccessful }
        }

    private fun fallo(respuesta: Response<*>): RespuestaSubida = when (respuesta.code()) {
        400 -> RespuestaSubida.Invalida(mensajeDeError(respuesta))
        401 -> RespuestaSubida.SesionCaducada
        else -> RespuestaSubida.Error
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
