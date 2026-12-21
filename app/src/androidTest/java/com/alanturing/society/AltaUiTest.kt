package com.alanturing.society

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.alanturing.society.feature.empezamos.model.PlacePhoto
import com.alanturing.society.feature.acceso.model.ErrorAcceso
import com.alanturing.society.feature.acceso.ui.AccesoScreen
import com.alanturing.society.feature.acceso.ui.AccesoUiState
import com.alanturing.society.feature.bienvenida.ui.BienvenidaScreen
import com.alanturing.society.feature.empezamos.model.Local
import com.alanturing.society.feature.empezamos.ui.ConfirmPlaceState
import com.alanturing.society.feature.empezamos.ui.EmpezamosScreen
import com.alanturing.society.feature.empezamos.ui.EmpezamosUiState
import com.alanturing.society.ui.theme.SocietyTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AltaUiTest {
    @get:Rule val ui = createComposeRule()

    @Test fun bienvenidaDistingueLasDosEntradas() {
        var entrada = ""
        ui.setContent {
            SocietyTheme {
                BienvenidaScreen(onCrearCuenta = { entrada = "alta" }, onYaTengoCuenta = { entrada = "sesion" })
            }
        }
        ui.onNodeWithText("Crear mi cuenta").performScrollTo().performClick()
        ui.runOnIdle { assertEquals("alta", entrada) }
        ui.onNodeWithText("Ya tengo cuenta").performScrollTo().performClick()
        ui.runOnIdle { assertEquals("sesion", entrada) }
    }

    @Test fun registroExigeConsentimientoYPermiteReintentar() {
        val estado = mutableStateOf<AccesoUiState>(AccesoUiState.Formulario)
        ui.setContent {
            SocietyTheme {
                AccesoScreen(estado.value, { _, _, _ -> estado.value = AccesoUiState.Enviando }, {})
            }
        }
        val crear = ui.onNode(hasText("Crear cuenta") and hasClickAction())
        crear.assertIsNotEnabled()
        ui.onNodeWithText("Iniciar sesión").performScrollTo().performClick()
        ui.onNodeWithText("Entrar").assertIsNotEnabled()
        crear.performScrollTo().performClick()
        ui.onNodeWithContentDescription("Correo electrónico").performTextInput("prueba@example.invalid")
        ui.onNodeWithContentDescription("Contraseña").performTextInput("ficticio")
        ui.onNodeWithContentDescription("Mostrar contraseña").performClick()
        ui.onNodeWithContentDescription("Ocultar contraseña").performClick()
        crear.assertIsNotEnabled()
        ui.onNode(isToggleable()).performScrollTo().performClick()
        crear.assertIsEnabled().performScrollTo().performClick()
        ui.onNodeWithText("Comprobando…").assertExists()
        ui.runOnIdle { estado.value = AccesoUiState.Error(ErrorAcceso.SIN_CONEXION) }
        ui.onNodeWithText("Sin conexión", substring = true).assertExists()
        crear.assertIsEnabled()
        ui.onNodeWithContentDescription("Correo electrónico").assertTextContains("prueba@example.invalid")
    }

    @Test fun busquedaRecuperaLaConsultaYConfirmaSoloConPermiso() {
        val estado = mutableStateOf<EmpezamosUiState>(EmpezamosUiState.Inicial)
        val confirmacion = mutableStateOf<ConfirmPlaceState?>(null)
        val local = Local("1", "La Terraza", "Calle del Sol, 12", 4.7, 42, listOf(PlacePhoto("ficticia", emptyList())), null)
        var consulta = ""
        ui.setContent {
            SocietyTheme {
                EmpezamosScreen(
                    estado = estado.value, confirm = confirmacion.value,
                    onBuscar = { consulta = it; estado.value = EmpezamosUiState.Cargando },
                    onReintentar = { estado.value = EmpezamosUiState.Vacio },
                    onEsMiLocal = { confirmacion.value = ConfirmPlaceState(it) },
                    onConfirmarLocal = { confirmacion.value = ConfirmPlaceState(local, saving = true) },
                    onCerrarModal = { confirmacion.value = null },
                    onAltaManual = {}, onVolver = {}, onVerMas = {}
                )
            }
        }
        ui.onNodeWithContentDescription("Volver").assertIsDisplayed()
        val campo = ui.onNode(hasSetTextAction())
        campo.performTextInput("La")
        ui.onNodeWithContentDescription("Buscar").assertIsNotEnabled()
        campo.performTextReplacement(" La Terraza ")
        campo.performImeAction()
        ui.onNodeWithText("Buscando en Google Maps…").assertExists()
        ui.runOnIdle {
            assertEquals("La Terraza", consulta)
            estado.value = EmpezamosUiState.Error
        }
        ui.onNodeWithText("Reintentar").performClick()
        campo.assertTextContains(" La Terraza ")
        ui.onNodeWithText("No hay coincidencias").assertExists()
        ui.runOnIdle {
            estado.value = EmpezamosUiState.ConDatos(
                listOf(local, local.copy(id = "2", name = "La Terraza del Puerto")),
                photoUrls = mapOf("1" to recurso(R.drawable.foto_terraza), "2" to recurso(R.drawable.foto_boquerones))
            )
        }
        ui.onAllNodesWithText("Es mi local").onFirst().performScrollTo().performClick()
        val confirmar = ui.onNode(hasText("Es mi local") and hasAnyAncestor(isDialog()))
        confirmar.assertIsNotEnabled()
        ui.onNode(isToggleable()).performClick()
        confirmar.assertIsEnabled().performClick()
        ui.onNodeWithText("Guardando…").assertExists()
    }
}
