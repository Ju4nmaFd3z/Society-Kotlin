package com.alanturing.society.feature.asiteveinternet.data.repository

import com.alanturing.society.feature.asiteveinternet.data.remote.CambioFichaRequest
import com.alanturing.society.feature.asiteveinternet.data.remote.FichaDataSource
import com.alanturing.society.feature.asiteveinternet.data.remote.RespuestaFicha
import com.alanturing.society.feature.asiteveinternet.model.ResumenGoogle
import javax.inject.Inject

class FichaRepositoryImpl @Inject constructor(
    private val remoteDataSource: FichaDataSource
) : FichaRepository {

    override suspend fun obtenerFicha(restauranteId: String): RespuestaFicha =
        remoteDataSource.obtenerFicha(restauranteId)

    override suspend fun resumenGoogle(restauranteId: String): ResumenGoogle? =
        remoteDataSource.resumenGoogle(restauranteId)

    override suspend fun guardarCambios(
        restauranteId: String,
        version: Int,
        nombre: String?,
        descripcionCorta: String?,
        tonos: List<String>?,
        fraseEjemplo: String?
    ): RespuestaFicha = remoteDataSource.cambiarFicha(
        restauranteId,
        CambioFichaRequest(
            version = version,
            nombre = nombre,
            descripcionCorta = descripcionCorta,
            tonos = tonos,
            fraseEjemplo = fraseEjemplo
        )
    )

    override suspend fun confirmar(restauranteId: String, version: Int): RespuestaFicha =
        remoteDataSource.cambiarFicha(restauranteId, CambioFichaRequest(version = version, confirmada = true))
}
