package com.alanturing.society.feature.asiteveinternet.data.repository

import com.alanturing.society.feature.asiteveinternet.data.remote.RespuestaFicha
import com.alanturing.society.feature.asiteveinternet.model.ResumenGoogle

interface FichaRepository {
    suspend fun obtenerFicha(restauranteId: String): RespuestaFicha

    suspend fun resumenGoogle(restauranteId: String): ResumenGoogle?

    // Guarda solo los campos que no son null. version es la que tenía la pantalla
    suspend fun guardarCambios(
        restauranteId: String,
        version: Int,
        nombre: String? = null,
        descripcionCorta: String? = null,
        tonos: List<String>? = null,
        fraseEjemplo: String? = null
    ): RespuestaFicha

    // «Todo correcto, seguir»: termina el alta del local
    suspend fun confirmar(restauranteId: String, version: Int): RespuestaFicha
}
