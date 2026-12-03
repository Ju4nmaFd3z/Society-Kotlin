package com.alanturing.society.feature.analisis.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// «Quedan unos N min» redondea hacia arriba, y con 0 la pantalla dice «Casi listo…»
class MinutosRestantesTest {

    @Test
    fun `redondea hacia arriba`() {
        assertEquals(1, minutosRestantes(10))
        assertEquals(1, minutosRestantes(60))
        assertEquals(2, minutosRestantes(61))
    }

    @Test
    fun `cero es casi listo y sin estimación no hay minutos`() {
        assertEquals(0, minutosRestantes(0))
        assertNull(minutosRestantes(null))
    }
}
