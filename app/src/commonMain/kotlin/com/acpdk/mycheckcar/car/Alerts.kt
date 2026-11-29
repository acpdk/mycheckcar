package com.acpdk.mycheckcar.car

public enum class AlertKind { WeekBefore, OnTheDay }

public data class Alert(
    val reminder: Reminder,
    val vehicle: Vehicle,
    val kind: AlertKind,
    val day: Day,
    val items: List<Item> = emptyList(),
) {
    val key: String
        get() = if (items.isEmpty()) "${reminder.id.value}-${kind.name}" else "m${vehicle.id.value}-${day.epochDay}-${kind.name}"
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
            .let(::grouped)
            .sortedBy { it.day }
            .take(MAX)
    }

    private fun grouped(alerts: List<Alert>): List<Alert> {
        val (parts, others) = alerts.partition { it.reminder.item != null }
        val groups =
            parts.groupBy { Triple(it.vehicle.id, it.kind, it.day) }.values.map { same ->
                same.first().copy(items = same.mapNotNull { it.reminder.item })
            }
        return others + groups
    }
}
