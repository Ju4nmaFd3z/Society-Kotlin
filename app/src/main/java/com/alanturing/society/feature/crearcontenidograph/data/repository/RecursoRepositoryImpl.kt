package com.alanturing.society.feature.crearcontenidograph.data.repository

import android.content.Context
import android.net.Uri
import com.alanturing.society.feature.crearcontenidograph.data.remote.RecursoDataSource
import com.alanturing.society.feature.crearcontenidograph.data.remote.RespuestaReferencias
import com.alanturing.society.feature.crearcontenidograph.data.remote.RespuestaSubida
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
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

    private suspend fun leerImagen(uri: Uri): ByteArray? = withContext(Dispatchers.IO) {
        try {
            context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        } catch (e: IOException) {
            null
        }
    }
}
