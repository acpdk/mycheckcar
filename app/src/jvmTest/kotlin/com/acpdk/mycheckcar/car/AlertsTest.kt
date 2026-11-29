package com.acpdk.mycheckcar.car

import kotlin.test.Test
import kotlin.test.assertEquals

class AlertsTest {
    private val car = Vehicle(VehicleId(1), "León", "Seat", "León", 2019, "", Fuel.Petrol, "EUR", false)
    private val sold = car.copy(id = VehicleId(2), archived = true)
    private val itv = Reminder(ReminderId(1), car.id, "ITV", ServiceType.Inspection, Day.of(2026, 12, 12), null, 12, null)
    private val today = Day.of(2026, 11, 29)

    @Test
    fun aDatedReminderWarnsAWeekBeforeAndOnTheDay() {
        val alerts = Alerts.plan(listOf(car), listOf(itv), today)
        assertEquals(listOf(Day.of(2026, 12, 5), Day.of(2026, 12, 12)), alerts.map { it.day })
        assertEquals(listOf("1-WeekBefore", "1-OnTheDay"), alerts.map { it.key })
    }

    @Test
    fun pastDaysDistanceOnlyRemindersAndArchivedVehiclesAreLeftOut() {
        val soon = itv.copy(id = ReminderId(2), dueDay = Day.of(2026, 12, 2))
        val byKm = itv.copy(id = ReminderId(3), dueDay = null, dueOdometer = 60_000)
        val ofSold = itv.copy(id = ReminderId(4), vehicle = sold.id)
        val alerts = Alerts.plan(listOf(car, sold), listOf(soon, byKm, ofSold), today)
        assertEquals(listOf("2-OnTheDay"), alerts.map { it.key })
    }

    @Test
    fun thePlanIsCappedAtTheNearest() {
        val many = (1L..40L).map { itv.copy(id = ReminderId(it), dueDay = Day.of(2027, 1, 1).plusDays(it)) }
        val alerts = Alerts.plan(listOf(car), many, today)
        assertEquals(Alerts.MAX, alerts.size)
        assertEquals(Day.of(2027, 1, 1).plusDays(1 - Alerts.DAYS_BEFORE), alerts.first().day)
    }
}
