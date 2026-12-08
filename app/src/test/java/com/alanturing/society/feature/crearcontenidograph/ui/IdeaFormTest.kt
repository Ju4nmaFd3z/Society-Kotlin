package com.alanturing.society.feature.crearcontenidograph.ui

import com.alanturing.society.feature.crearcontenidograph.model.Borrador
import com.alanturing.society.feature.crearcontenidograph.model.Condiciones
import com.alanturing.society.feature.crearcontenidograph.model.Formato
import com.alanturing.society.feature.crearcontenidograph.model.TipoPieza
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class IdeaFormTest {

    // Un plato estrella bien rellenado: no necesita condiciones
    private val boquerones = Borrador(
        formato = Formato.CARRUSEL,
        idea = "Boquerones fritos recién traídos de la lonja",
        tipo = TipoPieza.PLATO_ESTRELLA
    )

    @Test
    fun `un plato estrella sin condiciones no tiene errores`() {
        assertTrue(boquerones.validarIdea().vacios)
    }

    @Test
    fun `un borrador vacío marca formato, idea y tipo`() {
        val errores = Borrador().validarIdea()

        assertEquals(ErrorIdea.OBLIGATORIO, errores.formato)
        assertEquals(ErrorIdea.OBLIGATORIO, errores.idea)
        assertEquals(ErrorIdea.OBLIGATORIO, errores.tipo)
        assertNull(errores.condiciones) // sin tipo no se sabe si hacen falta
    }

    @Test
    fun `la idea necesita al menos diez caracteres`() {
        assertEquals(ErrorIdea.CORTA, boquerones.copy(idea = "a".repeat(9)).validarIdea().idea)
        assertNull(boquerones.copy(idea = "a".repeat(10)).validarIdea().idea)
    }

    @Test
    fun `los espacios del principio y del final no cuentan`() {
        assertEquals(ErrorIdea.OBLIGATORIO, boquerones.copy(idea = "     ").validarIdea().idea)
        assertEquals(ErrorIdea.CORTA, boquerones.copy(idea = "   boquerón   ").validarIdea().idea)
    }

    @Test
    fun `una oferta sin condiciones pide precio o fechas`() {
        val oferta = boquerones.copy(tipo = TipoPieza.OFERTA)

        assertEquals(ErrorIdea.OBLIGATORIO, oferta.validarIdea().condiciones)
        // Solo espacios cuenta como vacío
        assertEquals(ErrorIdea.OBLIGATORIO, oferta.copy(condiciones = Condiciones(fechas = "  ")).validarIdea().condiciones)
    }

    @Test
    fun `a una oferta o a un evento le basta con una condición`() {
        val soloPrecio = boquerones.copy(tipo = TipoPieza.OFERTA, condiciones = Condiciones(precio = "2x1 en cañas"))
        val soloLimites = boquerones.copy(tipo = TipoPieza.EVENTO, condiciones = Condiciones(limites = "Aforo de 40"))

        assertTrue(soloPrecio.validarIdea().vacios)
        assertTrue(soloLimites.validarIdea().vacios)
    }
}
