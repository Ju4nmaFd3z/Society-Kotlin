package com.alanturing.society.feature.crearcontenidograph.data.remote

import com.alanturing.society.feature.crearcontenidograph.model.Borrador
import com.alanturing.society.feature.crearcontenidograph.model.Condiciones
import com.alanturing.society.feature.crearcontenidograph.model.Formato
import com.alanturing.society.feature.crearcontenidograph.model.TipoPieza
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PiezaApiModelsTest {

    private val gson = Gson()
    private val fotos = listOf("f1", "f2", "f3")

    private val novedad = Borrador(
        campanaId = "campana_1",
        formato = Formato.CARRUSEL,
        idea = "  Llegan los boquerones de la lonja  ",
        tipo = TipoPieza.NOVEDAD,
        referenciaId = "ref_1"
    )

    @Test
    fun `una novedad no lleva condiciones ni campanaId`() {
        assertEquals(
            """{"formato":"CARRUSEL","idea":"Llegan los boquerones de la lonja","tipo":"NOVEDAD","referenciaId":"ref_1","recursoIds":["f1","f2","f3"],"derechosAceptados":true}""",
            gson.toJson(novedad.toRequest(fotos))
        )
    }

    @Test
    fun `una oferta solo manda las condiciones que tienen texto`() {
        val oferta = novedad.copy(tipo = TipoPieza.OFERTA, condiciones = Condiciones(precio = " 2x1 en cañas ", fechas = "  "))
        assertEquals("""{"precio":"2x1 en cañas"}""", gson.toJson(oferta.toRequest(fotos)?.condiciones))
    }

    @Test
    fun `las fotos van en el orden de las miniaturas`() {
        assertEquals(listOf("f3", "f1"), novedad.toRequest(listOf("f3", "f1"))?.recursoIds)
    }

    @Test
    fun `sin formato, tipo o referencia no hay petición`() {
        assertNull(novedad.copy(formato = null).toRequest(fotos))
        assertNull(novedad.copy(tipo = null).toRequest(fotos))
        assertNull(novedad.copy(referenciaId = null).toRequest(fotos))
    }
}
