package com.alanturing.society.feature.favoritos.data.local

import com.alanturing.society.feature.home.model.EstadoPieza
import com.alanturing.society.feature.home.model.FormatoPieza
import com.alanturing.society.feature.home.model.PiezaReciente
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject

// Favoritas guardadas con Room. La traducción vive aquí para que nadie más vea una PiezaFavoritaEntity
class FavoritoRoom @Inject constructor(
    private val dao: FavoritoDao
) : FavoritoLocalDataSource {

    override val favoritas: Flow<List<PiezaReciente>> =
        dao.todas().map { filas -> filas.mapNotNull { it.toModel() } }

    override suspend fun guardar(pieza: PiezaReciente) =
        dao.guardar(pieza.toEntity(guardadaEn = System.currentTimeMillis()))

    override suspend fun quitar(piezaId: String) = dao.quitar(piezaId)
}

fun PiezaReciente.toEntity(guardadaEn: Long) = PiezaFavoritaEntity(
    id = id,
    formato = formato.name,
    estado = estado.name,
    miniaturaUrl = miniaturaUrl,
    fecha = fecha.toEpochDay(),
    guardadaEn = guardadaEn
)

// null si el formato o el estado ya no existen en la app: esa fila se descarta y la lista sigue
fun PiezaFavoritaEntity.toModel(): PiezaReciente? {
    val formatoPieza = FormatoPieza.entries.firstOrNull { it.name == formato } ?: return null
    val estadoPieza = EstadoPieza.entries.firstOrNull { it.name == estado } ?: return null
    return PiezaReciente(
        id = id,
        formato = formatoPieza,
        estado = estadoPieza,
        miniaturaUrl = miniaturaUrl,
        fecha = LocalDate.ofEpochDay(fecha)
    )
}
