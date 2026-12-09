package com.alanturing.society.feature.home.data.remote

import com.alanturing.society.feature.home.model.Estilo
import com.alanturing.society.feature.home.model.Oportunidad
import com.alanturing.society.feature.home.model.PiezaReciente

// Lo que devuelve el DataSource al pedir las oportunidades: la lista, o el motivo por el que no se pudo
sealed interface RespuestaOportunidades {
    data class Ok(val oportunidades: List<Oportunidad>) : RespuestaOportunidades
    data object SesionCaducada : RespuestaOportunidades // 401 incluso tras intentar renovar
    data object Error : RespuestaOportunidades          // sin conexión, 5xx o respuesta ilegible
}

interface HomeDataSource {
    // GET /restaurantes/{id}/oportunidades?estado=NUEVA,GUARDADA
    suspend fun oportunidades(restauranteId: String): RespuestaOportunidades

    // GET /piezas?restauranteId=…&limite=5. Vacía si falla: la Home se ve igual sin ellas
    suspend fun piezasRecientes(restauranteId: String): List<PiezaReciente>

    // GET /referencias-esteticas. Vacía si falla
    suspend fun estilos(): List<Estilo>
}
