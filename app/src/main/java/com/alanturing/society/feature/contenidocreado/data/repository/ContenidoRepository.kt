package com.alanturing.society.feature.contenidocreado.data.repository

import com.alanturing.society.feature.contenidocreado.data.remote.RespuestaCambio
import com.alanturing.society.feature.contenidocreado.data.remote.RespuestaContenido

interface ContenidoRepository {
    suspend fun obtenerPieza(piezaId: String): RespuestaContenido

    // comentario ya viene comprobado por el ViewModel (3 a 300 caracteres)
    suspend fun regenerar(piezaId: String, posicion: Int, comentario: String): RespuestaCambio
}
