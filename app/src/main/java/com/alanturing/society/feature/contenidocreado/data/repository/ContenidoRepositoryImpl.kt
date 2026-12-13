package com.alanturing.society.feature.contenidocreado.data.repository

import com.alanturing.society.feature.contenidocreado.data.remote.ContenidoDataSource
import com.alanturing.society.feature.contenidocreado.data.remote.RespuestaCambio
import com.alanturing.society.feature.contenidocreado.data.remote.RespuestaContenido
import javax.inject.Inject

class ContenidoRepositoryImpl @Inject constructor(
    private val remoteDataSource: ContenidoDataSource
) : ContenidoRepository {

    override suspend fun obtenerPieza(piezaId: String): RespuestaContenido =
        remoteDataSource.obtenerPieza(piezaId)

    override suspend fun regenerar(piezaId: String, posicion: Int, comentario: String): RespuestaCambio =
        remoteDataSource.regenerar(piezaId, posicion, comentario)
}
