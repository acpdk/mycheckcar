package com.acpdk.mycheckcar

import com.acpdk.mycheckcar.car.Day
import com.acpdk.mycheckcar.car.Entry
import com.acpdk.mycheckcar.car.EntryId
import com.acpdk.mycheckcar.car.EntryKind
import com.acpdk.mycheckcar.community.FakeServer
import com.acpdk.mycheckcar.log.QuickAdd
import com.acpdk.mycheckcar.car.Fuel
import com.acpdk.mycheckcar.car.Item
import com.acpdk.mycheckcar.car.Regions
import com.acpdk.mycheckcar.car.Reminder
import com.acpdk.mycheckcar.car.ReminderId
import com.acpdk.mycheckcar.car.ServiceType
import com.acpdk.mycheckcar.car.Vehicle
import com.acpdk.mycheckcar.car.VehicleId
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isOff
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class AppTest {
    private fun ComposeUiTest.waitForText(text: String, substring: Boolean = false) =
        waitFor { onAllNodesWithText(text, substring = substring).fetchSemanticsNodes().isNotEmpty() }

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
    fun addAVehicleLogAFillUpDeleteItAndUndo() =
        runComposeUiTest {
            val graph = testGraph()
            setContent { Resumed { App(graph) } }
            waitForText("Start with your vehicle")
            onNodeWithText("Add vehicle").performClick()
            waitForText("Make")
            onAllNodes(hasSetTextAction())[0].performTextInput("Golf")
            onNodeWithText("Save").performScrollTo().performClick()
            waitForText("No entries yet")
            onNodeWithText("Add").performClick()
            waitForText("Fill-up")
            onNodeWithText("Fill-up").performClick()
            waitForText("Litres")
            val fields = onAllNodes(hasSetTextAction())
            fields[1].performTextInput("12000")
            fields[2].performTextInput("40")
            fields[3].performTextInput("60.5")
            onNodeWithText("Save").performScrollTo().performClick()
            waitForText("60.50 €")
            assertTrue(onAllNodesWithText("29 Nov 2026", substring = true).fetchSemanticsNodes().isNotEmpty())
            onAllNodesWithText("Fill-up").onFirst().performClick()
            waitFor { runCatching { onNodeWithContentDescription("Delete entry").assertExists() }.isSuccess }
            mainClock.autoAdvance = false
            onNodeWithContentDescription("Delete entry").performClick()
            waitForText("Entry deleted")
            onNodeWithText("Undo").performClick()
            waitForText("60.50 €")
            assertTrue(runBlocking { graph.store.allEntries.first() }.size == 1)
        }

    @Test
    fun settingsSwitchTheLanguageAndShowTheSupporters() =
        runComposeUiTest {
            setContent { Resumed { App(testGraph()) } }
            waitForText("Start with your vehicle")
            onNodeWithContentDescription("Settings").performClick()
            waitForText("Appearance")
            onNode(hasText("Same as the device")).performClick()
            onNodeWithText("Español").performClick()
            waitForText("Apariencia")
            onNodeWithText("Mecenas").performScrollTo().performClick()
            waitForText("Gratis, sin trampa")
            waitForText("Aún no hay nombres. El tuyo puede ser el primero.")
            onNodeWithContentDescription(ATRAS).performClick()
            waitForText("Exportar a CSV")
            onNodeWithText("Acerca de").performScrollTo().performClick()
            waitForText("Tus datos se quedan en tus dispositivos. Sin cuentas, sin nube y sin telemetría.")
        }

    @Test
    fun exportWritesACsvThroughTheShareSheet() =
        runComposeUiTest {
            val sharing = SharedFiles()
            setContent { Resumed { App(testGraph(sharing = sharing)) } }
            waitForText("Start with your vehicle")
            onNodeWithContentDescription("Settings").performClick()
            waitForText("Export to CSV")
            onNodeWithText("Export to CSV").performScrollTo().performClick()
            waitFor { sharing.files.containsKey("mycheckcar-2026-11-29.csv") }
        }

    @Test
    fun datedRemindersAreScheduledUntilNotificationsAreTurnedOff() =
        runComposeUiTest {
            val notifier = ScheduledNotices()
            val graph = testGraph(notifier = notifier)
            runBlocking {
                val car = graph.store.save(Vehicle(VehicleId(0), "León", "Seat", "León", null, "", Fuel.Petrol, "EUR", false))
                graph.store.save(Reminder(ReminderId(0), car, "ITV", ServiceType.Inspection, Day(TODAY + 13), null, null, null))
            }
            setContent { Resumed { App(graph) } }
            waitForText("ITV: in 13 days")
            waitFor { notifier.notices.size == 2 }
            assertEquals(listOf("León · due in a week", "León · due today"), notifier.notices.map { it.body })
            assertEquals("Reminders", notifier.channel)
            assertEquals(0, notifier.asked)
            onNodeWithContentDescription("Settings").performClick()
            waitForText("Reminder notifications")
            onNodeWithText("Reminder notifications").performClick()
            waitFor { notifier.notices.isEmpty() }
        }

    @Test
    fun savingADatedReminderAsksForThePermission() =
        runComposeUiTest {
            val notifier = ScheduledNotices(allowed = false)
            val graph = testGraph(notifier = notifier)
            runBlocking { graph.store.save(Vehicle(VehicleId(0), "León", "Seat", "León", null, "", Fuel.Petrol, "EUR", false)) }
            setContent { Resumed { App(graph) } }
            waitForText("No entries yet")
            onNodeWithContentDescription("Menu").performClick()
            waitForText("Reminders")
            onNodeWithText("Reminders").performClick()
            waitForText("New reminder")
            onNodeWithText("New reminder").performClick()
            waitForText("Title")
            val fields = onAllNodes(hasSetTextAction())
            fields[0].performTextInput("ITV")
            fields[1].performTextInput("2026-12-12")
            onNodeWithText("Save").performScrollTo().performClick()
            waitFor { notifier.asked == 1 }
        }

    @Test
    fun blockedNotificationsStayOffAndSayWhy() =
        runComposeUiTest {
            setContent { Resumed { App(testGraph(notifier = ScheduledNotices(allowed = false))) } }
            waitForText("Start with your vehicle")
            onNodeWithContentDescription("Settings").performClick()
            waitForText("Reminder notifications")
            onNodeWithText("Reminder notifications").performClick()
            waitFor { onAllNodes(isToggleable() and isOff()).fetchSemanticsNodes().isNotEmpty() }
            mainClock.autoAdvance = false
            onNodeWithText("Reminder notifications").performClick()
            waitForText("Notifications are blocked for MyCheckCar. Allow them in the system settings.")
        }

    @Test
    fun sharingAsksForConsentAndThenSendsTheReports() =
        runComposeUiTest {
            val server = FakeServer()
            val graph = testGraph(community = server)
            runBlocking {
                val car = graph.store.save(Vehicle(VehicleId(0), "León", "Seat", "Leon", 2016, "", Fuel.Diesel, "EUR", false))
                val oil = Entry(EntryId(0), car, EntryKind.Service, Day(TODAY - 40), 60_400, 18_900, "oil_change", "", null, true, false)
                graph.store.save(oil)
            }
            setContent { Resumed { App(graph) } }
            waitForText("Oil change")
            onNodeWithContentDescription("Settings").performClick()
            waitForText("Share anonymous data")
            onNodeWithText("Share anonymous data").performScrollTo().performClick()
            waitForText("Help other drivers know what to expect")
            assertTrue(server.batches.isEmpty())
            onNodeWithText("Share anonymously").performScrollTo().performClick()
            waitFor { server.reports().any { it.string("kind") == "service" } }
            onNodeWithText("Shared data").performScrollTo().performClick()
            waitForText("Sharing is on. Reports go out at most once a day.")
            onNodeWithText("Last batch sent").performScrollTo()
        }

    @Test
    fun deletingAllDataNeedsAConfirmation() =
        runComposeUiTest {
            val graph = testGraph()
            runBlocking { graph.store.save(Vehicle(VehicleId(0), "León", "Seat", "Leon", 2016, "", Fuel.Diesel, "EUR", false)) }
            setContent { Resumed { App(graph) } }
            waitForText("No entries yet")
            onNodeWithContentDescription("Settings").performClick()
            waitForText("Delete all data")
            onNodeWithText("Delete all data").performScrollTo().performClick()
            waitForText("Delete all data forever?")
            onNodeWithText("Delete everything").performClick()
            waitFor { runBlocking { graph.store.allVehicles.first() }.isEmpty() }
        }

    @Test
    fun aPlugInHybridLogsFuelAndCharges() =
        runComposeUiTest {
            val graph = testGraph()
            val outlander = Vehicle(VehicleId(0), "Outlander", "Mitsubishi", "Outlander", 2022, "", Fuel.PlugInHybrid, "EUR", false)
            runBlocking { graph.store.save(outlander) }
            setContent { Resumed { App(graph) } }
            waitForText("No entries yet")
            onNodeWithText("Add").performClick()
            waitForText("Charge")
            onNodeWithText("Charge").performClick()
            waitForText("Energy (kWh)")
            val fields = onAllNodes(hasSetTextAction())
            fields[1].performTextInput("1000")
            fields[2].performTextInput("12")
            fields[3].performTextInput("3.6")
            onNodeWithText("Save").performScrollTo().performClick()
            waitFor { runBlocking { graph.store.allEntries.first() }.singleOrNull()?.electric == true }
            waitForText("12.00 kWh", substring = true)
        }

    @Test
    fun theQuickAddLinkOpensANewFillUpOrCharge() =
        runComposeUiTest {
            val graph = testGraph()
            runBlocking { graph.store.save(Vehicle(VehicleId(0), "Ioniq", "Hyundai", "Ioniq 5", 2023, "", Fuel.Electric, "EUR", false)) }
            setContent { Resumed { App(graph) } }
            waitForText("No entries yet")
            graph.openLink(QuickAdd.refuel(electric = true))
            waitForText("Energy (kWh)")
            waitForText("Charged to full")
        }

    @Test
    fun aWorkVehicleLogsIncomeAndShowsTheBalance() =
        runComposeUiTest {
            val graph = testGraph()
            val taxi = Vehicle(VehicleId(0), "Taxi", "Toyota", "Corolla", 2022, "", Fuel.Hybrid, "EUR", false, work = true)
            runBlocking { graph.store.save(taxi) }
            setContent { Resumed { App(graph) } }
            waitForText("No entries yet")
            onNodeWithText("Add").performClick()
            waitForText("Income")
            onNodeWithText("Income").performClick()
            waitForText("Rides")
            onAllNodes(hasSetTextAction())[2].performTextInput("120")
            onNodeWithText("Save").performScrollTo().performClick()
            waitForText("+120.00 €")
            onNodeWithContentDescription("Menu").performClick()
            waitForText("Statistics")
            onNodeWithText("Statistics").performClick()
            waitForText("Balance")
        }

    @Test
    fun anInsuranceReminderStartsFromTheLastPayment() =
        runComposeUiTest {
            val graph = testGraph()
            runBlocking {
                val car = graph.store.save(Vehicle(VehicleId(0), "León", "Seat", "Leon", 2016, "", Fuel.Diesel, "EUR", false))
                val day = Day.of(2026, 3, 1)
                graph.store.save(Entry(EntryId(0), car, EntryKind.Expense, day, null, 40_000, "insurance", "", null, true, false))
            }
            setContent { Resumed { App(graph) } }
            waitForText("Insurance")
            onNodeWithContentDescription("Menu").performClick()
            waitForText("Reminders")
            onNodeWithText("Reminders").performClick()
            waitForText("New reminder")
            onNodeWithText("New reminder").performClick()
            waitForText("What is it?")
            onNodeWithText("What is it?").performClick()
            waitFor { onAllNodesWithText("Insurance").fetchSemanticsNodes().isNotEmpty() }
            onAllNodesWithText("Insurance").onLast().performClick()
            waitForText("2027-03-01")
            waitForText("12")
        }

    @Test
    fun aServiceTicksItsPartsAndTheNextServiceFollows() =
        runComposeUiTest {
            val graph = testGraph()
            runBlocking { graph.store.save(Vehicle(VehicleId(0), "León", "Seat", "Leon", 2016, "", Fuel.Diesel, "EUR", false)) }
            setContent { Resumed { App(graph) } }
            waitForText("No entries yet")
            onNodeWithText("Add").performClick()
            waitForText("Service")
            onAllNodesWithText("Service").onLast().performClick()
            waitForText("What was done")
            onNodeWithText("Air filter").performScrollTo().performClick()
            val fields = onAllNodes(hasSetTextAction())
            fields[1].performTextInput("60000")
            fields[2].performTextInput("150")
            onNodeWithText("Save").performScrollTo().performClick()
            waitFor { runBlocking { graph.store.allEntries.first() }.size == 1 }
            val saved = runBlocking { graph.store.allEntries.first() }.single()
            assertEquals("oil_change", saved.category)
            assertEquals(setOf(Item.EngineOil, Item.OilFilter, Item.AirFilter), saved.items)
            onNodeWithContentDescription("Menu").performClick()
            waitForText("Reminders")
            onNodeWithText("Reminders").performClick()
            waitForText("Next service")
            onNodeWithText("Maintenance plan").performScrollTo().performClick()
            waitForText("Scheduled")
            waitForText("Engine oil")
        }

    @Test
    fun anAmericanCarLogsGallonsAndMilesAndReadsMpg() =
        runComposeUiTest {
            val graph = testGraph()
            val units = Regions.units("US")
            runBlocking {
                val civic = Vehicle(VehicleId(0), "Civic", "Honda", "Civic", 2020, "", Fuel.Petrol, "USD", false, units = units)
                val car = graph.store.save(civic)
                graph.store.save(Entry(EntryId(0), car, EntryKind.Refuel, Day(TODAY - 10), 16_093, 4_000, null, "", 37_854, true, false))
            }
            setContent { Resumed { App(graph) } }
            waitForText("10,000 mi", substring = true)
            onNodeWithText("Add").performClick()
            waitFor { onAllNodesWithText("Fill-up").fetchSemanticsNodes().size == 2 }
            onAllNodesWithText("Fill-up").onLast().performClick()
            waitForText("Gallons")
            val fields = onAllNodes(hasSetTextAction())
            fields[1].performTextInput("10300")
            fields[2].performTextInput("10")
            fields[3].performTextInput("42")
            onNodeWithText("Save").performScrollTo().performClick()
            waitFor { runBlocking { graph.store.allEntries.first() }.size == 2 }
            val saved = runBlocking { graph.store.allEntries.first() }.maxBy { it.odometer ?: 0 }
            assertEquals(16_576L, saved.odometer)
            assertEquals(37_854L, saved.volume)
            onNodeWithContentDescription("Menu").performClick()
            waitForText("Statistics")
            onNodeWithText("Statistics").performClick()
            waitForText("30.0 mpg")
        }

    private companion object {
        const val TIMEOUT = 15_000L
        const val POLL = 50L
        const val FRAME = 16L
        const val ATRAS = "Atrás"
    }
}
