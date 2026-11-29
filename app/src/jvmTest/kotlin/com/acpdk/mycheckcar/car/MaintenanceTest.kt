package com.acpdk.mycheckcar.car

import com.acpdk.mycheckcar.testGraph
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MaintenanceTest {
    private val diesel = Vehicle(VehicleId(1), "León", "Seat", "Leon", 2016, "", Fuel.Diesel, "EUR", false)
    private val ev = diesel.copy(fuel = Fuel.Electric)

    private fun service(category: String, day: Day, odometer: Long, items: Set<Item> = emptySet()) =
        Entry(EntryId(day.epochDay), diesel.id, EntryKind.Service, day, odometer, 15_000, category, "", null, true, false, items = items)

    private fun status(entries: List<Entry>, plans: List<ItemPlan> = emptyList(), vehicle: Vehicle = diesel) =
        Maintenance.status(vehicle, plans, entries).associateBy { it.item }

    @Test
    fun anOldOilChangeStillCountsForOilAndFilter() {
        val parts = status(listOf(service("oil_change", Day.of(2026, 3, 1), 50_000)))
        assertEquals(Day.of(2027, 3, 1), parts.getValue(Item.EngineOil).dueDay)
        assertEquals(65_000L, parts.getValue(Item.OilFilter).dueKm)
        assertNull(parts.getValue(Item.AirFilter).lastDay)
    }

    @Test
    fun eachPartFollowsItsOwnLastServiceAndPlan() {
        val entries =
            listOf(
                service("oil_change", Day.of(2025, 3, 1), 40_000, setOf(Item.EngineOil, Item.OilFilter, Item.AirFilter)),
                service("oil_change", Day.of(2026, 3, 1), 55_000, setOf(Item.EngineOil, Item.OilFilter)),
            )
        val plan = ItemPlan(diesel.id, Item.AirFilter, 12, null, lastDay = Day.of(2025, 9, 1))
        val parts = status(entries, listOf(plan))
        assertEquals(Day.of(2027, 3, 1), parts.getValue(Item.EngineOil).dueDay)
        assertEquals(Day.of(2026, 9, 1), parts.getValue(Item.AirFilter).dueDay)
        assertNull(parts.getValue(Item.AirFilter).dueKm)
        assertFalse(Item.SparkPlugs in parts)
    }

    @Test
    fun electricCarsHaveNoEnginePartsOrEnginePackages() {
        val parts = Maintenance.defaults(Fuel.Electric).keys
        assertTrue(Item.EngineOil !in parts && Item.TimingBelt !in parts && Item.CabinFilter in parts)
        assertFalse(Package.OilChange.fits(Fuel.Electric))
        assertTrue(Package.Electric.fits(Fuel.Electric))
        assertTrue(Package.Full.optional(Fuel.Electric).none { it.first.engine })
        assertEquals(70_000L, Maintenance.defaults(ev.fuel).getValue(Item.BrakePads).km)
    }

    @Test
    fun aPackageAlwaysHasItsFixedPartsAndTheUsersStandard() {
        assertEquals(setOf(Item.EngineOil, Item.OilFilter), Package.OilChange.defaults(Fuel.Petrol, null))
        val standard = setOf(Item.AirFilter, Item.CabinFilter)
        assertEquals(setOf(Item.EngineOil, Item.AirFilter, Item.CabinFilter), Package.OilChange.defaults(Fuel.Petrol, standard))
        assertEquals(Package.OilChange, Maintenance.suggest(setOf(Item.EngineOil, Item.OilFilter, Item.AirFilter), Fuel.Diesel))
        assertEquals(Package.Brakes, Maintenance.suggest(setOf(Item.BrakePads), Fuel.Diesel))
    }

    @Test
    fun partsDueTogetherMakeOneServiceAndOneNotice() {
        val done = setOf(Item.EngineOil, Item.OilFilter, Item.CabinFilter)
        val parts = status(listOf(service("oil_change", Day.of(2025, 12, 10), 50_000, done)))
        val reminders = Maintenance.reminders(diesel, parts.values.toList())
        val group = Groups.of(reminders, Day.of(2026, 11, 29), 62_000)
        assertEquals(setOf(Item.EngineOil, Item.OilFilter, Item.CabinFilter), group?.items?.toSet())
        assertEquals(11L, group?.daysLeft)
        val alerts = Alerts.plan(listOf(diesel), reminders, Day.of(2026, 11, 29)).filter { it.day == Day.of(2026, 12, 10) }
        assertEquals(1, alerts.size)
        assertEquals(3, alerts.single().items.size)
    }

    @Test
    fun oldServiceRemindersBecomePlansWithoutLosingTheRest() =
        runBlocking {
            val store = testGraph().store
            val car = store.save(diesel.copy(id = VehicleId(0)))
            store.save(Reminder(ReminderId(0), car, "Oil", ServiceType.OilChange, Day.of(2027, 1, 1), null, 6, 10_000))
            store.save(Reminder(ReminderId(0), car, "Clutch", ServiceType.Clutch, Day.of(2027, 1, 1), null, 12, null))
            store.save(Reminder(ReminderId(0), car, "Belt", ServiceType.TimingBelt, Day.of(2027, 1, 1), null, null, null))
            store.migrateReminders()
            store.migrateReminders()
            assertEquals(listOf("Clutch", "Belt"), store.remindersOf(car).first().map { it.title })
            val plans = store.plansOf(car).first().associateBy { it.item }
            assertEquals(6, plans.getValue(Item.EngineOil).months)
            assertEquals(10_000L, plans.getValue(Item.OilFilter).km)
        }
}
