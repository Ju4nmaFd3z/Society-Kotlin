package com.alanturing.society.feature.asiteveinternet.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// Las reglas de M04, que son las mismas que comprueba la API en PATCH /ficha
class EdicionFichaTest {

    @Test
    fun `separa los tonos por comas y quita los huecos`() {
        assertEquals(listOf("Cercano", "Tradicional", "Apetitoso"), separarTonos("Cercano, Tradicional , ,Apetitoso"))
        assertEquals(emptyList<String>(), separarTonos(" , "))
    }

    @Test
    fun `el nombre tiene entre 2 y 80 caracteres`() {
        assertEquals(ErrorCampo.NOMBRE_LONGITUD, errorNombre("A"))
        assertEquals(ErrorCampo.NOMBRE_LONGITUD, errorNombre(" ".repeat(10)))
        assertEquals(ErrorCampo.NOMBRE_LONGITUD, errorNombre("a".repeat(81)))
        assertNull(errorNombre("Bar Pepe"))
    }

    @Test
    fun `un texto que ya existía no se puede borrar y no pasa de 200`() {
        assertEquals(ErrorCampo.TEXTO_VACIO, errorTexto("  ", habiaTexto = true))
        assertNull(errorTexto("", habiaTexto = false))
        assertEquals(ErrorCampo.TEXTO_LARGO, errorTexto("a".repeat(201), habiaTexto = false))
        assertNull(errorTexto("a".repeat(200), habiaTexto = true))
    }

    @Test
    fun `de 1 a 5 tonos, cortos y sin repetir`() {
        assertEquals(ErrorCampo.TONOS_VACIOS, errorTonos(emptyList()))
        assertEquals(ErrorCampo.TONOS_DEMASIADOS, errorTonos(listOf("a", "b", "c", "d", "e", "f")))
        assertEquals(ErrorCampo.TONO_LARGO, errorTonos(listOf("a".repeat(31))))
        assertEquals(ErrorCampo.TONOS_REPETIDOS, errorTonos(listOf("Cercano", "Cercano")))
        assertNull(errorTonos(listOf("Cercano", "Tradicional")))
    }
}
