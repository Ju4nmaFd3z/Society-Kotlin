package com.alanturing.society.feature.crearcontenidograph.data.repository

import com.alanturing.society.feature.crearcontenidograph.data.remote.RespuestaPieza
import com.alanturing.society.feature.crearcontenidograph.model.Borrador

interface PiezaRepository {
    // recursoIds en el orden de las diapositivas
    suspend fun crear(borrador: Borrador, recursoIds: List<String>): RespuestaPieza

    // Separado de crear para poder repetir solo esto tras un 429 o un fallo de red
    suspend fun generar(piezaId: String): RespuestaPieza
}
