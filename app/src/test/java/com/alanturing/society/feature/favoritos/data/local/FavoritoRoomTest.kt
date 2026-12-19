package com.alanturing.society.feature.favoritos.data.local

import com.alanturing.society.feature.home.model.EstadoPieza
import com.alanturing.society.feature.home.model.FormatoPieza
import com.alanturing.society.feature.home.model.PiezaReciente
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

// Comprueba la traducción entre la fila de Room y la pieza de la app, sin base de datos ni Android
class FavoritoRoomTest {

    private val pieza = PiezaReciente(
        id = "pieza-ficticia-1",
        formato = FormatoPieza.CARRUSEL,
        estado = EstadoPieza.PUBLICADA,
        miniaturaUrl = "https://s.example/m1.jpg?token=x",
        fecha = LocalDate.of(2026, 12, 4)
    )

    @Test
    fun `una pieza guardada se lee igual`() {
        val fila = pieza.toEntity(guardadaEn = 1_000L)

        assertEquals("CARRUSEL", fila.formato)
        assertEquals("PUBLICADA", fila.estado)
        assertEquals(1_000L, fila.guardadaEn)
        assertEquals(pieza, fila.toModel())
    }

    @Test
    fun `una pieza sin miniatura se guarda sin miniatura`() {
        val sinMiniatura = pieza.copy(miniaturaUrl = null)

        assertEquals(sinMiniatura, sinMiniatura.toEntity(guardadaEn = 0L).toModel())
    }

    @Test
    fun `una fila con un estado que la app ya no conoce se descarta`() {
        val fila = pieza.toEntity(guardadaEn = 0L).copy(estado = "ARCHIVADA")

        assertNull(fila.toModel())
    }

    @Test
    fun `una fila con un formato que la app ya no conoce se descarta`() {
        val fila = pieza.toEntity(guardadaEn = 0L).copy(formato = "REEL")

        assertNull(fila.toModel())
    }
}
