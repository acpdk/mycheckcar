package com.acpdk.mycheckcar.garage

import com.acpdk.mycheckcar.car.Csv
import com.acpdk.mycheckcar.car.Day
import com.acpdk.mycheckcar.car.Entry
import com.acpdk.mycheckcar.car.EntryId
import com.acpdk.mycheckcar.car.EntryKind
import com.acpdk.mycheckcar.car.ExpenseType
import com.acpdk.mycheckcar.car.Fuel
import com.acpdk.mycheckcar.car.Reminder
import com.acpdk.mycheckcar.car.ReminderId
import com.acpdk.mycheckcar.car.Vehicle
import com.acpdk.mycheckcar.car.VehicleId
import com.acpdk.mycheckcar.testGraph
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

class CategoriesTest {
    private val car = Vehicle(VehicleId(0), "León", "Seat", "Leon", 2016, "", Fuel.Diesel, "EUR", false)

    private fun expense(vehicle: VehicleId, category: String?, day: Day, cents: Long = 40_000) =
        Entry(EntryId(0), vehicle, EntryKind.Expense, day, null, cents, category, "", null, true, false)

    @Test
    fun payingTheInsuranceMovesItsReminderOn() =
        runBlocking {
            val store = testGraph().store
            val id = store.save(car)
            store.save(Reminder(ReminderId(0), id, "Insurance", null, Day.of(2026, 12, 1), null, 12, null, ExpenseType.Insurance))
            store.save(expense(id, ExpenseType.Insurance.id, Day.of(2026, 11, 20)))
            assertEquals(Day.of(2027, 11, 20), store.remindersOf(id).first().single().dueDay)
            store.save(expense(id, ExpenseType.Parking.id, Day.of(2026, 11, 25), 300))
            assertEquals(Day.of(2027, 11, 20), store.remindersOf(id).first().single().dueDay)
        }

    @Test
    fun ownCategoriesTravelThroughTheCsvByName() =
        runBlocking {
            val source = testGraph().store
            val id = source.save(car)
            val vignette = source.addCategory(EntryKind.Expense, "Vignette")
            source.save(expense(id, vignette.key, Day.of(2026, 3, 1), 4_000))
            val csv = Csv.export(source.allVehicles.first(), source.allEntries.first(), source.categories.first())
            assertEquals(true, csv.contains(",custom:Vignette,"))

            val target = testGraph().store
            target.import(Csv.import(csv))
            target.import(Csv.import(csv))
            val imported = target.categories.first().single()
            assertEquals("Vignette", imported.name)
            assertEquals(imported.key, target.allEntries.first().single().category)
        }

    @Test
    fun renamingAndDeletingKeepTheEntries() =
        runBlocking {
            val store = testGraph().store
            val id = store.save(car)
            val wash = store.addCategory(EntryKind.Expense, "Wash club")
            store.save(expense(id, wash.key, Day.of(2026, 3, 1), 2_000))
            store.rename(wash, "Car wash club")
            assertEquals("Car wash club", store.categories.first().single().name)
            store.delete(wash)
            assertEquals(emptyList(), store.categories.first())
            assertEquals(2_000L, store.allEntries.first().single().cents)
        }
}
