package com.alanturing.society.feature.favoritos.data.repository

import com.alanturing.society.feature.favoritos.data.local.FavoritoLocalDataSource
import com.alanturing.society.feature.home.model.PiezaReciente
import javax.inject.Inject

// El contrato no tiene ruta de favoritos: la única fuente es Room y por eso no hay DataSource remoto
class FavoritoRepositoryImpl @Inject constructor(
    private val local: FavoritoLocalDataSource
) : FavoritoRepository {

    override val favoritas = local.favoritas

    override suspend fun alternar(pieza: PiezaReciente, esFavorita: Boolean) {
        if (esFavorita) local.quitar(pieza.id) else local.guardar(pieza)
    }

    override suspend fun quitar(piezaId: String) = local.quitar(piezaId)
}
