package com.acpdk.mycheckcar.car

import com.acpdk.mycheckcar.community.Json
import com.acpdk.mycheckcar.community.Reports
import com.acpdk.mycheckcar.testGraph
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class IncomeTest {
    private fun income(id: Long, cents: Long, day: Day, odometer: Long? = null) =
        Entry(EntryId(id), VehicleId(1), EntryKind.Income, day, odometer, cents, IncomeType.Rides.id, "", null, true, false)

    private val entries =
        listOf(
            sample(1, 10_000, 40_000, day = Day.of(2025, 3, 1), cents = 6_000),
            income(2, 25_000, Day.of(2025, 6, 1)),
            sample(3, 11_000, 40_000, day = Day.of(2025, 11, 1), cents = 6_000),
            income(4, 30_000, Day.of(2026, 11, 3)),
        )

    @Test
    fun incomeIsNotSpendingAndMakesTheBalance() {
        val summary = Stats.summary(entries, Day.of(2026, 11, 29))
        assertEquals(12_000L, summary.spent)
        assertEquals(55_000L, summary.income)
        assertEquals(43_000L, summary.balance)
        assertEquals(0L, summary.months.last().cents)
        assertEquals(12.0, summary.costPerKm)
    }

    @Test
    fun incomeNeverReachesTheCommunityCosts() {
        val vehicle = Vehicle(VehicleId(1), "Ioniq", "Hyundai", "Ioniq 5", 2023, "", Fuel.Petrol, "EUR", false, work = true)
        val cost = Reports.build(listOf(vehicle), entries, Day.of(2026, 11, 29), null).single { it.key.startsWith("cost/") }
        assertEquals(12_000L, (Json.parse(cost.payload) as Json.Obj).obj("body")?.long("cents"))
    }

    @Test
    fun importingIncomeMarksTheVehicleForWork() =
        runBlocking {
            val vehicle = Vehicle(VehicleId(1), "Ioniq", "Hyundai", "Ioniq 5", 2023, "", Fuel.Petrol, "EUR", false)
            val graph = testGraph()
            graph.store.import(Csv.import(Csv.export(listOf(vehicle), entries)))
            assertTrue(graph.store.allVehicles.first().single().work)
            assertEquals(IncomeType.Rides, graph.store.allEntries.first().first { it.kind == EntryKind.Income }.income)
        }
}
