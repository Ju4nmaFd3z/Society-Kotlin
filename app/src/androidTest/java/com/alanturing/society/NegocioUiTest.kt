package com.alanturing.society

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.alanturing.society.feature.altamanual.ui.*
import com.alanturing.society.feature.arranque.model.PlaceType
import com.alanturing.society.feature.analisis.model.*
import com.alanturing.society.feature.analisis.ui.*
import com.alanturing.society.feature.asiteveinternet.model.*
import com.alanturing.society.feature.asiteveinternet.ui.*
import com.alanturing.society.feature.home.ui.*
import com.alanturing.society.feature.home.model.*
import com.alanturing.society.ui.theme.SocietyTheme
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class NegocioUiTest {
    @get:Rule val ui = createComposeRule()
    private val nombre = "El Boquerón Dorado"

    @Test fun altaManual() {
        val form = ManualForm(name = nombre, type = PlaceType.BAR, address = "Calle Larios, 12", town = "Málaga")
        val estado = mutableStateOf(AltaManualUiState(form))
        ui.setContent {
            SocietyTheme {
                AltaManualScreen(estado.value, {}, {}, {}, {}, {}, {}, {},
                    { estado.value = estado.value.copy(errors = form.validate()) }, {})
            }
        }
        ui.onNodeWithText("Guardar y analizar").performClick()
        ui.onNodeWithText("Tienes que marcar la casilla para continuar").performScrollTo().assertIsDisplayed()
    }

    @Test fun analisis() {
        val pasos = FuentePaso.entries.mapIndexed { i, fuente ->
            PasoAnalisis(i + 1, fuente, listOf(EstadoPaso.HECHO, EstadoPaso.HECHO, EstadoPaso.OMITIDO,
                EstadoPaso.EN_CURSO, EstadoPaso.PENDIENTE)[i], null)
        }
        val pantalla = PantallaAnalisis.EnCurso(pasos, 3, 2)
        val estado = mutableStateOf(AnalisisUiState(nombre))
        ui.setContent {
            SocietyTheme {
                AnalisisScreen(estado.value, { estado.value = estado.value.copy(mostrarCancelar = true) },
                    { estado.value = AnalisisUiState(nombre, pantalla) }, {}, {},
                    { estado.value = estado.value.copy(mostrarCancelar = false) })
            }
        }
        ui.onNodeWithText("Cargando…").assertExists()
        ui.runOnIdle { estado.value = AnalisisUiState(nombre, PantallaAnalisis.Error(MotivoError.TIEMPO_AGOTADO)) }
        ui.onNodeWithText("Reintentar").performScrollTo().performClick()
        ui.onNodeWithText("60%").assertExists()
        ui.onNodeWithContentDescription("Cerrar").performScrollTo().performClick()
        ui.onNode(isDialog()).assertExists()
    }

    @Test fun fichaYEdicion() {
        val ficha = Ficha(nombre, "Pescaíto frito y tapas de toda la vida en el centro de Málaga.",
            listOf("Cercano", "malagueño", "alegre"), "Hoy hay boquerones recién traídos de la lonja.",
            emptyList(), emptyList(), emptyList(), mapOf("tonos" to Origen.IA), 1, false)
        val estado = mutableStateOf(AsiTeVeInternetUiState(PantallaFicha.ConDatos(ficha), ResumenGoogle(4.8, 695)))
        var guardado = ""
        ui.setContent {
            SocietyTheme {
                AsiTeVeInternetScreen(estado.value, null, {}, { estado.value = estado.value.copy(edicion = it) },
                    {}, { nuevo, _ -> guardado = nuevo }, { _, _ -> }, {})
            }
        }
        ui.onAllNodesWithContentDescription("Editar").onFirst().performScrollTo().performClick()
        ui.onNode(isDialog()).assertExists()
        ui.onNodeWithContentDescription("Nombre").performTextReplacement("A")
        ui.onNodeWithText("Guardar").assertIsNotEnabled()
        ui.onNodeWithContentDescription("Nombre").performTextReplacement("La Terraza")
        ui.onNodeWithText("Guardar").performScrollTo().performClick()
        ui.runOnIdle { assertEquals("La Terraza", guardado) }
    }

    @Test fun inicio() {
        val datos = HomeUiState.ConDatos(nombre, null,
            listOf(Oportunidad("1", "Tu plato estrella", Categoria.PRODUCTO, "Prueba", Confianza.OBSERVADO, 3)),
            emptyList(), listOf(Estilo("1", "De la lonja", recurso(R.drawable.foto_boquerones))))
        val estado = mutableStateOf<HomeUiState>(HomeUiState.Error)
        var crear = false
        ui.setContent {
            SocietyTheme { HomeScreen(estado.value, { estado.value = datos }, { crear = true }, {}, {}, {}, {}, {}) }
        }
        ui.onNodeWithText("Reintentar").performClick()
        ui.onNodeWithText(nombre).assertIsDisplayed()
        ui.onNodeWithText("Crear").performClick()
        ui.runOnIdle { assertTrue(crear) }
    }
}
