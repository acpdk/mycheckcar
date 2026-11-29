package com.acpdk.mycheckcar

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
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
                    onNodeWithText(m.statsCommunity).performScrollTo()
                    settle()
                    onRoot().captureRoboImage("screenshots/$name-community.png")
                }
            }
            settings(name, m, words)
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
        store.select(car)
        val fills = listOf(Triple(18, 61_200L, 40_000L), Triple(24, 61_850L, 36_500L), Triple(28, 62_480L, 35_200L))
        fills.forEachIndexed { n, (day, km, ml) ->
            store.save(entry(car, EntryKind.Refuel, Day.of(2026, if (n == 0) 10 else 11, day), km, ml * 3 / 20, null, ml))
        }
        store.save(entry(car, EntryKind.Service, Day.of(2026, 9, 14), 60_400, 18_900, ServiceType.OilChange.id, null))
        store.save(entry(car, EntryKind.Expense, Day.of(2026, 8, 2), null, 41_250, ExpenseType.Insurance.id, null))
        store.save(entry(car, EntryKind.Expense, Day.of(2026, 11, 26), null, 1_250, ExpenseType.Parking.id, null))
        store.save(Reminder(ReminderId(GarageStore.NEW), car, "ITV", ServiceType.Inspection, Day.of(2026, 12, 12), null, 24, null))
        store.save(Reminder(ReminderId(GarageStore.NEW), car, "Aceite", ServiceType.OilChange, Day.of(2027, 9, 14), 75_400, 12, 15_000))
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
