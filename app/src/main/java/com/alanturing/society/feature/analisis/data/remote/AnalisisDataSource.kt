package com.alanturing.society.feature.analisis.data.remote

import com.alanturing.society.feature.analisis.model.Analisis

// Lo que devuelve el DataSource: el análisis, o el motivo por el que no se pudo leer
sealed interface RespuestaAnalisis {
    data class Ok(val analisis: Analisis) : RespuestaAnalisis
    data object NoEncontrado : RespuestaAnalisis   // 404: no existe o es de otra cuenta
    data object SesionCaducada : RespuestaAnalisis // 401 incluso tras intentar renovar
    data object Error : RespuestaAnalisis          // sin conexión, 5xx o respuesta ilegible
}

interface AnalisisDataSource {
    // GET /analisis/{id}: estado, pasos y tiempo restante
    suspend fun obtenerAnalisis(analisisId: String): RespuestaAnalisis

    // POST /analisis/{id}/cancelar: devuelve el análisis ya cancelado
    suspend fun cancelarAnalisis(analisisId: String): RespuestaAnalisis
}
