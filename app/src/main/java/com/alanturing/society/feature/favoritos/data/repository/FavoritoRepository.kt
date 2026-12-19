package com.alanturing.society.feature.favoritos.data.repository

import com.alanturing.society.feature.home.model.PiezaReciente
import kotlinx.coroutines.flow.Flow

// Lo que usan la Home y la pantalla de favoritas
interface FavoritoRepository {
    // Las últimas marcadas primero
    val favoritas: Flow<List<PiezaReciente>>

    // La quita si ya era favorita y la guarda si no lo era
    suspend fun alternar(pieza: PiezaReciente, esFavorita: Boolean)

    suspend fun quitar(piezaId: String)
}
