package com.alanturing.society.feature.crearcontenidograph.data.remote

import com.alanturing.society.core.network.SocietyApi
import com.alanturing.society.feature.acceso.data.remote.ErrorResponse
import com.alanturing.society.feature.crearcontenidograph.model.FotoPreparada
import com.alanturing.society.feature.crearcontenidograph.model.MIME_FOTO
import com.alanturing.society.feature.crearcontenidograph.model.Procedencia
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

    override suspend fun subirFoto(foto: FotoPreparada, procedencia: Procedencia): RespuestaFoto {
        return try {
            val subida = api.pedirSubida(SubidaRequest(destino = "RECURSO", mime = MIME_FOTO))
            val url = subida.body()?.urlSubida?.toHttpUrlOrNull()
            val storagePath = subida.body()?.storagePath
            if (!subida.isSuccessful || url == null || storagePath == null) return falloFoto(subida)
            if (!subirBytes(url, MIME_FOTO, foto.bytes)) return RespuestaFoto.Error
            val creado = api.crearRecurso(
                RecursoRequest(
                    storagePath = storagePath,
                    mime = MIME_FOTO,
                    ancho = foto.ancho,
                    alto = foto.alto,
                    bytes = foto.bytes.size,
                    sha256 = foto.sha256,
                    procedencia = procedencia.name
                )
            )
            val subidaFoto = creado.body()?.toModel()
            // 200 y 201 valen igual: con 200 la API devuelve la foto que ya tenía
            if (creado.isSuccessful && subidaFoto != null) RespuestaFoto.Ok(subidaFoto) else falloFoto(creado)
        } catch (e: IOException) {
            RespuestaFoto.Error
        } catch (e: JsonParseException) {
            RespuestaFoto.Error
        }
    }

    override suspend fun fotosSubidas(pagina: Int): RespuestaFotos {
        return try {
            val respuesta = api.fotosSubidas(naturaleza = "REAL", pagina = pagina, tamano = FOTOS_POR_PAGINA)
            val cuerpo = respuesta.body()
            when {
                respuesta.isSuccessful && cuerpo != null -> RespuestaFotos.Ok(cuerpo.toModel())
                respuesta.code() == 401 -> RespuestaFotos.SesionCaducada
                else -> RespuestaFotos.Error
            }
        } catch (e: IOException) {
            RespuestaFotos.Error
        } catch (e: JsonParseException) {
            RespuestaFotos.Error
        }
    }

    private fun falloFoto(respuesta: Response<*>): RespuestaFoto = when (respuesta.code()) {
        400 -> RespuestaFoto.Invalida(mensajeDeError(respuesta))
        401 -> RespuestaFoto.SesionCaducada
        else -> RespuestaFoto.Error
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

private const val FOTOS_POR_PAGINA = 20
