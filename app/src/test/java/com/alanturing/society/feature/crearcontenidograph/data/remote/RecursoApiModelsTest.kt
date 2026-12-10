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
}
