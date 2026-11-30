package com.acpdk.mycheckcar

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import com.acpdk.mycheckcar.car.Day
import com.acpdk.mycheckcar.car.Entry
import com.acpdk.mycheckcar.car.EntryId
import com.acpdk.mycheckcar.car.EntryKind
import com.acpdk.mycheckcar.car.ExpenseType
import com.acpdk.mycheckcar.car.IncomeType
import com.acpdk.mycheckcar.car.Item
import com.acpdk.mycheckcar.car.ItemPlan
import com.acpdk.mycheckcar.car.Package
import com.acpdk.mycheckcar.car.Fuel
import com.acpdk.mycheckcar.car.Reminder
import com.acpdk.mycheckcar.car.ReminderId
import com.acpdk.mycheckcar.car.ServiceType
import com.acpdk.mycheckcar.car.Vehicle
import com.acpdk.mycheckcar.car.VehicleId
import com.acpdk.mycheckcar.community.FakeServer
import com.acpdk.mycheckcar.community.KNOWLEDGE
import com.acpdk.mycheckcar.garage.GarageStore
import com.acpdk.mycheckcar.messages.ProductEn
import com.acpdk.mycheckcar.messages.ProductEs
import com.acpdk.mycheckcar.messages.ProductMessages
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

    private fun screens(name: String, language: LanguageChoice, theme: Tema) =
        runSkikoComposeUiTest(Size(WIDTH * SCALE, HEIGHT * SCALE), Density(SCALE)) {
            val graph = testGraph(community = FakeServer(KNOWLEDGE))
            val community = requireNotNull(graph.community)
            val words = WORDS.getValue(language)
            val m = if (language == LanguageChoice.Spanish) ProductEs else ProductEn
            runBlocking {
                graph.preferences.set(ShellPreferences.language, language)
                graph.preferences.set(ShellPreferences.theme, theme)
            }
            setContent { Resumed { App(graph) } }
            settle()
            onRoot().captureRoboImage("screenshots/$name-empty.png")
            runBlocking {
                fill(graph.store)
                community.enable(true)
                community.sync()
            }
            settle()
            onRoot().captureRoboImage("screenshots/$name-log.png")
            onAllNodesWithText(words.fillUp).onFirst().performClick()
            settle()
            onRoot().captureRoboImage("screenshots/$name-entry.png")
            onNodeWithContentDescription(words.back).performClick()
            settle()
            listOf(words.stats to "stats", words.reminders to "reminders", words.vehicles to "vehicles").forEach { (view, file) ->
                onNodeWithContentDescription(words.menu).performClick()
                settle()
                onNodeWithText(view).performClick()
                settle()
                onRoot().captureRoboImage("screenshots/$name-$file.png")
                if (file == "stats") {
                    onNodeWithText(m.statsRangeYear).performScrollTo().performClick()
                    settle()
                    onNodeWithText(m.statsCommunity).performScrollTo()
                    settle()
                    onRoot().captureRoboImage("screenshots/$name-trends.png")
                    onNodeWithText(m.statsByKind).performScrollTo()
                    settle()
                    onRoot().captureRoboImage("screenshots/$name-community.png")
                }
            }
            onAllNodesWithText("León").onFirst().performClick()
            settle()
            onNodeWithText(m.vehicleEconomy).performScrollTo()
            settle()
            onRoot().captureRoboImage("screenshots/$name-units.png")
            onNodeWithContentDescription(words.back).performClick()
            settle()
            maintenance(name, m, words)
            templates(name, m, words)
            electric(name, m, words)
            settings(name, m, words)
        }

    private fun SkikoComposeUiTest.maintenance(name: String, m: ProductMessages, words: Words) {
        onNodeWithContentDescription(words.menu).performClick()
        settle()
        onNodeWithText(words.reminders).performClick()
        settle()
        onNodeWithText(m.maintenancePlan).performScrollTo().performClick()
        settle()
        onRoot().captureRoboImage("screenshots/$name-plan.png")
        onNodeWithContentDescription(words.back).performClick()
        settle()
        onNodeWithContentDescription(words.menu).performClick()
        settle()
        onNodeWithText(m.log).performClick()
        settle()
        onNodeWithText(m.entryNew).performClick()
        settle()
        onAllNodesWithText(m.entryService).onLast().performClick()
        settle()
        onNodeWithText(m.serviceDone).performScrollTo()
        settle()
        onRoot().captureRoboImage("screenshots/$name-service.png")
        onNodeWithContentDescription(words.back).performClick()
        settle()
    }

    private fun SkikoComposeUiTest.templates(name: String, m: ProductMessages, words: Words) {
        onNodeWithContentDescription(words.menu).performClick()
        settle()
        onNodeWithText(words.reminders).performClick()
        settle()
        onNodeWithText(m.reminderNew).performClick()
        settle()
        onNodeWithText(m.reminderService).performClick()
        settle()
        onAllNodes(isRoot()).onLast().captureRoboImage("screenshots/$name-topics.png")
        onAllNodesWithText(m.expense(ExpenseType.Insurance)).onLast().performClick()
        settle()
        onRoot().captureRoboImage("screenshots/$name-template.png")
        onNodeWithContentDescription(words.back).performClick()
        settle()
    }

    private fun SkikoComposeUiTest.electric(name: String, m: ProductMessages, words: Words) {
        listOf(words.stats to "electric", m.log to "charges").forEach { (view, file) ->
            onNodeWithContentDescription(words.menu).performClick()
            settle()
            onNodeWithText(view).performClick()
            settle()
            onNodeWithText("Ioniq").performClick()
            settle()
            onRoot().captureRoboImage("screenshots/$name-$file.png")
        }
        onAllNodesWithText(m.entryCharge).onFirst().performClick()
        settle()
        onRoot().captureRoboImage("screenshots/$name-charge.png")
        onNodeWithContentDescription(words.back).performClick()
        settle()
        onNodeWithText("León").performClick()
        settle()
    }

    private fun SkikoComposeUiTest.settings(name: String, m: ProductMessages, words: Words) {
        onNodeWithContentDescription(words.settings).performClick()
        settle()
        onRoot().captureRoboImage("screenshots/$name-settings.png")
        onNodeWithText(m.communityShare).performScrollTo().performClick()
        settle()
        onNodeWithText(m.communityShare).performClick()
        settle()
        onRoot().captureRoboImage("screenshots/$name-consent.png")
        onNodeWithText(m.shareAccept).performScrollTo().performClick()
        settle()
        onNodeWithText(m.sharedData).performScrollTo().performClick()
        settle()
        onRoot().captureRoboImage("screenshots/$name-shared.png")
        onNodeWithContentDescription(words.back).performClick()
        settle()
        onNodeWithText(m.dataDelete).performScrollTo()
        settle()
        onRoot().captureRoboImage("screenshots/$name-data.png")
        onNodeWithText(words.supporters).performScrollTo().performClick()
        settle()
        onRoot().captureRoboImage("screenshots/$name-supporters.png")
        onNodeWithContentDescription(words.back).performClick()
        settle()
        onNodeWithText(words.about).performScrollTo().performClick()
        settle()
        onRoot().captureRoboImage("screenshots/$name-about.png")
    }

    private suspend fun fill(store: GarageStore) {
        val car = store.save(Vehicle(VehicleId(GarageStore.NEW), "León", "Seat", "Leon", 2016, "1234 KLM", Fuel.Diesel, "EUR", false))
        store.save(Vehicle(VehicleId(GarageStore.NEW), "Moto", "Honda", "CB500F", 2021, "", Fuel.Petrol, "EUR", false))
        val ev = Vehicle(VehicleId(GarageStore.NEW), "Ioniq", "Hyundai", "Ioniq 5", 2023, "", Fuel.Electric, "EUR", false, work = true)
        val ioniq = store.save(ev)
        val earnings = listOf(Day.of(2026, 9, 30) to 182_000L, Day.of(2026, 10, 31) to 196_500L, Day.of(2026, 11, 27) to 171_300L)
        earnings.forEach { (day, cents) ->
            store.save(entry(ioniq, EntryKind.Income, day, null, cents, IncomeType.Rides.id, null))
        }
        val charges =
            listOf(
                Triple(Day.of(2026, 9, 2), 18_200L, 52_000L) to 9,
                Triple(Day.of(2026, 9, 19), 18_520L, 55_400L) to 9,
                Triple(Day.of(2026, 10, 4), 18_830L, 54_100L) to 45,
                Triple(Day.of(2026, 10, 22), 19_160L, 59_800L) to 9,
                Triple(Day.of(2026, 11, 8), 19_470L, 58_000L) to 9,
                Triple(Day.of(2026, 11, 25), 19_790L, 61_200L) to 39,
            )
        charges.forEach { (charge, cents) ->
            val (day, km, wh) = charge
            store.save(entry(ioniq, EntryKind.Refuel, day, km, wh * cents / 1000, null, wh).copy(electric = true))
        }
        store.select(car)
        val history =
            listOf(
                Triple(Day.of(2025, 12, 12), 52_900L, 45_000L) to 152,
                Triple(Day.of(2026, 1, 20), 53_850L, 54_600L) to 149,
                Triple(Day.of(2026, 2, 26), 54_750L, 51_300L) to 151,
                Triple(Day.of(2026, 3, 30), 55_600L, 47_600L) to 158,
                Triple(Day.of(2026, 5, 4), 56_500L, 47_000L) to 162,
                Triple(Day.of(2026, 6, 8), 57_450L, 51_000L) to 160,
                Triple(Day.of(2026, 7, 13), 58_500L, 57_200L) to 156,
                Triple(Day.of(2026, 8, 20), 59_500L, 56_500L) to 153,
                Triple(Day.of(2026, 9, 24), 60_450L, 52_000L) to 150,
            )
        history.forEach { (fill, price) ->
            val (day, km, ml) = fill
            store.save(entry(car, EntryKind.Refuel, day, km, ml * price / 1000, null, ml))
        }
        val fills = listOf(Triple(18, 61_200L, 40_000L), Triple(24, 61_850L, 36_500L), Triple(28, 62_480L, 35_200L))
        fills.forEachIndexed { n, (day, km, ml) ->
            store.save(entry(car, EntryKind.Refuel, Day.of(2026, if (n == 0) 10 else 11, day), km, ml * 3 / 20, null, ml))
        }
        store.save(entry(car, EntryKind.Service, Day.of(2026, 9, 14), 60_400, 18_900, ServiceType.OilChange.id, null))
        val full = setOf(Item.EngineOil, Item.OilFilter, Item.AirFilter, Item.CabinFilter, Item.FuelFilter, Item.Checkup)
        store.save(entry(car, EntryKind.Service, Day.of(2025, 11, 20), 49_000, 34_500, Package.Full.id, null).copy(items = full))
        store.save(entry(car, EntryKind.Expense, Day.of(2026, 8, 2), null, 41_250, ExpenseType.Insurance.id, null))
        store.save(entry(car, EntryKind.Expense, Day.of(2026, 11, 26), null, 1_250, ExpenseType.Parking.id, null))
        store.save(ItemPlan(car, Item.Inspection, 24, null, lastDay = Day.of(2024, 12, 12)))
        store.save(Reminder(ReminderId(GarageStore.NEW), car, "Seguro", null, Day.of(2027, 8, 2), null, 12, null, ExpenseType.Insurance))
    }

    private fun entry(vehicle: VehicleId, kind: EntryKind, day: Day, odometer: Long?, cents: Long, category: String?, volume: Long?) =
        Entry(EntryId(GarageStore.NEW), vehicle, kind, day, odometer, cents, category, "", volume, true, false)

    private fun SkikoComposeUiTest.settle() {
        repeat(SETTLE_ROUNDS) {
            waitForIdle()
            Thread.sleep(SETTLE_PAUSE)
        }
    }

    private class Words(
        val fillUp: String,
        val back: String,
        val menu: String,
        val settings: String,
        val stats: String,
        val reminders: String,
        val vehicles: String,
        val supporters: String,
        val about: String,
    )

    private companion object {
        const val WIDTH = 390f
        const val HEIGHT = 844f
        const val SCALE = 2f
        const val SETTLE_ROUNDS = 6
        const val SETTLE_PAUSE = 50L
        val WORDS =
            mapOf(
                LanguageChoice.English to
                    Words("Fill-up", "Back", "Menu", "Settings", "Statistics", "Reminders", "Vehicles", "Supporters", "About"),
                LanguageChoice.Spanish to
                    Words(
                        "Repostaje",
                        "Atrás",
                        "Menú",
                        "Ajustes",
                        "Estadísticas",
                        "Recordatorios",
                        "Vehículos",
                        "Mecenas",
                        "Acerca de",
                    ),
            )
    }
}
