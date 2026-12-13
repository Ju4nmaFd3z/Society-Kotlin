package com.alanturing.society.feature.crearcontenidograph.data.remote

import com.alanturing.society.feature.crearcontenidograph.model.FotoPreparada
import com.alanturing.society.feature.crearcontenidograph.model.FotoSubida
import com.alanturing.society.feature.crearcontenidograph.model.PaginaFotos
import com.alanturing.society.feature.crearcontenidograph.model.Procedencia
import com.alanturing.society.feature.crearcontenidograph.model.Referencia
import java.util.UUID
import javax.inject.Inject

// Datos simulados hasta que existan las rutas de referencias y subida (SOCIETY-77)
class RecursoFakeDataSource @Inject constructor() : RecursoDataSource {

    private val catalogo = listOf(
        Referencia("ref_taberna", "Taberna cálida", "https://picsum.photos/seed/society-taberna/400/500", listOf("cálido", "madera")),
        Referencia("ref_mediterraneo", "Mediterráneo luminoso", "https://picsum.photos/seed/society-mar/400/500", listOf("luz", "azul")),
        Referencia("ref_neon", "Noche de neón", "https://picsum.photos/seed/society-neon/400/500", listOf("noche", "contraste"))
    )

    override suspend fun referencias(): RespuestaReferencias = RespuestaReferencias.Ok(catalogo)

    // No sube nada: la pantalla enseña la imagen que ya está en el móvil
    override suspend fun subirReferencia(bytes: ByteArray, mime: String, titulo: String): RespuestaSubida =
        RespuestaSubida.Ok(Referencia("ref_${UUID.randomUUID()}", titulo, imagenUrl = "", etiquetas = emptyList()))

    // Ids que no son UUID: con este DataSource POST /piezas siempre da 400
    override suspend fun subirFoto(foto: FotoPreparada, procedencia: Procedencia): RespuestaFoto =
        RespuestaFoto.Ok(FotoSubida("rec_${UUID.randomUUID()}", url = "", foto.ancho, foto.alto))

    override suspend fun fotosSubidas(pagina: Int): RespuestaFotos =
        RespuestaFotos.Ok(PaginaFotos(fotos = emptyList(), hayMas = false))
}
