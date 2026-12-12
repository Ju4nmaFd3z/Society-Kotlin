package com.alanturing.society.feature.crearcontenidograph.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FotoLocalTest {

    @Test
    fun `la huella es el sha256 en hexadecimal y en minúsculas`() {
        // Vector de prueba de FIPS 180-2 para "abc"
        assertEquals(
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
            huellaSha256("abc".toByteArray())
        )
    }

    @Test
    fun `cada formato tiene sus fotos (D-16)`() {
        assertEquals(3, Formato.CARRUSEL.minFotos)
        assertEquals(5, Formato.CARRUSEL.maxFotos)
        assertEquals(1, Formato.HISTORIA.minFotos)
        assertEquals(3, Formato.HISTORIA.maxFotos)
    }

    @Test
    fun `avisa si el lado corto no llega a 1080`() {
        assertFalse(FotoSubida("r1", "u", 1080, 1350).pixelada)
        assertTrue(FotoSubida("r2", "u", 1920, 1079).pixelada)
    }
}
