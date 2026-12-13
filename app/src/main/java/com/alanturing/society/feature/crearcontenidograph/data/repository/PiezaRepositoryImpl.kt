package com.alanturing.society.feature.crearcontenidograph.data.repository

import com.alanturing.society.feature.crearcontenidograph.data.remote.PiezaDataSource
import com.alanturing.society.feature.crearcontenidograph.data.remote.RespuestaPieza
import com.alanturing.society.feature.crearcontenidograph.data.remote.toRequest
import com.alanturing.society.feature.crearcontenidograph.model.Borrador
import javax.inject.Inject

class PiezaRepositoryImpl @Inject constructor(
    private val remoteDataSource: PiezaDataSource
) : PiezaRepository {

    override suspend fun crear(borrador: Borrador, recursoIds: List<String>): RespuestaPieza {
        val peticion = borrador.toRequest(recursoIds) ?: return RespuestaPieza.Error
        return remoteDataSource.crear(peticion)
    }

    override suspend fun generar(piezaId: String): RespuestaPieza = remoteDataSource.generar(piezaId)
}
