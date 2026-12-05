package com.alanturing.society.feature.asiteveinternet.data.remote

import com.alanturing.society.feature.asiteveinternet.model.Canal
import com.alanturing.society.feature.asiteveinternet.model.ColorMarca
import com.alanturing.society.feature.asiteveinternet.model.Ficha
import com.alanturing.society.feature.asiteveinternet.model.Origen
import com.alanturing.society.feature.asiteveinternet.model.ResumenGoogle
import com.alanturing.society.feature.asiteveinternet.model.TipoCanal
import com.alanturing.society.feature.asiteveinternet.model.Tipografia

// Respuesta de GET y PATCH /restaurantes/{id}/ficha (Ficha del contrato).
// Todo es nullable: si la API manda algo raro, toModel() lo descarta en vez de romper la app
data class FichaResponse(
    val nombre: String?,
    val descripcionCorta: String?,
    val tonos: List<String>?,
    val fraseEjemplo: String?,
    val colores: List<ColorResponse>?,
    val tipografias: List<TipografiaResponse>?,
    val canales: List<CanalResponse>?,
    val origenPorCampo: Map<String, String>?,
    val version: Int?,
    val origenAlta: String?,
    val altaEstado: String?
)

data class ColorResponse(val nombre: String?, val hex: String?, val origen: String?)

data class TipografiaResponse(val rol: String?, val familia: String?, val coincidencia: Double?, val origen: String?)

data class CanalResponse(val tipo: String?, val valor: String?, val origen: String?)

// Cuerpo de PATCH /restaurantes/{id}/ficha (CambioFichaPeticion del contrato).
// Gson no escribe los campos null, así que solo viajan la versión y lo que cambia
data class CambioFichaRequest(
    val version: Int,
    val nombre: String? = null,
    val descripcionCorta: String? = null,
    val tonos: List<String>? = null,
    val fraseEjemplo: String? = null,
    val confirmada: Boolean? = null // «Todo correcto, seguir»: solo se envía true
)

// Respuesta de GET /restaurantes/{id}/resumen-google (ResumenGoogle del contrato)
data class ResumenGoogleResponse(
    val disponible: Boolean?,
    val valoracion: Double?,
    val numResenas: Int?,
    val googleMapsUri: String?
)

// Un color solo vale si viene como #RRGGBB
private val HEX_VALIDO = Regex("^#[0-9a-fA-F]{6}$")

// Pasa la respuesta al modelo de la app. Devuelve null si faltan el nombre o la versión
fun FichaResponse.toModel(): Ficha? {
    val nombreLocal = nombre ?: return null
    val versionFicha = version ?: return null
    return Ficha(
        nombre = nombreLocal,
        descripcionCorta = descripcionCorta?.takeIf { it.isNotBlank() },
        tonos = tonos.orEmpty().filter { it.isNotBlank() },
        fraseEjemplo = fraseEjemplo?.takeIf { it.isNotBlank() },
        // Los colores mal escritos se saltan; como mucho seis, como en el contrato
        colores = colores.orEmpty()
            .mapNotNull { it.hex }
            .filter { HEX_VALIDO.matches(it) }
            .take(6)
            .map { ColorMarca(it.uppercase()) },
        tipografias = tipografias.orEmpty().mapNotNull { it.toModel() },
        canales = canales.orEmpty().mapNotNull { it.toModel() },
        // Los orígenes que no se conocen se saltan
        origenPorCampo = origenPorCampo.orEmpty()
            .mapNotNull { (campo, origen) -> leerOrigen(origen)?.let { campo to it } }
            .toMap(),
        version = versionFicha,
        altaManual = origenAlta == "MANUAL"
    )
}

private fun TipografiaResponse.toModel(): Tipografia? {
    val rolTipografia = rol ?: return null
    val nombreFamilia = familia?.takeIf { it.isNotBlank() } ?: return null
    return Tipografia(rol = rolTipografia, familia = nombreFamilia, coincidencia = coincidencia)
}

private fun CanalResponse.toModel(): Canal? {
    val tipoCanal = TipoCanal.entries.firstOrNull { it.name == tipo } ?: return null
    val valorCanal = valor?.takeIf { it.isNotBlank() } ?: return null
    return Canal(tipo = tipoCanal, valor = valorCanal, origen = leerOrigen(origen))
}

private fun leerOrigen(origen: String?): Origen? = Origen.entries.firstOrNull { it.name == origen }

// La valoración solo se muestra si Google la tiene. null = «sin datos de Google»
fun ResumenGoogleResponse.toModel(): ResumenGoogle? {
    if (disponible != true) return null
    val nota = valoracion ?: return null
    return ResumenGoogle(valoracion = nota, numResenas = numResenas ?: 0)
}
