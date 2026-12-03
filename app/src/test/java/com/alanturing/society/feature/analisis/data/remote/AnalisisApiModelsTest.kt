package com.alanturing.society.feature.analisis.data.remote

import com.alanturing.society.feature.analisis.model.EstadoAnalisis
import com.alanturing.society.feature.analisis.model.EstadoPaso
import com.alanturing.society.feature.analisis.model.FuentePaso
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// Comprueba que una respuesta de GET /analisis/{id} con la forma del contrato se lee bien con Gson,
// y que lo que no se entiende se descarta sin romper la app
class AnalisisApiModelsTest {

    private val gson = Gson()

    private fun leer(json: String) = gson.fromJson(json, AnalisisResponse::class.java).toModel()

    @Test
    fun `lee un análisis en curso con sus pasos en orden`() {
        val analisis = leer(
            """
            {"id":"a1","estado":"EN_CURSO","tiempoRestanteSeg":95,"pasos":[
              {"orden":2,"fuente":"WEB","estado":"EN_CURSO"},
              {"orden":1,"fuente":"GOOGLE_MAPS","estado":"HECHO","detalle":"312 reseñas en Google"},
              {"orden":3,"fuente":"INSTAGRAM","estado":"OMITIDO"},
              {"orden":4,"fuente":"COLORES","estado":"PENDIENTE"},
              {"orden":5,"fuente":"FICHA_IA","estado":"PENDIENTE"}]}
            """
        )!!

        assertEquals(EstadoAnalisis.EN_CURSO, analisis.estado)
        assertEquals(listOf(1, 2, 3, 4, 5), analisis.pasos.map { it.orden })
        assertEquals(FuentePaso.GOOGLE_MAPS, analisis.pasos.first().fuente)
        assertEquals("312 reseñas en Google", analisis.pasos.first().detalle)
        assertEquals(95, analisis.tiempoRestanteSeg)
        // Hecho y omitido cuentan como terminados; en curso y pendiente, no
        assertEquals(2, analisis.pasosTerminados)
    }

    @Test
    fun `sin id o con un estado desconocido no hay análisis`() {
        assertNull(leer("""{"estado":"EN_CURSO","pasos":[]}"""))
        assertNull(leer("""{"id":"a1","estado":"RARO","pasos":[]}"""))
    }

    @Test
    fun `se salta los pasos que no entiende y tolera que falten campos opcionales`() {
        val analisis = leer(
            """
            {"id":"a1","estado":"PARCIAL","pasos":[
              {"orden":1,"fuente":"GOOGLE_MAPS","estado":"HECHO","detalle":""},
              {"orden":2,"fuente":"TIKTOK","estado":"HECHO"},
              {"fuente":"WEB","estado":"HECHO"}]}
            """
        )!!

        assertEquals(1, analisis.pasos.size)
        assertEquals(EstadoPaso.HECHO, analisis.pasos.single().estado)
        assertNull(analisis.pasos.single().detalle) // un detalle vacío se trata como si no viniera
        assertNull(analisis.tiempoRestanteSeg)
    }
}
