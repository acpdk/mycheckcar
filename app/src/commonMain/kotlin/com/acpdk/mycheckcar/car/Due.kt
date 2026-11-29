package com.acpdk.mycheckcar.car

public enum class Urgency { Later, Soon, Overdue }

public data class DueReminder(val reminder: Reminder, val urgency: Urgency, val daysLeft: Long?, val kmLeft: Long?)

public object Due {
    public const val SOON_DAYS: Long = 30
    public const val SOON_KM: Long = 1000

    public fun of(reminder: Reminder, today: Day, odometer: Long?): DueReminder {
        val daysLeft = reminder.dueDay?.let { it.epochDay - today.epochDay }
        val kmLeft = if (reminder.dueOdometer != null && odometer != null) reminder.dueOdometer - odometer else null
        val urgency =
            when {
                (daysLeft != null && daysLeft < 0) || (kmLeft != null && kmLeft < 0) -> Urgency.Overdue
                (daysLeft != null && daysLeft <= SOON_DAYS) || (kmLeft != null && kmLeft <= SOON_KM) -> Urgency.Soon
                else -> Urgency.Later
            }
        return DueReminder(reminder, urgency, daysLeft, kmLeft)
    }

    public fun sorted(reminders: List<Reminder>, today: Day, odometer: Long?): List<DueReminder> =
        reminders
            .map { of(it, today, odometer) }
            .sortedWith(
                compareByDescending<DueReminder> { it.urgency.ordinal }
                    .thenBy { it.daysLeft ?: Long.MAX_VALUE }
                    .thenBy { it.kmLeft ?: Long.MAX_VALUE },
            )

    public fun next(reminder: Reminder, done: Entry): Reminder =
        reminder.copy(
            dueDay = reminder.everyMonths?.let { done.day.plusMonths(it) } ?: reminder.dueDay?.takeIf { it > done.day },
            dueOdometer =
                reminder.everyKm?.let { every -> done.odometer?.plus(every) }
                    ?: reminder.dueOdometer?.takeIf { due -> done.odometer == null || due > done.odometer },
        )
}

public data class DueGroup(val items: List<Item>, val urgency: Urgency, val daysLeft: Long?, val kmLeft: Long?)

public object Groups {
    public fun of(parts: List<Reminder>, today: Day, odometer: Long?): DueGroup? {
        val due = parts.map { Due.of(it, today, odometer) }.filter { it.urgency != Urgency.Later }
        if (due.isEmpty()) return null
        return DueGroup(
            due.mapNotNull { it.reminder.item },
            due.maxOf { it.urgency },
            due.mapNotNull { it.daysLeft }.minOrNull(),
            due.mapNotNull { it.kmLeft }.minOrNull(),
        )
    }
}
