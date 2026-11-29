package com.acpdk.mycheckcar.car

import kotlin.test.Test
import kotlin.test.assertEquals

class TrendsTest {
    private val entries =
        listOf(
            sample(1, 10_000, 40_000, day = Day.of(2026, 5, 2), cents = 6_000),
            sample(2, 10_800, 44_000, day = Day.of(2026, 6, 1), cents = 6_820),
            sample(3, 11_500, 35_000, day = Day.of(2026, 9, 9), cents = 5_250),
            sample(4, 12_000, 30_000, day = Day.of(2026, 11, 2), cents = 4_500),
        )

    @Test
    fun consumptionIsDatedByTheFillUpThatClosesEachSegment() {
        val points = Stats.consumptionTrend(entries, Day.of(2026, 6, 1))
        assertEquals(listOf(Day.of(2026, 6, 1), Day.of(2026, 9, 9), Day.of(2026, 11, 2)), points.map { it.day })
        assertEquals(listOf(5.5, 5.0, 6.0), points.map { it.value })
    }

    @Test
    fun pricePerUnitComesFromAmountAndVolume() {
        val points = Stats.priceTrend(entries, Day.of(2026, 9, 1))
        assertEquals(listOf(150.0, 150.0), points.map { it.value })
        assertEquals(155.0, Stats.priceTrend(entries, Day.of(2026, 6, 1)).first().value)
    }

    @Test
    fun monthlyCoversTheWholeRangeWithEmptyMonths() {
        val months = Stats.monthly(entries, Day.of(2026, 11, 29), 12)
        assertEquals(12, months.size)
        assertEquals(Day.of(2025, 12, 1).monthIndex, months.first().monthIndex)
        assertEquals(listOf(0L, 0L, 0L, 0L, 0L, 6_000L, 6_820L, 0L, 0L, 5_250L, 0L, 4_500L), months.map { it.cents })
    }
}
