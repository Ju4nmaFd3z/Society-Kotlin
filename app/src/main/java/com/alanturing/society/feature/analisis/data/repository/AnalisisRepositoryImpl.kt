package com.alanturing.society.feature.analisis.data.repository

import com.alanturing.society.feature.analisis.data.remote.AnalisisDataSource
import com.alanturing.society.feature.analisis.data.remote.RespuestaAnalisis
import javax.inject.Inject

class AnalisisRepositoryImpl @Inject constructor(
    private val remoteDataSource: AnalisisDataSource
) : AnalisisRepository {

    override suspend fun obtenerAnalisis(analisisId: String): RespuestaAnalisis =
        remoteDataSource.obtenerAnalisis(analisisId)

    override suspend fun cancelarAnalisis(analisisId: String): RespuestaAnalisis =
        remoteDataSource.cancelarAnalisis(analisisId)
}
