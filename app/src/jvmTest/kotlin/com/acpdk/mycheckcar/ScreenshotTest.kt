package com.acpdk.mycheckcar

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import dev.acpdk.core.i18n.LanguageChoice
import dev.acpdk.core.shell.ShellPreferences
import dev.acpdk.kit.Tema
import io.github.takahirom.roborazzi.captureRoboImage
import kotlinx.coroutines.runBlocking
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class ScreenshotTest {
    @Test
    fun englishLight() = screens("en-light", LanguageChoice.English, Tema.Claro)

    @Test
    fun spanishDark() = screens("es-dark", LanguageChoice.Spanish, Tema.Oscuro)

    @Test
    fun signIn() =
        runSkikoComposeUiTest(Size(WIDTH * SCALE, HEIGHT * SCALE), Density(SCALE)) {
            val graph = testGraph(connection = mockBackend())
            runBlocking { graph.preferences.set(ShellPreferences.language, LanguageChoice.English) }
            setContent { Resumed { App(graph) } }
            settle()
            onRoot().captureRoboImage("screenshots/en-light-sign-in.png")
        }

    @Test
    fun signedInSettings() =
        runSkikoComposeUiTest(Size(WIDTH * SCALE, TALL * SCALE), Density(SCALE)) {
            val secrets = MemorySecrets()
            runBlocking { secrets.write("session", "ss_test") }
            val graph = testGraph(connection = mockBackend(secrets))
            runBlocking { graph.preferences.set(ShellPreferences.language, LanguageChoice.English) }
            setContent { Resumed { App(graph) } }
            settle()
            onNodeWithContentDescription("Settings").performClick()
            settle()
            onRoot().captureRoboImage("screenshots/en-light-settings-signed-in.png")
        }

    @Test
    fun accountPagesLight() = accountPages("en-light", Tema.Claro)

    @Test
    fun accountPagesDark() = accountPages("en-dark", Tema.Oscuro)

    private fun accountPages(name: String, theme: Tema) =
        runSkikoComposeUiTest(Size(WIDTH * SCALE, HEIGHT * SCALE), Density(SCALE)) {
            val secrets = MemorySecrets()
            runBlocking { secrets.write("session", "ss_test") }
            val graph = testGraph(connection = mockBackend(secrets))
            runBlocking {
                graph.preferences.set(ShellPreferences.language, LanguageChoice.English)
                graph.preferences.set(ShellPreferences.theme, theme)
            }
            setContent { Resumed { App(graph) } }
            settle()
            onNodeWithContentDescription("Settings").performClick()
            settle()
            PAGES.forEach { (label, file) ->
                onNodeWithText(label).performScrollTo().performClick()
                settle()
                onRoot().captureRoboImage("screenshots/$name-$file.png")
                onNodeWithContentDescription("Back").performClick()
                settle()
            }
        }

    private fun screens(name: String, language: LanguageChoice, theme: Tema) =
        runSkikoComposeUiTest(Size(WIDTH * SCALE, HEIGHT * SCALE), Density(SCALE)) {
            val driver = memoryDriver()
            val graph = testGraph(driver)
            runBlocking {
                graph.preferences.set(ShellPreferences.language, language)
                graph.preferences.set(ShellPreferences.theme, theme)
            }
            setContent { Resumed { App(graph) } }
            settle()
            onRoot().captureRoboImage("screenshots/$name-empty.png")
            AppDatabase(driver).noteQueries.run {
                insert("Groceries", "Milk, bread and coffee", 2)
                insert("Ideas for the weekend", "Visit the market\nCall Ana", 1)
                insert("", "A note without a title", 0)
            }
            settle()
            onRoot().captureRoboImage("screenshots/$name-notes.png")
            onNodeWithText("Groceries").performClick()
            settle()
            onRoot().captureRoboImage("screenshots/$name-note.png")
            onNodeWithContentDescription(BACK[language] ?: "").performClick()
            settle()
            onNodeWithContentDescription(SETTINGS[language] ?: "").performClick()
            settle()
            onRoot().captureRoboImage("screenshots/$name-settings.png")
            onNodeWithText(ABOUT[language] ?: "").performClick()
            settle()
            onRoot().captureRoboImage("screenshots/$name-about.png")
        }

    private fun SkikoComposeUiTest.settle() {
        repeat(SETTLE_ROUNDS) {
            waitForIdle()
            Thread.sleep(SETTLE_PAUSE)
        }
    }

    private companion object {
        const val WIDTH = 390f
        const val HEIGHT = 844f
        const val TALL = 1400f
        const val SCALE = 2f
        const val SETTLE_ROUNDS = 6
        const val SETTLE_PAUSE = 50L
        val PAGES =
            listOf(
                "Plan" to "plan",
                "Privacy choices" to "privacy-choices",
                "Export your data" to "export",
                "Delete account" to "delete-account",
            )
        val ABOUT = mapOf(LanguageChoice.English to "About", LanguageChoice.Spanish to "Acerca de")
        val BACK = mapOf(LanguageChoice.English to "Back", LanguageChoice.Spanish to "Atrás")
        val SETTINGS = mapOf(LanguageChoice.English to "Settings", LanguageChoice.Spanish to "Ajustes")
    }
}
