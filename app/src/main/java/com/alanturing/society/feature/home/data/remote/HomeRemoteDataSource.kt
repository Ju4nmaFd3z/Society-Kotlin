package com.alanturing.society.feature.home.data.remote

import com.alanturing.society.core.network.SocietyApi
import com.alanturing.society.feature.crearcontenidograph.data.remote.ReferenciaResponse
import com.alanturing.society.feature.home.model.Estilo
import com.alanturing.society.feature.home.model.PiezaReciente
import com.google.gson.JsonParseException
import java.io.IOException
import javax.inject.Inject

// Los estilos ya vienen de la API. Oportunidades y piezas siguen simuladas hasta conectarlas
class HomeRemoteDataSource @Inject constructor(
    private val api: SocietyApi,
    private val simulado: HomeFakeDataSource
) : HomeDataSource {

    override suspend fun oportunidades(restauranteId: String): RespuestaOportunidades =
        simulado.oportunidades(restauranteId)

    override suspend fun piezasRecientes(restauranteId: String): List<PiezaReciente> =
        simulado.piezasRecientes(restauranteId)

    // Las mismas referencias que S07: primero las del usuario y después el catálogo
    override suspend fun estilos(): List<Estilo> {
        return try {
            val respuesta = api.referenciasEsteticas()
            if (respuesta.isSuccessful) respuesta.body().orEmpty().mapNotNull { it.toEstilo() } else emptyList()
        } catch (e: IOException) {
            emptyList()
        } catch (e: JsonParseException) {
            emptyList()
        }
    }
}

// Sin id o sin imagen no se puede pintar: se descarta
private fun ReferenciaResponse.toEstilo(): Estilo? {
    val idEstilo = id?.takeIf { it.isNotBlank() } ?: return null
    val url = imagenUrl?.takeIf { it.isNotBlank() } ?: return null
    return Estilo(id = idEstilo, titulo = titulo.orEmpty(), imagenUrl = url)
}
