package com.acpdk.mycheckcar.car

import com.acpdk.mycheckcar.community.Json
import com.acpdk.mycheckcar.community.Reports
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ElectricTest {
    private fun charge(id: Long, odometer: Long, wh: Long, day: Day, cents: Long = 900) =
        sample(id, odometer, wh, day = day, cents = cents).copy(electric = true)

    private val plugIn =
        listOf(
            sample(1, 10_000, 30_000, day = Day.of(2026, 9, 1)),
            charge(2, 10_050, 9_000, Day.of(2026, 9, 3)),
            charge(3, 10_150, 16_000, Day.of(2026, 9, 6)),
            sample(4, 10_600, 20_000, day = Day.of(2026, 9, 20)),
            charge(5, 10_650, 7_000, Day.of(2026, 9, 21)),
        )

    @Test
    fun fuelAndElectricityAreMeasuredApart() {
        val summary = Stats.summary(plugIn, Day.of(2026, 11, 29))
        assertEquals(Consumption(20_000, 600), summary.consumption)
        assertEquals(Consumption(23_000, 600), summary.charging)
        assertEquals(16.0, Stats.consumptionTrend(plugIn, Day.of(2026, 1, 1), electric = true).first().value)
        assertEquals(100.0, Stats.priceTrend(plugIn, Day.of(2026, 1, 1), electric = true).first().value)
    }

    @Test
    fun anElectricCarReportsItsChargesAndAPlugInHybridItsFuel() {
        val ev = Vehicle(VehicleId(1), "Ioniq", "Hyundai", "Ioniq 5", 2023, "", Fuel.Electric, "EUR", false)
        val phev = ev.copy(fuel = Fuel.PlugInHybrid)
        fun fuelVolume(vehicle: Vehicle) =
            Reports.build(listOf(vehicle), plugIn, Day.of(2026, 11, 29), null)
                .single { it.key.startsWith("fuel/") }
                .let { (Json.parse(it.payload) as Json.Obj).obj("body")?.long("volume") }
        assertEquals(23_000L, fuelVolume(ev))
        assertEquals(20_000L, fuelVolume(phev))
    }

    @Test
    fun theCsvKeepsWhichFillUpsWereCharges() {
        val ev = Vehicle(VehicleId(1), "Ioniq", "Hyundai", "Ioniq 5", 2023, "", Fuel.PlugInHybrid, "EUR", false)
        val rows = Csv.import(Csv.export(listOf(ev), plugIn))
        assertEquals(plugIn.map { it.electric }, rows.map { it.entry.electric })
        val row = "Ioniq,,,,2026-09-03,refuel,,100,9.00,EUR,9.000,true,false,,2023,electric"
        val old = Csv.HEADER.dropLast(1).joinToString(",") + "\r\n" + row + "\r\n"
        assertEquals(true, Csv.import(old).single().entry.electric)
        assertNull(Csv.import(old).single().entry.category)
    }
}
