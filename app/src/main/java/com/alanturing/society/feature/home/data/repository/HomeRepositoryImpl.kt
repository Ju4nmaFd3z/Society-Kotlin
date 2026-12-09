package com.alanturing.society.feature.home.data.repository

import com.alanturing.society.feature.asiteveinternet.data.remote.FichaDataSource
import com.alanturing.society.feature.asiteveinternet.model.ResumenGoogle
import com.alanturing.society.feature.home.data.remote.HomeDataSource
import com.alanturing.society.feature.home.data.remote.RespuestaOportunidades
import com.alanturing.society.feature.home.model.Estilo
import com.alanturing.society.feature.home.model.PiezaReciente
import javax.inject.Inject

// La Home enseña como mucho cinco piezas recientes
private const val MAX_PIEZAS = 5

class HomeRepositoryImpl @Inject constructor(
    private val remoteDataSource: HomeDataSource,
    // El resumen de Google es la misma llamada que hace S04: se reutiliza su DataSource
    private val fichaDataSource: FichaDataSource
) : HomeRepository {

    override suspend fun resumenGoogle(restauranteId: String): ResumenGoogle? =
        fichaDataSource.resumenGoogle(restauranteId)

    override suspend fun oportunidades(restauranteId: String): RespuestaOportunidades =
        remoteDataSource.oportunidades(restauranteId)

    override suspend fun piezasRecientes(restauranteId: String): List<PiezaReciente> =
        remoteDataSource.piezasRecientes(restauranteId)
            .sortedByDescending { it.fecha }
            .take(MAX_PIEZAS)

    override suspend fun estilos(): List<Estilo> =
        remoteDataSource.estilos()
}
