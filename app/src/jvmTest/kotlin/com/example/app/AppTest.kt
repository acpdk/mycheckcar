package com.example.app

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.ComposeUiTest
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class AppTest {
    private fun ComposeUiTest.waitForText(text: String) = waitFor { onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }

    private fun ComposeUiTest.waitFor(condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + TIMEOUT
        while (true) {
            if (mainClock.autoAdvance) waitForIdle() else mainClock.advanceTimeBy(FRAME)
            if (condition()) return
            check(System.currentTimeMillis() < deadline) { "Condition not met within $TIMEOUT ms" }
            Thread.sleep(POLL)
        }
    }

    @Test
    fun writeANoteDeleteItAndUndo() =
        runComposeUiTest {
            setContent { Resumed { App(testGraph()) } }
            waitForText("No notes yet")
            onNodeWithText("New note").performClick()
            waitFor { onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty() }
            onAllNodes(hasSetTextAction()).onFirst().performTextInput("Groceries")
            onNodeWithContentDescription(BACK).performClick()
            waitForText("Groceries")
            waitFor {
                onAllNodesWithContentDescription("Delete note").fetchSemanticsNodes().isNotEmpty().also { opened ->
                    if (!opened) onAllNodesWithText("Groceries").onFirst().performClick()
                }
            }
            mainClock.autoAdvance = false
            onNodeWithContentDescription("Delete note").performClick()
            waitForText("Note deleted")
            onNodeWithText("Undo").performClick()
            waitForText("Groceries")
        }

    @Test
    fun settingsSwitchTheLanguage() =
        runComposeUiTest {
            setContent { Resumed { App(testGraph()) } }
            waitForText("No notes yet")
            onNodeWithContentDescription("Settings").performClick()
            waitForText("Appearance")
            onNode(hasText("Same as the device")).performClick()
            onNodeWithText("Español").performClick()
            waitForText("Apariencia")
            onNodeWithText("Acerca de").performClick()
            waitForText("Tus datos se quedan en tus dispositivos. Sin cuentas, sin nube y sin telemetría.")
            waitForText("Política de privacidad")
            waitForText("Condiciones de uso")
        }

    @Test
    fun signInThroughTheBackendAndSignOut() =
        runComposeUiTest {
            setContent { Resumed { App(testGraph(connection = mockBackend())) } }
            waitForText("Sign in")
            val fields = onAllNodes(hasSetTextAction())
            fields[0].performTextInput("ada@example.com")
            fields[1].performTextInput("quiet violet harbor lamp")
            onAllNodesWithText("Sign in")[1].performClick()
            waitForText("No notes yet")
            onNodeWithContentDescription("Settings").performClick()
            waitForText("Ada's workspace")
            onNodeWithText("Members").performClick()
            waitForText("Grace Hopper")
            onNodeWithContentDescription(BACK).performClick()
            waitForText("Ada Lovelace")
            onNodeWithText("Sign out").performClick()
            waitForText("Use the email and password of your account.")
        }

    @Test
    fun signUpEndsWaitingForTheEmail() =
        runComposeUiTest {
            setContent { Resumed { App(testGraph(connection = mockBackend())) } }
            waitForText("Create an account")
            onAllNodesWithText("Create an account").onFirst().performClick()
            waitForText("Create account")
            val fields = onAllNodes(hasSetTextAction())
            fields[0].performTextInput("Ada")
            fields[1].performTextInput("ada@example.com")
            fields[2].performTextInput("quiet violet harbor lamp")
            assertTrue(onAllNodesWithText("terms of use", substring = true).fetchSemanticsNodes().isNotEmpty())
            onNodeWithText("Create account").performClick()
            waitForText("Check your email")
            onNodeWithText("Back to sign in").performClick()
            waitForText("Use the email and password of your account.")
        }

    @Test
    fun exportYourDataAndScheduleTheDeletion() =
        runComposeUiTest {
            setContent { Resumed { App(testGraph(connection = mockBackend())) } }
            signIn()
            onNodeWithContentDescription("Settings").performClick()
            waitForText("Your data")
            onNodeWithText("Export your data").performScrollTo().performClick()
            waitForText("Ready")
            onNodeWithText("Download").performClick()
            waitFor { Shared.files.contains("export-2026-11-27.json") }
            onNodeWithContentDescription(BACK).performClick()
            waitForText("Delete account")
            onNodeWithText("Delete account").performScrollTo().performClick()
            waitFor { onAllNodesWithText("Delete account").fetchSemanticsNodes().size > 1 }
            onAllNodesWithText("Delete account")[1].performClick()
            waitForText("Delete your account?")
            onAllNodesWithText("Delete account").onLast().performClick()
            waitForText("Your account will be deleted on 2026-12-27.")
            onNodeWithText("Keep my account").performClick()
            waitFor { onAllNodesWithText("Keep my account").fetchSemanticsNodes().isEmpty() }
        }

    @Test
    fun planShowsEntitlements() =
        runComposeUiTest {
            setContent { Resumed { App(testGraph(connection = mockBackend())) } }
            signIn()
            onNodeWithContentDescription("Settings").performClick()
            waitForText("Plan")
            onNodeWithText("Plan").performScrollTo().performClick()
            waitForText("Pro")
            waitForText("Renews on 2026-12-31")
            waitForText("seats")
            assertTrue(onAllNodesWithText("Manage plan").fetchSemanticsNodes().isEmpty())
        }

    @Test
    fun planLinksToWebBillingOnlyWhereTheStorefrontAllowsIt() =
        runComposeUiTest {
            setContent { Resumed { App(testGraph(connection = mockBackend(webBilling = true))) } }
            signIn()
            onNodeWithContentDescription("Settings").performClick()
            waitForText("Plan")
            onNodeWithText("Plan").performScrollTo().performClick()
            waitForText("Manage plan")
        }

    @Test
    fun aNotificationLinkOpensTheExportsAfterSigningIn() =
        runComposeUiTest {
            val graph = testGraph(connection = mockBackend())
            setContent { Resumed { App(graph) } }
            waitForText("Sign in")
            graph.openLink("https://app.example.com/settings/privacy")
            signIn(home = false)
            waitForText("Export your data")
            waitForText("Ready")
        }

    private fun ComposeUiTest.signIn(home: Boolean = true) {
        waitForText("Sign in")
        val fields = onAllNodes(hasSetTextAction())
        fields[0].performTextInput("ada@example.com")
        fields[1].performTextInput("quiet violet harbor lamp")
        onAllNodesWithText("Sign in")[1].performClick()
        if (home) waitForText("No notes yet")
    }

    private companion object {
        const val TIMEOUT = 15_000L
        const val POLL = 50L
        const val FRAME = 16L
        const val BACK = "Back"
    }
}
