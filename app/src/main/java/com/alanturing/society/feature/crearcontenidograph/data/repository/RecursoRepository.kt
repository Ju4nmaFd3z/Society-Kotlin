package com.alanturing.society.feature.crearcontenidograph.data.repository

import android.net.Uri
import com.alanturing.society.feature.crearcontenidograph.data.remote.RespuestaReferencias
import com.alanturing.society.feature.crearcontenidograph.data.remote.RespuestaSubida

interface RecursoRepository {
    suspend fun referencias(): RespuestaReferencias

    // mime ya viene comprobado por el ViewModel
    suspend fun subirReferencia(uri: Uri, mime: String, titulo: String): RespuestaSubida
}
