package com.alanturing.society.feature.home.data.remote

import com.alanturing.society.feature.home.model.Categoria
import com.alanturing.society.feature.home.model.Confianza
import com.alanturing.society.feature.home.model.Estilo
import com.alanturing.society.feature.home.model.EstadoPieza
import com.alanturing.society.feature.home.model.FormatoPieza
import com.alanturing.society.feature.home.model.Oportunidad
import com.alanturing.society.feature.home.model.PiezaReciente
import kotlinx.coroutines.delay
import java.time.LocalDate
import javax.inject.Inject

// Lo que tarda en «responder», para que se vean los esqueletos
private const val ESPERA_MS = 600L

/**
 * Datos del local ficticio mientras no se conecten las rutas de oportunidades y piezas.
 * Los estilos de aquí solo se usan en las previews.
 * Cada motivo dice de dónde sale y ninguno lleva cifras (D-11).
 */
class HomeFakeDataSource @Inject constructor() : HomeDataSource {

    override suspend fun oportunidades(restauranteId: String): RespuestaOportunidades {
        delay(ESPERA_MS)
        return RespuestaOportunidades.Ok(oportunidadesFicticias)
    }

    override suspend fun piezasRecientes(restauranteId: String): List<PiezaReciente> {
        delay(ESPERA_MS)
        return piezasFicticias
    }

    override suspend fun estilos(): List<Estilo> {
        delay(ESPERA_MS)
        return estilosFicticios
    }
}

// Una por cada nivel de confianza
internal val oportunidadesFicticias = listOf(
    Oportunidad(
        id = "oportunidad-ficticia-1",
        titulo = "Tu plato estrella, en primer plano",
        categoria = Categoria.PRODUCTO,
        motivo = "Tus reseñas de Google repiten el mismo plato y todavía no aparece en tus publicaciones.",
        confianza = Confianza.OBSERVADO,
        piezasSugeridas = 3
    ),
    Oportunidad(
        id = "oportunidad-ficticia-2",
        titulo = "Enseña tu terraza",
        categoria = Categoria.EXPERIENCIA,
        motivo = "Las fotos que suben tus clientes a Google enseñan la terraza, pero tu web no la menciona.",
        confianza = Confianza.ESTIMADO,
        piezasSugeridas = 2
    ),
    Oportunidad(
        id = "oportunidad-ficticia-3",
        titulo = "El menú del día, cada mañana",
        categoria = Categoria.NOVEDAD,
        motivo = "Por tu tipo de local podría atraer a quien trabaja cerca. Es una idea: aún no hay datos que lo confirmen.",
        confianza = Confianza.HIPOTESIS,
        piezasSugeridas = 1
    )
)

internal val piezasFicticias = listOf(
    PiezaReciente(
        id = "pieza-ficticia-1",
        formato = FormatoPieza.HISTORIA,
        estado = EstadoPieza.BORRADOR,
        miniaturaUrl = null,
        fecha = LocalDate.of(2026, 12, 6)
    ),
    PiezaReciente(
        id = "pieza-ficticia-2",
        formato = FormatoPieza.CARRUSEL,
        estado = EstadoPieza.PUBLICADA,
        miniaturaUrl = "https://picsum.photos/seed/society-pieza/300/300",
        fecha = LocalDate.of(2026, 12, 4)
    )
)

// Imágenes de relleno de Lorem Picsum hasta tener las del catálogo real
internal val estilosFicticios = listOf(
    Estilo("estilo-ficticio-1", "Producto en primer plano", "https://picsum.photos/seed/society-producto/400/500"),
    Estilo("estilo-ficticio-2", "Ambiente del local", "https://picsum.photos/seed/society-ambiente/400/500"),
    Estilo("estilo-ficticio-3", "Tu equipo", "https://picsum.photos/seed/society-equipo/400/500"),
    Estilo("estilo-ficticio-4", "Antes y después", "https://picsum.photos/seed/society-antes/400/500")
)
