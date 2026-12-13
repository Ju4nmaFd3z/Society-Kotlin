package com.alanturing.society.feature.contenidocreado.ui

import com.alanturing.society.feature.contenidocreado.model.Diapositiva
import com.alanturing.society.feature.contenidocreado.model.EstadoDiapositiva
import com.alanturing.society.feature.contenidocreado.model.EstadoPieza
import com.alanturing.society.feature.contenidocreado.model.PiezaGenerada
import com.alanturing.society.feature.crearcontenidograph.model.Formato
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ContenidoCreadoUiStateTest {

    private fun diapositiva(posicion: Int, estado: EstadoDiapositiva, cambios: Int = 0) =
        Diapositiva(posicion, estado, funcion = null, texto = null, imagenUrl = null, regeneracionesUsadas = cambios, error = null)

    private val lista = PiezaGenerada(
        id = "p1",
        formato = Formato.CARRUSEL,
        estado = EstadoPieza.LISTA,
        tiempoRestanteSeg = null,
        diapositivas = (1..3).map { diapositiva(it, EstadoDiapositiva.GENERADA) }
    )

    @Test
    fun `una pieza lista con todo generado no está en marcha y se puede publicar`() {
        assertFalse(lista.enMarcha())
        assertTrue(lista.todasGeneradas())
        assertEquals(3, lista.generadas())
    }

    @Test
    fun `sigue en marcha mientras la pieza o una diapositiva se generan`() {
        assertTrue(lista.copy(estado = EstadoPieza.GENERANDO, diapositivas = emptyList()).enMarcha())
        val regenerando = lista.con(diapositiva(2, EstadoDiapositiva.GENERANDO, cambios = 1))
        assertTrue(regenerando.enMarcha())
        assertFalse(regenerando.todasGeneradas())
    }

    @Test
    fun `sin diapositivas no se puede publicar`() {
        assertFalse(lista.copy(diapositivas = emptyList()).todasGeneradas())
    }

    @Test
    fun `solo se cambia con la pieza LISTA, sin generarse y con menos de 3 cambios`() {
        assertTrue(lista.puedeCambiar(diapositiva(1, EstadoDiapositiva.GENERADA, cambios = 2)))
        assertTrue(lista.puedeCambiar(diapositiva(1, EstadoDiapositiva.ERROR)))
        assertFalse(lista.puedeCambiar(diapositiva(1, EstadoDiapositiva.GENERADA, cambios = 3)))
        assertFalse(lista.puedeCambiar(diapositiva(1, EstadoDiapositiva.GENERANDO)))
        assertFalse(lista.copy(estado = EstadoPieza.GENERANDO).puedeCambiar(diapositiva(1, EstadoDiapositiva.GENERADA)))
    }

    @Test
    fun `el comentario va de 3 a 300 caracteres sin contar los espacios de los lados`() {
        assertFalse(comentarioValido("  ab  "))
        assertTrue(comentarioValido("abc"))
        assertTrue(comentarioValido("a".repeat(300)))
        assertFalse(comentarioValido("a".repeat(301)))
    }

    @Test
    fun `con sustituye solo la diapositiva de esa posición`() {
        val cambiada = lista.con(diapositiva(2, EstadoDiapositiva.GENERANDO, cambios = 1))
        assertEquals(listOf(EstadoDiapositiva.GENERADA, EstadoDiapositiva.GENERANDO, EstadoDiapositiva.GENERADA), cambiada.diapositivas.map { it.estado })
        assertEquals(1, cambiada.diapositivas[1].regeneracionesUsadas)
    }
}
