package com.alanturing.society.feature.favoritos.data.local

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.alanturing.society.core.AppDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

// Prueba las consultas de FavoritoDao contra un SQLite de verdad, en memoria: cada prueba empieza vacía
@RunWith(AndroidJUnit4::class)
class FavoritoDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: FavoritoDao

    private fun fila(id: String, guardadaEn: Long) = PiezaFavoritaEntity(
        id = id,
        formato = "CARRUSEL",
        estado = "BORRADOR",
        miniaturaUrl = null,
        fecha = 20_791L,
        guardadaEn = guardadaEn
    )

    @Before
    fun abrir() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        dao = database.favoritoDao()
    }

    @After
    fun cerrar() {
        database.close()
    }

    @Test
    fun guardarDosVecesLaMismaPiezaDejaUnaFila() = runBlocking {
        dao.guardar(fila("p1", guardadaEn = 1L))
        dao.guardar(fila("p1", guardadaEn = 2L))

        val todas = dao.todas().first()
        assertEquals(1, todas.size)
        assertEquals(2L, todas.single().guardadaEn)
    }

    @Test
    fun quitarBorraSoloEsaPieza() = runBlocking {
        dao.guardar(fila("p1", guardadaEn = 1L))
        dao.guardar(fila("p2", guardadaEn = 2L))

        dao.quitar("p1")

        assertEquals(listOf("p2"), dao.todas().first().map { it.id })
    }

    @Test
    fun lasUltimasMarcadasSalenPrimero() = runBlocking {
        dao.guardar(fila("vieja", guardadaEn = 1L))
        dao.guardar(fila("nueva", guardadaEn = 5L))

        assertEquals(listOf("nueva", "vieja"), dao.todas().first().map { it.id })
    }

    @Test
    fun sinFavoritasLaListaEstaVacia() = runBlocking {
        assertTrue(dao.todas().first().isEmpty())
    }
}
