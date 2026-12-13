package com.alanturing.society.feature.crearcontenidograph.data.remote

import com.alanturing.society.feature.crearcontenidograph.model.FotoSubida
import com.alanturing.society.feature.crearcontenidograph.model.PaginaFotos
import com.alanturing.society.feature.crearcontenidograph.model.FotoPreparada
import com.alanturing.society.feature.crearcontenidograph.model.Procedencia
import com.alanturing.society.feature.crearcontenidograph.model.Referencia

sealed interface RespuestaReferencias {
    data class Ok(val referencias: List<Referencia>) : RespuestaReferencias
    data object SesionCaducada : RespuestaReferencias // 401 incluso tras intentar renovar
    data object Error : RespuestaReferencias          // sin conexión, 5xx o respuesta ilegible
}

sealed interface RespuestaSubida {
    data class Ok(val referencia: Referencia) : RespuestaSubida
    data class Invalida(val mensaje: String?) : RespuestaSubida // 400, con el mensaje de la API
    data object SesionCaducada : RespuestaSubida
    data object Error : RespuestaSubida
}

interface RecursoDataSource {
    // GET /referencias-esteticas
    suspend fun referencias(): RespuestaReferencias

    // POST /recursos/subida → PUT de los bytes a urlSubida → POST /referencias-esteticas
    suspend fun subirReferencia(bytes: ByteArray, mime: String, titulo: String): RespuestaSubida

    // POST /recursos/subida → PUT del JPEG a urlSubida → POST /recursos
    suspend fun subirFoto(foto: FotoPreparada, procedencia: Procedencia): RespuestaFoto

    // GET /recursos?naturaleza=REAL
    suspend fun fotosSubidas(pagina: Int): RespuestaFotos
}

sealed interface RespuestaFoto {
    data class Ok(val foto: FotoSubida) : RespuestaFoto
    data class Invalida(val mensaje: String?) : RespuestaFoto // 400, con el mensaje de la API
    data object SesionCaducada : RespuestaFoto
    data object Error : RespuestaFoto
}

sealed interface RespuestaFotos {
    data class Ok(val pagina: PaginaFotos) : RespuestaFotos
    data object SesionCaducada : RespuestaFotos
    data object Error : RespuestaFotos
}


