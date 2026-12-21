package com.alanturing.society.feature.crearcontenidograph.ui

import com.alanturing.society.feature.crearcontenidograph.model.Borrador
import com.alanturing.society.feature.crearcontenidograph.model.Formato
import com.alanturing.society.feature.crearcontenidograph.model.Procedencia
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FotosFormTest {

    private fun lista(id: String) = FotoElegida(id, "content://$id", Procedencia.GALERIA, EstadoFoto.Lista("rec_$id", pixelada = false))

    private val carrusel = CrearContenidoUiState(
        borrador = Borrador(formato = Formato.CARRUSEL),
        fotos = listOf(lista("a"), lista("b"), lista("c")),
        derechos = true
    )

    @Test
    fun `tres fotos listas y la casilla bastan para un carrusel`() {
        assertNull(carrusel.comprobarFotos())
        assertEquals(2, carrusel.huecos)
    }

    @Test
    fun `los ids van en el orden de las miniaturas y sin las que no están listas`() {
        val estado = carrusel.copy(
            fotos = listOf(lista("c"), FotoElegida("x", "", Procedencia.CAMARA, EstadoFoto.Subiendo), lista("a"))
        )
        assertEquals(listOf("rec_c", "rec_a"), estado.recursoIds)
    }

    @Test
    fun `con una foto subiendo o fallida hay que esperar`() {
        val subiendo = carrusel.copy(fotos = carrusel.fotos + FotoElegida("d", "", Procedencia.CAMARA, EstadoFoto.Subiendo))
        val fallida = carrusel.copy(fotos = carrusel.fotos + FotoElegida("e", "", Procedencia.GALERIA, EstadoFoto.Fallida(MotivoFallo.SUBIDA)))
        assertEquals(AvisoFotos.PENDIENTES, subiendo.comprobarFotos())
        assertEquals(AvisoFotos.PENDIENTES, fallida.comprobarFotos())
    }

    @Test
    fun `un carrusel vale con una foto pero no sin ninguna`() {
        assertNull(carrusel.copy(fotos = carrusel.fotos.take(1)).comprobarFotos())
        assertEquals(AvisoFotos.FALTAN, carrusel.copy(fotos = emptyList()).comprobarFotos())
    }

    @Test
    fun `una historia vale con una foto y admite tres`() {
        val historia = carrusel.copy(borrador = Borrador(formato = Formato.HISTORIA), fotos = listOf(lista("a")))
        assertNull(historia.comprobarFotos())
        assertEquals(2, historia.huecos)
    }

    @Test
    fun `sin la casilla de derechos no se crea`() {
        assertEquals(AvisoFotos.DERECHOS, carrusel.copy(derechos = false).comprobarFotos())
    }
}
