package com.acpdk.mycheckcar.car

import com.acpdk.mycheckcar.garage.GarageStore
import com.acpdk.mycheckcar.testGraph
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

/** Importing a CSV only adds entries: the reminders already on the phone are not moved or ended by the imported services. */
class CsvImportRemindersTest {
    private val leon = Vehicle(VehicleId(GarageStore.NEW), "León", "Seat", "Leon", 2016, "1234ABC", Fuel.Diesel, "EUR", false)

    @Test
    fun importedServicesLeaveRemindersAlone() =
        runBlocking {
            val graph = testGraph()
            val car = graph.store.save(leon)
            val new = ReminderId(GarageStore.NEW)
            graph.store.save(Reminder(new, car, "Oil", ServiceType.OilChange, Day.of(2027, 6, 1), 60_000, 12, 15_000))
            graph.store.save(Reminder(new, car, "Filter", ServiceType.OilChange, Day.of(2027, 3, 1), null, null, null))
            val before = graph.store.allReminders.first()

            val old = sample(1, 20_000, null, kind = EntryKind.Service, cents = 9_000, day = Day.of(2024, 5, 1), category = "oil_change")
            val forged = sample(2, 999_999, null, kind = EntryKind.Service, cents = 1, day = Day.of(2099, 1, 1), category = "oil_change")
            assertEquals(2, graph.store.import(Csv.import(Csv.export(listOf(leon.copy(id = VehicleId(1))), listOf(old, forged)))))

            assertEquals(before, graph.store.allReminders.first())
        }
}
