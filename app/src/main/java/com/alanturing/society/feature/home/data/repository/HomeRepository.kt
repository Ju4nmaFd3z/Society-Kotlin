package com.alanturing.society.feature.home.data.repository

import com.alanturing.society.feature.asiteveinternet.model.ResumenGoogle
import com.alanturing.society.feature.home.data.remote.RespuestaOportunidades
import com.alanturing.society.feature.home.model.Estilo
import com.alanturing.society.feature.home.model.PiezaReciente

interface HomeRepository {
    // null si el alta fue a mano o si Google no responde: la cabecera se ve sin estrellas
    suspend fun resumenGoogle(restauranteId: String): ResumenGoogle?

    suspend fun oportunidades(restauranteId: String): RespuestaOportunidades

    // Las cinco más nuevas primero
    suspend fun piezasRecientes(restauranteId: String): List<PiezaReciente>

    suspend fun estilos(): List<Estilo>
}
