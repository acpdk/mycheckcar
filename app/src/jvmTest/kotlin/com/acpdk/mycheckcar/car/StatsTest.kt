package com.acpdk.mycheckcar.car

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class StatsTest {
    private val fills =
        listOf(
            sample(1, 1000, 40_000),
            sample(2, 1500, 30_000),
            sample(3, 1800, 10_000, full = false),
            sample(4, 2000, 15_000),
        )

    @Test
    fun consumptionRunsBetweenFullTanks() {
        assertEquals(listOf(Consumption(30_000, 500), Consumption(25_000, 500)), Stats.segments(fills))
    }

    @Test
    fun aMissedFillUpBreaksTheStretch() {
        val missed = listOf(sample(1, 1000, 40_000), sample(2, 1500, 30_000, missed = true), sample(3, 2000, 35_000))
        assertEquals(listOf(Consumption(35_000, 500)), Stats.segments(missed))
    }

    @Test
    fun summaryAddsUpCostsDistanceAndMonths() {
        val summary = Stats.summary(fills + sample(5, 2100, null, kind = EntryKind.Service, cents = 20_000), Day.of(2026, 11, 29))
        assertEquals(40_000L, summary.spent)
        assertEquals(1100L, summary.distance)
        assertEquals(20_000L, summary.byKind[EntryKind.Service])
        assertEquals(6, summary.months.size)
        assertEquals(40_000L, summary.months.last().cents)
        assertTrue(kotlin.math.abs(requireNotNull(summary.consumption).per100 - 5.5) < 1e-9)
    }

    @Test
    fun noReadingsMeansNoDistance() {
        val summary = Stats.summary(listOf(sample(1, null, null, kind = EntryKind.Expense)), Day.of(2026, 11, 29))
        assertNull(summary.distance)
        assertNull(summary.costPerKm)
        assertNull(summary.consumption)
    }
}
