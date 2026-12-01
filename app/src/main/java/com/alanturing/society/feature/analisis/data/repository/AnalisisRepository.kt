package com.alanturing.society.feature.analisis.data.repository

import com.alanturing.society.feature.analisis.data.remote.RespuestaAnalisis

interface AnalisisRepository {
    suspend fun obtenerAnalisis(analisisId: String): RespuestaAnalisis

    suspend fun cancelarAnalisis(analisisId: String): RespuestaAnalisis
}
