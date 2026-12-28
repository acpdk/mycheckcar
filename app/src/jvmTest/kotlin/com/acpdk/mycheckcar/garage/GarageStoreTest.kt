package com.acpdk.mycheckcar.garage

import com.acpdk.mycheckcar.AppDatabase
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
import com.acpdk.mycheckcar.memoryDriver
import com.acpdk.mycheckcar.memoryPreferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class GarageStoreTest {
    private var clock = 0L
    private val dispatcher = StandardTestDispatcher()
    private val store = GarageStore(AppDatabase(memoryDriver()), memoryPreferences(), dispatcher, { ++clock }) { Day.of(2026, 11, 29) }

    private fun vehicle(name: String) = Vehicle(VehicleId(GarageStore.NEW), name, "Seat", "Leon", 2016, "", Fuel.Diesel, "EUR", false)

    private fun entry(vehicle: VehicleId, kind: EntryKind, odometer: Long, category: String? = null) =
        Entry(EntryId(GarageStore.NEW), vehicle, kind, Day.of(2026, 11, 20), odometer, 4500, category, "", 40_000, true, false)

    @Test
    fun theFirstActiveVehicleIsCurrentUntilAnotherIsSelected() =
        runTest(dispatcher) {
            val first = store.save(vehicle("First"))
            val second = store.save(vehicle("Second"))
            assertEquals(first, store.current.first()?.id)
            store.select(second)
            assertEquals(second, store.current.first()?.id)
            store.save(requireNotNull(store.vehicle(second).first()).copy(archived = true))
            assertEquals(first, store.current.first()?.id)
        }

    @Test
    fun entriesAreListedNewestFirstAndRestoredAfterDelete() =
        runTest(dispatcher) {
            val car = store.save(vehicle("Car"))
            store.save(entry(car, EntryKind.Refuel, 1000))
            val second = store.save(entry(car, EntryKind.Expense, 1200, "insurance"))
            assertEquals(listOf(second.value, 1L), store.entriesOf(car).first().map { it.id.value })
            val deleted = requireNotNull(store.delete(second))
            assertNull(store.entry(second).first())
            store.restore(deleted)
            assertEquals(deleted, store.entry(second).first())
        }

    @Test
    fun loggingTheServiceMovesItsReminderOn() =
        runTest(dispatcher) {
            val car = store.save(vehicle("Car"))
            store.save(Reminder(ReminderId(GarageStore.NEW), car, "Oil", ServiceType.OilChange, Day.of(2026, 12, 1), 30_000, 12, 15_000))
            store.save(entry(car, EntryKind.Service, 29_000, ServiceType.OilChange.id))
            val reminder = store.remindersOf(car).first().single()
            assertEquals(Day.of(2027, 11, 20), reminder.dueDay)
            assertEquals(44_000L, reminder.dueOdometer)
        }

    @Test
    fun loggingAnOlderServiceLeavesTheReminderAlone() =
        runTest(dispatcher) {
            val car = store.save(vehicle("Car"))
            store.save(Reminder(ReminderId(GarageStore.NEW), car, "Oil", ServiceType.OilChange, Day.of(2026, 12, 1), 30_000, 12, 15_000))
            store.save(entry(car, EntryKind.Service, 29_000, ServiceType.OilChange.id))
            val before = store.remindersOf(car).first()
            val old = entry(car, EntryKind.Service, 14_000, ServiceType.OilChange.id).copy(day = Day.of(2024, 5, 1))
            val id = store.save(old)
            store.save(old.copy(id = id, note = "garage"))
            assertEquals(before, store.remindersOf(car).first())
        }

    @Test
    fun correctingTheDateOfTheLatestServiceMovesTheReminderBack() =
        runTest(dispatcher) {
            val car = store.save(vehicle("Car"))
            store.save(Reminder(ReminderId(GarageStore.NEW), car, "Oil", ServiceType.OilChange, Day.of(2026, 12, 1), null, 12, null))
            store.save(entry(car, EntryKind.Service, 29_000, ServiceType.OilChange.id))
            val mistyped = entry(car, EntryKind.Service, 14_000, ServiceType.OilChange.id).copy(day = Day.of(2035, 5, 1))
            val id = store.save(mistyped)
            assertEquals(Day.of(2036, 5, 1), store.remindersOf(car).first().single().dueDay)
            store.save(mistyped.copy(id = id, day = Day.of(2025, 5, 1)))
            assertEquals(Day.of(2027, 11, 20), store.remindersOf(car).first().single().dueDay)
        }

    @Test
    fun correctingAMistypedServiceAlsoCorrectsTheOdometerItIsDueAt() =
        runTest(dispatcher) {
            val car = store.save(vehicle("Car"))
            store.save(Reminder(ReminderId(GarageStore.NEW), car, "Oil", ServiceType.OilChange, null, 30_000, null, 15_000))
            store.save(entry(car, EntryKind.Service, 0, ServiceType.OilChange.id).copy(odometer = null))
            val mistyped = entry(car, EntryKind.Service, 140_000, ServiceType.OilChange.id).copy(day = Day.of(2027, 5, 1))
            val id = store.save(mistyped)
            store.save(mistyped.copy(id = id, day = Day.of(2025, 5, 1), odometer = 14_000))
            assertEquals(29_000L, store.remindersOf(car).first().single().dueOdometer)
        }

    @Test
    fun editingTheEarlierOfTwoServicesOnOneDayLeavesTheReminderAlone() =
        runTest(dispatcher) {
            val car = store.save(vehicle("Car"))
            store.save(Reminder(ReminderId(GarageStore.NEW), car, "Oil", ServiceType.OilChange, null, 30_000, null, 15_000))
            val earlier = entry(car, EntryKind.Service, 28_000, ServiceType.OilChange.id)
            val id = store.save(earlier)
            store.save(entry(car, EntryKind.Service, 29_000, ServiceType.OilChange.id))
            store.save(earlier.copy(id = id, note = "garage"))
            assertEquals(44_000L, store.remindersOf(car).first().single().dueOdometer)
        }

    @Test
    fun loggingLastYearsInsuranceLeavesItsReminderAlone() =
        runTest(dispatcher) {
            val car = store.save(vehicle("Car"))
            val due = Reminder(ReminderId(GarageStore.NEW), car, "Insurance", null, Day.of(2026, 12, 1), null, 12, null)
            store.save(due.copy(expense = ExpenseType.Insurance))
            val paid = entry(car, EntryKind.Expense, 29_000, ExpenseType.Insurance.id)
            store.save(paid)
            store.save(paid.copy(day = Day.of(2025, 11, 20)))
            assertEquals(Day.of(2027, 11, 20), store.remindersOf(car).first().single().dueDay)
        }

    @Test
    fun deletingAVehicleDeletesItsHistory() =
        runTest(dispatcher) {
            val car = store.save(vehicle("Car"))
            store.save(entry(car, EntryKind.Refuel, 1000))
            store.save(Reminder(ReminderId(GarageStore.NEW), car, "Insurance", null, Day.of(2027, 1, 1), null, 12, null))
            store.deleteVehicle(car)
            assertNull(store.vehicle(car).first())
            assertEquals(emptyList(), store.entriesOf(car).first())
            assertEquals(emptyList(), store.remindersOf(car).first())
        }
}
