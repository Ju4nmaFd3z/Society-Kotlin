package com.alanturing.society.feature.crearcontenidograph.data.repository

import android.net.Uri
import com.alanturing.society.feature.crearcontenidograph.data.remote.RespuestaFoto
import com.alanturing.society.feature.crearcontenidograph.data.remote.RespuestaFotos
import com.alanturing.society.feature.crearcontenidograph.data.remote.RespuestaReferencias
import com.alanturing.society.feature.crearcontenidograph.data.remote.RespuestaSubida
import com.alanturing.society.feature.crearcontenidograph.model.FotoPreparada
import com.alanturing.society.feature.crearcontenidograph.model.Procedencia

sealed interface Preparacion {
    data class Lista(val foto: FotoPreparada) : Preparacion
    data object Ilegible : Preparacion // el sistema no la puede abrir o no es una imagen
    data object Pesada : Preparacion   // ni con la calidad más baja baja de 10 MB
}

interface RecursoRepository {
    suspend fun referencias(): RespuestaReferencias

    // mime ya viene comprobado por el ViewModel
    suspend fun subirReferencia(uri: Uri, mime: String, titulo: String): RespuestaSubida

    // HEIC, PNG o JPEG → JPEG medido y con su sha256, sin llamar a la API
    suspend fun prepararFoto(uri: Uri): Preparacion

    suspend fun subirFoto(foto: FotoPreparada, procedencia: Procedencia): RespuestaFoto

    suspend fun fotosSubidas(pagina: Int): RespuestaFotos
}
