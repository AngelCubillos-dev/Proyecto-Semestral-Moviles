package com.example.proyectomastermartini.ui

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.proyectomastermartini.data.model.RecetaApi
import com.example.proyectomastermartini.model.api.RecetasApiUiState
import com.example.proyectomastermartini.model.servidor.EstadoServidor
import com.example.proyectomastermartini.model.servidor.InscripcionFormState
import com.example.proyectomastermartini.ui.components.ServidorBanner
import com.example.proyectomastermartini.ui.screens.api.RecetasApiContent
import com.example.proyectomastermartini.ui.screens.detail.InscripcionCursoCard
import com.example.proyectomastermartini.ui.theme.MasterMartiniTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Categoría 2 · INTERFAZ con Jetpack Compose (ui-test-junit4).
 * Cada prueba dibuja un componente real de la app con un estado fijo (sin red)
 * y revisa lo que ve y toca el usuario.
 */
@RunWith(AndroidJUnit4::class)
class InterfazComposeTest {

    @get:Rule
    val composeRule = createComposeRule()

    // Mientras se espera a la API debe verse el indicador de carga.
    @Test
    fun recetas_enCarga_muestraIndicadorDeProgreso() {
        composeRule.setContent {
            MasterMartiniTheme {
                RecetasApiContent(state = RecetasApiUiState.Cargando, onRetry = {}, onOpenReceta = {}, onBack = {})
            }
        }

        composeRule.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertIsDisplayed()
    }

    // Con error se ve el mensaje y el botón Reintentar llama de nuevo a la carga.
    @Test
    fun recetas_conError_muestraMensajeYReintentarLlamaAlCallback() {
        var reintentos = 0
        composeRule.setContent {
            MasterMartiniTheme {
                RecetasApiContent(
                    state = RecetasApiUiState.Error("Sin conexión a internet."),
                    onRetry = { reintentos++ }, onOpenReceta = {}, onBack = {}
                )
            }
        }

        composeRule.onNodeWithText("Sin conexión a internet.").assertIsDisplayed()
        composeRule.onNodeWithText("Reintentar").performClick()
        assertEquals(1, reintentos)
    }

    // La lista muestra el nombre de cada receta y al tocarla se abre esa receta.
    @Test
    fun recetas_conLista_muestraNombresYAbreLaRecetaTocada() {
        var abierta: RecetaApi? = null
        val tarta = RecetaApi("52768", "Apple Frangipan Tart", "")
        val bakewell = RecetaApi("52767", "Bakewell tart", "")
        composeRule.setContent {
            MasterMartiniTheme {
                RecetasApiContent(
                    state = RecetasApiUiState.Exito(listOf(tarta, bakewell)),
                    onRetry = {}, onOpenReceta = { abierta = it }, onBack = {}
                )
            }
        }

        composeRule.onNodeWithText("Bakewell tart").assertIsDisplayed()
        composeRule.onNodeWithText("Apple Frangipan Tart").assertIsDisplayed().performClick()
        assertEquals(tarta, abierta)
    }

    // Formulario de inscripción: se ve el error de validación y lo escrito llega al ViewModel.
    @Test
    fun inscripcion_muestraErrorDeCorreoYEnviaLoQueSeEscribe() {
        var correoEscrito = ""
        var envios = 0
        composeRule.setContent {
            MasterMartiniTheme {
                InscripcionCursoCard(
                    state = InscripcionFormState(nombre = "Ana", email = "", emailError = "Ingresa un correo válido."),
                    onNombre = {},
                    onEmail = { correoEscrito = it },
                    onInscribir = { envios++ },
                    onCerrarMensajes = {}
                )
            }
        }

        composeRule.onNodeWithText("Ingresa un correo válido.").assertIsDisplayed()
        composeRule.onNodeWithText("Correo").performTextInput("ana@correo.cl")
        assertEquals("ana@correo.cl", correoEscrito)
        composeRule.onNodeWithText("Inscribirme").performClick()
        assertEquals(1, envios)
    }

    // Sin servidor se avisa que se usan los datos guardados y Reintentar vuelve a sincronizar.
    @Test
    fun avisoServidor_sinConexion_muestraMensajeYReintentar() {
        var sincronizaciones = 0
        val mensaje = "No hay conexión con el servidor: se muestran los datos guardados en el teléfono."
        composeRule.setContent {
            MasterMartiniTheme {
                ServidorBanner(EstadoServidor.SinConexion(mensaje), onReintentar = { sincronizaciones++ })
            }
        }

        composeRule.onNodeWithText(mensaje).assertIsDisplayed()
        composeRule.onNodeWithText("Reintentar").performClick()
        assertEquals(1, sincronizaciones)
    }
}
