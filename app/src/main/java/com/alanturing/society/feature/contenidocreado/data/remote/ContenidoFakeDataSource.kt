package com.alanturing.society.feature.contenidocreado.data.remote

import com.alanturing.society.feature.contenidocreado.model.CAMBIOS_MAX
import com.alanturing.society.feature.contenidocreado.model.Diapositiva
import com.alanturing.society.feature.contenidocreado.model.EstadoDiapositiva
import com.alanturing.society.feature.contenidocreado.model.EstadoPieza
import com.alanturing.society.feature.contenidocreado.model.PiezaGenerada
import com.alanturing.society.feature.crearcontenidograph.model.Formato
import kotlinx.coroutines.delay
import javax.inject.Inject

// Lo que tarda en «responder», para que se vea la carga
private const val ESPERA_MS = 400L

// Como la simulación del panel web: una diapositiva más cada 4 s
private const val SEGUNDOS_POR_DIAPOSITIVA = 4
private const val DIAPOSITIVAS = 4

/**
 * Simula la generación mientras la API no tenga GET /piezas/{id} ni la ruta de regenerar
 * (SOCIETY-94, 86 y 87). Sigue la lógica de piezas.simuladas.ts del panel web. Cualquier id vale:
 * la primera vez que se pide, la pieza empieza a generarse. Las piezas solo viven en memoria.
 */
class ContenidoFakeDataSource @Inject constructor() : ContenidoDataSource {

    private class PiezaSimulada(val creadaEn: Long) {
        val cambios = IntArray(DIAPOSITIVAS)
        val regeneradaEn = LongArray(DIAPOSITIVAS)

        fun generadas(ahora: Long): Int =
            minOf(DIAPOSITIVAS, ((ahora - creadaEn) / 1000 / SEGUNDOS_POR_DIAPOSITIVA).toInt())
    }

    private val piezas = mutableMapOf<String, PiezaSimulada>()

    override suspend fun obtenerPieza(piezaId: String): RespuestaContenido {
        delay(ESPERA_MS)
        val pieza = piezas.getOrPut(piezaId) { PiezaSimulada(System.currentTimeMillis()) }
        return RespuestaContenido.Ok(modelo(piezaId, pieza, System.currentTimeMillis()))
    }

    override suspend fun regenerar(piezaId: String, posicion: Int, comentario: String): RespuestaCambio {
        delay(ESPERA_MS)
        val pieza = piezas[piezaId] ?: return RespuestaCambio.NoEncontrado
        val i = posicion - 1
        if (i !in pieza.cambios.indices) return RespuestaCambio.NoEncontrado

        val ahora = System.currentTimeMillis()
        if (pieza.generadas(ahora) < DIAPOSITIVAS) return RespuestaCambio.Conflicto
        if (pieza.cambios[i] >= CAMBIOS_MAX) return RespuestaCambio.Limite(null)

        pieza.cambios[i]++
        pieza.regeneradaEn[i] = ahora
        return RespuestaCambio.Ok(diapositiva(piezaId, pieza, i, DIAPOSITIVAS, ahora))
    }

    private fun modelo(piezaId: String, pieza: PiezaSimulada, ahora: Long): PiezaGenerada {
        val generadas = pieza.generadas(ahora)
        val generando = generadas < DIAPOSITIVAS
        val segundos = ((ahora - pieza.creadaEn) / 1000).toInt()
        return PiezaGenerada(
            id = piezaId,
            formato = Formato.CARRUSEL,
            estado = if (generando) EstadoPieza.GENERANDO else EstadoPieza.LISTA,
            tiempoRestanteSeg = if (generando) {
                (DIAPOSITIVAS - generadas) * SEGUNDOS_POR_DIAPOSITIVA - segundos % SEGUNDOS_POR_DIAPOSITIVA
            } else {
                null
            },
            diapositivas = (0 until DIAPOSITIVAS).map { diapositiva(piezaId, pieza, it, generadas, ahora) }
        )
    }

    private fun diapositiva(piezaId: String, pieza: PiezaSimulada, i: Int, generadas: Int, ahora: Long): Diapositiva {
        val posicion = i + 1
        val regenerando = ahora - pieza.regeneradaEn[i] < SEGUNDOS_POR_DIAPOSITIVA * 1000L
        val estado = when {
            i > generadas -> EstadoDiapositiva.PENDIENTE
            i == generadas || regenerando -> EstadoDiapositiva.GENERANDO
            else -> EstadoDiapositiva.GENERADA
        }
        val generada = estado == EstadoDiapositiva.GENERADA
        return Diapositiva(
            posicion = posicion,
            estado = estado,
            funcion = if (!generada) null else if (posicion == 1) "Portada" else "Diapositiva $posicion",
            texto = if (generada) "Texto simulado de la diapositiva $posicion" else null,
            // Una imagen de relleno distinta en cada cambio, para que se note que ha cambiado
            imagenUrl = if (generada) "https://picsum.photos/seed/society-$piezaId-$posicion-${pieza.cambios[i]}/1080/1350" else null,
            regeneracionesUsadas = pieza.cambios[i],
            error = null
        )
    }
}
