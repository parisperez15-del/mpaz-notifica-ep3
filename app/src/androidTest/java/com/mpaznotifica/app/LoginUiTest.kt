package com.mpaznotifica.app

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.mpaznotifica.app.data.remote.UrlServidor
import com.mpaznotifica.app.ui.screen.LoginScreen
import com.mpaznotifica.app.ui.theme.MpazNotificaTheme
import com.mpaznotifica.app.viewmodel.MpazNotificaViewModel
import org.junit.Rule
import org.junit.Test

/**
 * EXPERIENCIA 3 - Parte 4: prueba de interfaz (Compose UI Test) de la pantalla de ingreso.
 * Se ejecuta en un emulador o dispositivo: `./gradlew connectedDebugAndroidTest`.
 */
class LoginUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun abrirLogin(modoLocal: Boolean): MpazNotificaViewModel {
        val viewModel = MpazNotificaViewModel(ApplicationProvider.getApplicationContext())
        viewModel.cambiarModo(modoLocal)
        composeRule.setContent {
            MpazNotificaTheme { LoginScreen(viewModel = viewModel, onIngresar = {}) }
        }
        return viewModel
    }

    @Test
    fun camposVaciosMuestranErrores() {
        abrirLogin(modoLocal = true)
        composeRule.onNodeWithText("Ingresar").performClick()
        composeRule.onNodeWithText("Ingresa tu correo institucional").assertExists()
        composeRule.onNodeWithText("Ingresa tu clave").assertExists()
    }

    @Test
    fun claveIncorrectaMuestraMensajeGeneral() {
        abrirLogin(modoLocal = true)
        composeRule.onNodeWithText("Correo institucional").performTextInput("inspectoria@mpaznotifica.cl")
        composeRule.onNodeWithText("Clave de acceso").performTextInput("clave-mala")
        composeRule.onNodeWithText("Ingresar").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Correo o clave incorrectos").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun dialogoServidorValidaLaDireccion() {
        abrirLogin(modoLocal = false)
        composeRule.onNodeWithText("Servidor:", substring = true).performClick()
        composeRule.onNodeWithText("Dirección del servidor").performTextClearance()
        composeRule.onNodeWithText("Dirección del servidor").performTextInput("ftp://x")
        composeRule.onNodeWithText(UrlServidor.MSG_ESQUEMA).assertExists()
        composeRule.onNodeWithText("Guardar").assertIsNotEnabled()
    }
}
