package com.acpdk.mycheckcar.car

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DueTest {
    private val oil = Reminder(ReminderId(1), VehicleId(1), "Oil", ServiceType.OilChange, Day.of(2026, 12, 10), 30_000, 12, 15_000)

    @Test
    fun urgencyFollowsTheNearestLimit() {
        assertEquals(Urgency.Soon, Due.of(oil, Day.of(2026, 11, 29), 20_000).urgency)
        assertEquals(Urgency.Soon, Due.of(oil, Day.of(2026, 1, 1), 29_500).urgency)
        assertEquals(Urgency.Overdue, Due.of(oil, Day.of(2027, 1, 1), 20_000).urgency)
        assertEquals(Urgency.Later, Due.of(oil, Day.of(2026, 1, 1), 1000).urgency)
    }

    @Test
    fun aRepeatingReminderMovesOnFromTheService() {
        val next = Due.next(oil, sample(9, 29_500, null, kind = EntryKind.Service, day = Day.of(2026, 12, 1)))
        assertEquals(Day.of(2027, 12, 1), next.dueDay)
        assertEquals(44_500L, next.dueOdometer)
    }

    @Test
    fun aOneOffReminderEndsWithTheService() {
        val once = oil.copy(everyMonths = null, everyKm = null)
        val next = Due.next(once, sample(9, 30_500, null, kind = EntryKind.Service, day = Day.of(2026, 12, 20)))
        assertNull(next.dueDay)
        assertNull(next.dueOdometer)
    }
}
