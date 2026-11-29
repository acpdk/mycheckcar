package com.acpdk.mycheckcar.car

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DayTest {
    @Test
    fun convertsBetweenEpochDaysAndCalendarDates() {
        assertEquals(0L, Day.of(1970, 1, 1).epochDay)
        assertEquals("2026-11-29", Day.of(2026, 11, 29).iso())
        for (epochDay in -800_000L..800_000L step 997) {
            val day = Day(epochDay)
            assertEquals(day, Day.of(day.year, day.month, day.dayOfMonth))
        }
    }

    @Test
    fun parsesOnlyRealDates() {
        assertEquals("2024-02-29", Day.parse("2024-02-29")?.iso())
        assertEquals("2026-03-05", Day.parse(" 2026-3-5 ")?.iso())
        assertNull(Day.parse("2023-02-29"))
        assertNull(Day.parse("29/11/2026"))
    }

    @Test
    fun addsMonthsKeepingTheDayWithinTheMonth() {
        assertEquals("2026-02-28", Day.of(2026, 1, 31).plusMonths(1).iso())
        assertEquals("2025-11-15", Day.of(2026, 11, 15).plusMonths(-12).iso())
        assertEquals("2026-03-01", Day.ofMonthIndex(Day.of(2026, 3, 9).monthIndex).iso())
    }
}
