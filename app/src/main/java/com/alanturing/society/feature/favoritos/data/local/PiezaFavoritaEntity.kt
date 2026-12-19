package com.alanturing.society.feature.favoritos.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// Una fila de la tabla pieza_favorita: lo justo para enseñar la pieza sin red
@Entity(tableName = "pieza_favorita")
data class PiezaFavoritaEntity(
    @PrimaryKey val id: String,
    val formato: String,       // nombre de FormatoPieza: si se añade un formato, las filas viejas se siguen leyendo
    val estado: String,        // nombre de EstadoPieza
    val miniaturaUrl: String?,
    val fecha: Long,           // LocalDate.toEpochDay(): Room no guarda LocalDate sin un TypeConverter
    val guardadaEn: Long       // milisegundos, para ordenar por cuándo se marcó
)
