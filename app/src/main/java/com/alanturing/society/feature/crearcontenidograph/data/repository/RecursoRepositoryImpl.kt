package com.alanturing.society.feature.crearcontenidograph.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import com.alanturing.society.feature.crearcontenidograph.data.remote.RecursoDataSource
import com.alanturing.society.feature.crearcontenidograph.data.remote.RespuestaFoto
import com.alanturing.society.feature.crearcontenidograph.data.remote.RespuestaFotos
import com.alanturing.society.feature.crearcontenidograph.data.remote.RespuestaReferencias
import com.alanturing.society.feature.crearcontenidograph.data.remote.RespuestaSubida
import com.alanturing.society.feature.crearcontenidograph.model.FOTO_MAX_BYTES
import com.alanturing.society.feature.crearcontenidograph.model.FotoPreparada
import com.alanturing.society.feature.crearcontenidograph.model.Procedencia
import com.alanturing.society.feature.crearcontenidograph.model.huellaSha256
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.IOException
import javax.inject.Inject

class RecursoRepositoryImpl @Inject constructor(
    private val remoteDataSource: RecursoDataSource,
    @ApplicationContext private val context: Context
) : RecursoRepository {

    override suspend fun referencias(): RespuestaReferencias = remoteDataSource.referencias()

    override suspend fun subirReferencia(uri: Uri, mime: String, titulo: String): RespuestaSubida {
        val bytes = leerImagen(uri) ?: return RespuestaSubida.Error
        return remoteDataSource.subirReferencia(bytes, mime, titulo)
    }

    override suspend fun prepararFoto(uri: Uri): Preparacion = withContext(Dispatchers.IO) {
        val bitmap = try {
            decodificar(uri)
        } catch (e: IOException) {
            return@withContext Preparacion.Ilegible
        }
        try {
            comprimir(bitmap)?.let { Preparacion.Lista(it) } ?: Preparacion.Pesada
        } finally {
            bitmap.recycle()
        }
    }

    override suspend fun subirFoto(foto: FotoPreparada, procedencia: Procedencia): RespuestaFoto =
        remoteDataSource.subirFoto(foto, procedencia)

    override suspend fun fotosSubidas(pagina: Int): RespuestaFotos = remoteDataSource.fotosSubidas(pagina)

    private suspend fun leerImagen(uri: Uri): ByteArray? = withContext(Dispatchers.IO) {
        try {
            context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        } catch (e: IOException) {
            null
        }
    }

    // ImageDecoder lee HEIC (minSdk 31) y gira la foto según su EXIF
    private fun decodificar(uri: Uri): Bitmap {
        val fuente = ImageDecoder.createSource(context.contentResolver, uri)
        return ImageDecoder.decodeBitmap(fuente) { decoder, info, _ ->
            // Bitmap en memoria normal, que es lo que lee compress()
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val lado = maxOf(info.size.width, info.size.height)
            // Una foto de 50 MP no cabe en memoria; 4096 px sobran para diapositivas de 1080
            if (lado > LADO_MAX) {
                decoder.setTargetSize(info.size.width * LADO_MAX / lado, info.size.height * LADO_MAX / lado)
            }
        }
    }

    // null si ni con la calidad más baja cabe en 10 MB
    private fun comprimir(bitmap: Bitmap): FotoPreparada? {
        for (calidad in CALIDADES_JPEG) {
            val salida = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, calidad, salida)
            val bytes = salida.toByteArray()
            if (bytes.size <= FOTO_MAX_BYTES) {
                return FotoPreparada(bytes, bitmap.width, bitmap.height, huellaSha256(bytes))
            }
        }
        return null
    }
}

private const val LADO_MAX = 4096
private val CALIDADES_JPEG = listOf(90, 80, 70, 60)