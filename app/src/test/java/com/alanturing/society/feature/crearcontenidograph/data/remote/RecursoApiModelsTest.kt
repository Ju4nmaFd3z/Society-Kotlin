package com.alanturing.society.feature.crearcontenidograph.data.remote

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecursoApiModelsTest {

    private val gson = Gson()

    private fun leerReferencias(json: String): List<ReferenciaResponse> =
        gson.fromJson(json, object : TypeToken<List<ReferenciaResponse>>() {}.type)

    @Test
    fun `lee el catálogo de referencias`() {
        val referencias = leerReferencias(
            """
            [{"id":"ref_1","titulo":"Taberna cálida","imagenUrl":"https://s.example/1.jpg?token=a","etiquetas":["cálido","madera"]},
             {"id":"ref_2","titulo":"Neón","imagenUrl":"https://s.example/2.jpg","etiquetas":[]}]
            """
        ).mapNotNull { it.toModel() }

        assertEquals(listOf("ref_1", "ref_2"), referencias.map { it.id })
        assertEquals("Taberna cálida", referencias[0].titulo)
        assertEquals(listOf("cálido", "madera"), referencias[0].etiquetas)
    }

    @Test
    fun `sin id o sin imagen la referencia se descarta`() {
        val referencias = leerReferencias(
            """
            [{"titulo":"Sin id","imagenUrl":"https://s.example/1.jpg"},
             {"id":"ref_2","titulo":"Sin imagen","imagenUrl":""},
             {"id":"ref_3","imagenUrl":"https://s.example/3.jpg","etiquetas":["", "luz"]}]
            """
        ).mapNotNull { it.toModel() }

        val unica = referencias.single()
        assertEquals("ref_3", unica.id)
        assertEquals("", unica.titulo) // sin título se puede elegir igual
        assertEquals(listOf("luz"), unica.etiquetas)
    }

    @Test
    fun `lee la URL firmada de la subida`() {
        val subida = gson.fromJson(
            """{"urlSubida":"https://s.example/subir?token=b","storagePath":"referencias/u1/a.png"}""",
            SubidaResponse::class.java
        )
        assertEquals("referencias/u1/a.png", subida.storagePath)
        assertTrue(subida.urlSubida!!.startsWith("https://"))
        assertNull(gson.fromJson("{}", SubidaResponse::class.java).urlSubida)
    }

    @Test
    fun `los cuerpos llevan los nombres del contrato`() {
        assertEquals("""{"destino":"REFERENCIA","mime":"image/png"}""", gson.toJson(SubidaRequest("REFERENCIA", "image/png")))
        assertEquals("""{"storagePath":"referencias/u1/a.png","titulo":"Mi bar"}""", gson.toJson(ReferenciaRequest("referencias/u1/a.png", "Mi bar")))
    }

    @Test
    fun `lee una página de fotos y descarta las que no se pueden usar`() {
        val pagina = gson.fromJson(
            """
            {"datos":[
              {"id":"0f8fad5b-d9cb-469f-a165-70867728950e","url":"https://s.example/r1.jpg?token=c","mime":"image/jpeg","ancho":1080,"alto":1350,"bytes":420000,"naturaleza":"REAL","procedencia":"CAMARA","creadoEn":"2026-12-12T10:00:00Z"},
              {"url":"https://s.example/sin-id.jpg","ancho":10,"alto":10},
              {"id":"7c9e6679-7425-40de-944b-e07fc1f90ae7","url":"","ancho":10,"alto":10}
            ],"total":45,"pagina":2,"tamano":20}
            """,
            PaginaRecursosResponse::class.java
        ).toModel()

        val foto = pagina.fotos.single()
        assertEquals("0f8fad5b-d9cb-469f-a165-70867728950e", foto.recursoId)
        assertEquals(1080, foto.ancho)
        assertTrue(pagina.hayMas) // 2 × 20 = 40 de 45
    }

    @Test
    fun `en la última página ya no hay más`() {
        val pagina = gson.fromJson("""{"datos":[],"total":40,"pagina":2,"tamano":20}""", PaginaRecursosResponse::class.java).toModel()
        assertEquals(false, pagina.hayMas)
        assertEquals(false, gson.fromJson("{}", PaginaRecursosResponse::class.java).toModel().hayMas)
    }

    @Test
    fun `el cuerpo de la foto lleva los nombres del contrato`() {
        val cuerpo = RecursoRequest(
            storagePath = "u1/a.jpg",
            mime = "image/jpeg",
            ancho = 1080,
            alto = 1350,
            bytes = 420000,
            sha256 = "ab",
            procedencia = "GALERIA"
        )
        assertEquals(
            """{"storagePath":"u1/a.jpg","mime":"image/jpeg","ancho":1080,"alto":1350,"bytes":420000,"sha256":"ab","procedencia":"GALERIA","derechosAceptados":true}""",
            gson.toJson(cuerpo)
        )
    }
}
