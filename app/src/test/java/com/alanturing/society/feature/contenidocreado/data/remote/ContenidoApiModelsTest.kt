package com.alanturing.society.feature.contenidocreado.data.remote

import com.alanturing.society.feature.contenidocreado.model.ErrorDiapositiva
import com.alanturing.society.feature.contenidocreado.model.EstadoDiapositiva
import com.alanturing.society.feature.contenidocreado.model.EstadoPieza
import com.alanturing.society.feature.crearcontenidograph.model.Formato
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// Comprueba que una respuesta de GET /piezas/{id} con la forma del contrato se lee bien con Gson,
// y que lo que no se entiende se descarta sin romper la app
class ContenidoApiModelsTest {

    private val gson = Gson()

    private fun leer(json: String) = gson.fromJson(json, PiezaResponse::class.java).toModel()

    @Test
    fun `lee una pieza generándose con sus diapositivas en orden`() {
        val pieza = leer(
            """
            {"id":"p1","restauranteId":"r1","formato":"CARRUSEL","idea":"Boquerones","estado":"GENERANDO",
             "tiempoRestanteSeg":40,"hashtags":[],"etiquetaIa":true,"diapositivas":[
              {"posicion":2,"estado":"GENERANDO","regeneracionesUsadas":0},
              {"posicion":1,"estado":"GENERADA","funcion":"Portada","texto":"Llegan los boquerones",
               "imagenUrl":"https://s.example/d1.jpg?token=x","regeneracionesUsadas":1},
              {"posicion":3,"estado":"PENDIENTE","regeneracionesUsadas":0}]}
            """
        )!!

        assertEquals(Formato.CARRUSEL, pieza.formato)
        assertEquals(EstadoPieza.GENERANDO, pieza.estado)
        assertEquals(40, pieza.tiempoRestanteSeg)
        assertEquals(listOf(1, 2, 3), pieza.diapositivas.map { it.posicion })
        val portada = pieza.diapositivas.first()
        assertEquals("Portada", portada.funcion)
        assertEquals("https://s.example/d1.jpg?token=x", portada.imagenUrl)
        assertEquals(1, portada.regeneracionesUsadas)
    }

    @Test
    fun `sin plan todavía no hay diapositivas`() {
        val pieza = leer("""{"id":"p1","formato":"HISTORIA","estado":"GENERANDO","diapositivas":[]}""")!!
        assertEquals(emptyList<Any>(), pieza.diapositivas)
    }

    @Test
    fun `sin id, con un formato o un estado desconocidos no hay pieza`() {
        assertNull(leer("""{"formato":"CARRUSEL","estado":"LISTA"}"""))
        assertNull(leer("""{"id":"p1","formato":"REEL","estado":"LISTA"}"""))
        assertNull(leer("""{"id":"p1","formato":"CARRUSEL","estado":"RARO"}"""))
    }

    @Test
    fun `salta las diapositivas que no entiende y vacía los textos en blanco`() {
        val pieza = leer(
            """
            {"id":"p1","formato":"CARRUSEL","estado":"LISTA","diapositivas":[
              {"estado":"GENERADA"},
              {"posicion":2,"estado":"RARO"},
              {"posicion":3,"estado":"GENERADA","texto":"  ","imagenUrl":""}]}
            """
        )!!

        val diapositiva = pieza.diapositivas.single()
        assertEquals(3, diapositiva.posicion)
        assertNull(diapositiva.texto)
        assertNull(diapositiva.imagenUrl)
        assertEquals(0, diapositiva.regeneracionesUsadas)
    }

    @Test
    fun `el motivo del error solo se lee si la diapositiva está en ERROR`() {
        val pieza = leer(
            """
            {"id":"p1","formato":"CARRUSEL","estado":"LISTA","diapositivas":[
              {"posicion":1,"estado":"ERROR","error":"MODERACION"},
              {"posicion":2,"estado":"ERROR","error":"OTRO_NUEVO"},
              {"posicion":3,"estado":"GENERADA","error":"MODERACION"}]}
            """
        )!!

        assertEquals(ErrorDiapositiva.MODERACION, pieza.diapositivas[0].error)
        assertEquals(ErrorDiapositiva.INTERNO, pieza.diapositivas[1].error)
        assertEquals(EstadoDiapositiva.GENERADA, pieza.diapositivas[2].estado)
        assertNull(pieza.diapositivas[2].error)
    }

    @Test
    fun `el cuerpo del cambio solo lleva el comentario`() {
        assertEquals(
            """{"comentario":"Que se vea más la tapa"}""",
            gson.toJson(RegenerarRequest("Que se vea más la tapa"))
        )
    }
}
