package com.alanturing.society

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.alanturing.society.feature.asiteveinternet.model.ColorMarca
import com.alanturing.society.feature.crearcontenidograph.model.*
import com.alanturing.society.feature.crearcontenidograph.ui.*
import com.alanturing.society.feature.contenidocreado.model.*
import com.alanturing.society.feature.contenidocreado.ui.*
import com.alanturing.society.feature.publicarcontenido.ui.PublicarContenidoScreen
import com.alanturing.society.ui.theme.SocietyTheme
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class ContenidoUiTest {
    @get:Rule val ui = createComposeRule()
    private val fotos = listOf(R.drawable.foto_boquerones, R.drawable.foto_terraza, R.drawable.foto_tortilla)
    private val borrador = Borrador(formato = Formato.CARRUSEL, tipo = TipoPieza.PLATO_ESTRELLA,
        idea = "Queremos enseñar los boquerones recién fritos del mediodía, con la terraza de fondo.")
    private val lista get() = PiezaGenerada("demo", Formato.CARRUSEL, EstadoPieza.LISTA, null,
        fotos.mapIndexed { i, foto -> Diapositiva(i + 1, EstadoDiapositiva.GENERADA, null, null, recurso(foto), 0, null) })

    @Test fun idea() {
        val datos = mutableStateOf(borrador)
        ui.setContent {
            SocietyTheme {
                CrearContenidoScreen(CrearContenidoUiState(datos.value), {},
                    { datos.value = datos.value.copy(formato = it) }, { datos.value = datos.value.copy(idea = it) },
                    { datos.value = datos.value.copy(tipo = it) }, {}, {})
            }
        }
        ui.onNodeWithText("Historia").performClick()
        ui.onNodeWithText("Historia").assertIsSelected()
        ui.onNodeWithText("Oferta").performScrollTo().performClick()
        ui.onNodeWithText("Condiciones").performScrollTo().assertIsDisplayed()
    }

    @Test fun referencia() {
        val catalogo = Catalogo(
            listOf(Referencia("a", "De la lonja", recurso(fotos[0]), emptyList()),
                Referencia("b", "Al sol", recurso(fotos[1]), emptyList())),
            EsteticaLocal(listOf(ColorMarca("#1754E4"), ColorMarca("#FFDA50")), listOf("Cercano", "malagueño", "alegre"))
        )
        val estado = mutableStateOf(CrearContenidoUiState(borrador, estetica = PantallaEstetica.Error))
        ui.setContent {
            SocietyTheme {
                EleccionEstiloScreen(estado.value, {},
                    { estado.value = estado.value.copy(estetica = PantallaEstetica.ConDatos(catalogo)) },
                    { estado.value = estado.value.copy(borrador = borrador.copy(referenciaId = it)) },
                    { _, _, _, _ -> }, {})
            }
        }
        ui.onNodeWithText("Reintentar").performClick()
        ui.onNodeWithText("De la lonja").performScrollTo().performClick()
        ui.onNodeWithText("De la lonja").assertIsSelected()
    }

    @Test fun seleccionDeFotos() {
        val seleccion = fotos.mapIndexed { i, id -> FotoElegida("$i", recurso(id), null, EstadoFoto.Lista("$i", false)) }
        val estado = mutableStateOf(CrearContenidoUiState(borrador, fotos = seleccion))
        ui.setContent {
            SocietyTheme {
                FotosLocalScreen(estado.value, {}, { _, _ -> },
                    { id -> estado.value = estado.value.copy(fotos = seleccion.filterNot { it.clave == id }) },
                    {}, {}, {}, {}, {}, { estado.value = estado.value.copy(derechos = it) }, {})
            }
        }
        ui.onNode(isToggleable()).performScrollTo().performClick().assertIsOn()
        ui.onAllNodesWithContentDescription("Quitar foto").onFirst().performScrollTo().performClick()
        ui.onNodeWithText("2 / 5").assertExists()
    }

    @Test fun generacionYResultado() {
        val generando = lista.copy(estado = EstadoPieza.GENERANDO, tiempoRestanteSeg = 45,
            diapositivas = lista.diapositivas.map { it.copy(estado = EstadoDiapositiva.GENERANDO, imagenUrl = null) })
        val estado = mutableStateOf(ContenidoCreadoUiState(PantallaContenido.ConPieza(generando)))
        var abrir = false
        ui.setContent {
            SocietyTheme {
                ContenidoCreadoScreen(estado.value, {}, { estado.value = estado.value.copy(actual = it) },
                    {}, {}, { abrir = true }, {})
            }
        }
        ui.onNodeWithText("Descripción y hashtags").assertDoesNotExist()
        ui.runOnIdle { estado.value = ContenidoCreadoUiState(PantallaContenido.ConPieza(lista)) }
        ui.onNodeWithText("Descripción y hashtags").assertIsEnabled()
        ui.onNodeWithContentDescription("Diapositiva 2").performScrollTo().performClick()
        ui.runOnIdle { assertEquals(2, estado.value.actual) }
        ui.onNodeWithText("Descripción y hashtags").performClick()
        ui.runOnIdle { assertTrue(abrir) }
    }

    @Test fun publicacionSoloSimulada() {
        var salir = false
        ui.setContent { SocietyTheme { PublicarContenidoScreen(lista, {}, { salir = true }) } }
        ui.onNodeWithText("pendiente de integración", substring = true).assertExists()
        ui.onNodeWithContentDescription("Descripción").performTextInput("Hoy en la terraza")
        ui.onNodeWithText("Simular publicación").performClick()
        ui.onNodeWithText("No se ha publicado nada", substring = true).assertExists()
        ui.onNodeWithText("Volver al inicio").performClick()
        ui.runOnIdle { assertTrue(salir) }
    }
}
