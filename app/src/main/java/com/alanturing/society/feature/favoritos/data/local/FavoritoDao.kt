package com.alanturing.society.feature.favoritos.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

// Consultas de la tabla pieza_favorita. Room escribe la implementación al compilar
@Dao
interface FavoritoDao {

    // Vuelve a emitir cada vez que cambia la tabla: la Home y la lista se actualizan solas
    @Query("SELECT * FROM pieza_favorita ORDER BY guardadaEn DESC")
    fun todas(): Flow<List<PiezaFavoritaEntity>>

    @Upsert
    suspend fun guardar(pieza: PiezaFavoritaEntity)

    @Query("DELETE FROM pieza_favorita WHERE id = :piezaId")
    suspend fun quitar(piezaId: String)
}
