package com.alanturing.society.feature.favoritos.data.local

import com.alanturing.society.feature.home.model.PiezaReciente
import kotlinx.coroutines.flow.Flow

// Dónde se guardan en el móvil las piezas marcadas como favoritas
interface FavoritoLocalDataSource {
    val favoritas: Flow<List<PiezaReciente>>
    suspend fun guardar(pieza: PiezaReciente)
    suspend fun quitar(piezaId: String)
}
