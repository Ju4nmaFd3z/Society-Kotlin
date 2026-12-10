package com.alanturing.society.feature.crearcontenidograph.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReferenciaFormTest {

    @Test
    fun `admite JPEG y PNG de hasta 10 MB`() {
        assertNull(comprobarReferencia("image/jpeg", 200_000))
        assertNull(comprobarReferencia("image/png", REFERENCIA_MAX_BYTES))
    }

    @Test
    fun `rechaza otros formatos antes de mirar el tamaño`() {
        assertEquals(AvisoEstetica.FORMATO, comprobarReferencia("image/webp", 1_000))
        assertEquals(AvisoEstetica.FORMATO, comprobarReferencia("image/gif", REFERENCIA_MAX_BYTES + 1))
        assertEquals(AvisoEstetica.FORMATO, comprobarReferencia(null, 1_000))
    }

    @Test
    fun `rechaza lo que pasa de 10 MB`() {
        assertEquals(AvisoEstetica.TAMANO, comprobarReferencia("image/png", REFERENCIA_MAX_BYTES + 1))
    }

    @Test
    fun `sin tamaño conocido deja que decida la API`() {
        assertNull(comprobarReferencia("image/jpeg", null))
    }
}
