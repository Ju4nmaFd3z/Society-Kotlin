package com.alanturing.society.feature.asiteveinternet.data.remote

import com.alanturing.society.feature.asiteveinternet.model.Origen
import com.alanturing.society.feature.asiteveinternet.model.TipoCanal
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Comprueba que las respuestas de /ficha y /resumen-google con la forma del contrato se leen
// bien con Gson, que lo que no se entiende se descarta y que el PATCH solo manda lo que cambia
class FichaApiModelsTest {

    private val gson = Gson()

    private fun leerFicha(json: String) = gson.fromJson(json, FichaResponse::class.java).toModel()

    private fun leerResumen(json: String) = gson.fromJson(json, ResumenGoogleResponse::class.java).toModel()

    @Test
    fun `lee una ficha completa`() {
        val ficha = leerFicha(
            """
            {"nombre":"Bar El Boquerón Dorado","descripcionCorta":"Tapas en el centro",
             "tonos":["Cercano","Tradicional"],"fraseEjemplo":"¡Hoy hay boquerones!",
             "colores":[{"hex":"#1f4e79","origen":"WEB","editado":false}],
             "tipografias":[{"rol":"TITULOS","familia":"Playfair Display","coincidencia":0.92,"origen":"WEB"}],
             "canales":[{"tipo":"WEB","valor":"elboqueron.es","origen":"GOOGLE"}],
             "origenPorCampo":{"nombre":"GOOGLE","tonos":"IA"},
             "version":3,"origenAlta":"GOOGLE","altaEstado":"PENDIENTE_CONFIRMAR"}
            """
        )!!

        assertEquals("Bar El Boquerón Dorado", ficha.nombre)
        assertEquals(listOf("Cercano", "Tradicional"), ficha.tonos)
        assertEquals("#1F4E79", ficha.colores.single().hex) // se pasa a mayúsculas
        assertEquals(0.92, ficha.tipografias.single().coincidencia!!, 0.0001)
        assertEquals(TipoCanal.WEB, ficha.canales.single().tipo)
        assertEquals(Origen.GOOGLE, ficha.canales.single().origen)
        assertEquals(Origen.IA, ficha.origenPorCampo["tonos"])
        assertEquals(3, ficha.version)
        assertFalse(ficha.altaManual)
    }

    @Test
    fun `sin nombre o sin versión no hay ficha`() {
        assertNull(leerFicha("""{"version":1}"""))
        assertNull(leerFicha("""{"nombre":"Bar Pepe"}"""))
    }

    @Test
    fun `se salta lo que no entiende y tolera que falten campos`() {
        val ficha = leerFicha(
            """
            {"nombre":"Bar Pepe","version":0,"origenAlta":"MANUAL","descripcionCorta":"",
             "colores":[{"hex":"rojo"},{"hex":"#12345"},{"hex":"#ABCDEF"}],
             "canales":[{"tipo":"FAX","valor":"952"},{"tipo":"TELEFONO","valor":""},{"tipo":"INSTAGRAM","valor":"@pepe"}],
             "origenPorCampo":{"nombre":"USUARIO","tonos":"MARCIANO"}}
            """
        )!!

        assertNull(ficha.descripcionCorta) // un texto vacío se trata como si no viniera
        assertTrue(ficha.tonos.isEmpty())
        assertEquals(listOf("#ABCDEF"), ficha.colores.map { it.hex })
        assertEquals(listOf(TipoCanal.INSTAGRAM), ficha.canales.map { it.tipo })
        assertNull(ficha.canales.single().origen)
        assertEquals(mapOf("nombre" to Origen.USUARIO), ficha.origenPorCampo)
        assertTrue(ficha.altaManual)
    }

    @Test
    fun `como mucho seis colores`() {
        val colores = (1..8).joinToString(",") { """{"hex":"#00000$it"}""" }
        val ficha = leerFicha("""{"nombre":"Bar Pepe","version":1,"colores":[$colores]}""")!!
        assertEquals(6, ficha.colores.size)
    }

    @Test
    fun `la valoración solo se ve si Google la tiene`() {
        val resumen = leerResumen("""{"disponible":true,"valoracion":4.8,"numResenas":695}""")!!
        assertEquals(4.8, resumen.valoracion, 0.0001)
        assertEquals(695, resumen.numResenas)

        assertNull(leerResumen("""{"disponible":false}"""))
        assertNull(leerResumen("""{"disponible":true}"""))
        assertEquals(0, leerResumen("""{"disponible":true,"valoracion":4.0}""")!!.numResenas)
    }

    @Test
    fun `el PATCH solo lleva la versión y lo que cambia`() {
        assertEquals("""{"version":2,"tonos":["Cercano"]}""", gson.toJson(CambioFichaRequest(version = 2, tonos = listOf("Cercano"))))
        assertEquals("""{"version":5,"confirmada":true}""", gson.toJson(CambioFichaRequest(version = 5, confirmada = true)))
    }
}
