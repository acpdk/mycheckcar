package com.acpdk.mycheckcar.car

public enum class AlertKind { WeekBefore, OnTheDay }

public data class Alert(val reminder: Reminder, val vehicle: Vehicle, val kind: AlertKind, val day: Day) {
    val key: String get() = "${reminder.id.value}-${kind.name}"
}

public object Alerts {
    public const val DAYS_BEFORE: Long = 7
    public const val MAX: Int = 48

    public fun plan(vehicles: List<Vehicle>, reminders: List<Reminder>, today: Day): List<Alert> {
        val active = vehicles.filterNot { it.archived }.associateBy { it.id }
        return reminders
            .flatMap { reminder ->
                val vehicle = active[reminder.vehicle]
                val due = reminder.dueDay
                if (vehicle == null || due == null) {
                    emptyList()
                } else {
                    listOf(
                        Alert(reminder, vehicle, AlertKind.WeekBefore, due.plusDays(-DAYS_BEFORE)),
                        Alert(reminder, vehicle, AlertKind.OnTheDay, due),
                    )
                }
            }
            .filter { it.day >= today }
            .sortedBy { it.day }
            .take(MAX)
    }
}
