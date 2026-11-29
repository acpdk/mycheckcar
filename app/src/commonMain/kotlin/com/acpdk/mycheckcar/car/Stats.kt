package com.acpdk.mycheckcar.car

public data class Consumption(val volume: Long, val km: Long) {
    public val per100: Double get() = volume / 1000.0 * 100.0 / km
}

public data class MonthTotal(val monthIndex: Int, val cents: Long)

public data class Summary(
    val spent: Long,
    val byKind: Map<EntryKind, Long>,
    val consumption: Consumption?,
    val lastConsumption: Consumption?,
    val distance: Long?,
    val costPerKm: Double?,
    val fuelPerKm: Double?,
    val months: List<MonthTotal>,
)

public object Stats {
    public fun summary(entries: List<Entry>, today: Day, months: Int = DEFAULT_MONTHS): Summary {
        val spent = entries.sumOf { it.cents }
        val byKind = EntryKind.entries.associateWith { kind -> entries.filter { it.kind == kind }.sumOf { it.cents } }
        val segments = segments(entries)
        val distance = distance(entries)
        return Summary(
            spent = spent,
            byKind = byKind,
            consumption = segments.takeIf { it.isNotEmpty() }?.let { all -> Consumption(all.sumOf { it.volume }, all.sumOf { it.km }) },
            lastConsumption = segments.lastOrNull(),
            distance = distance,
            costPerKm = distance?.takeIf { it > 0 }?.let { spent.toDouble() / it },
            fuelPerKm = distance?.takeIf { it > 0 }?.let { (byKind[EntryKind.Refuel] ?: 0L).toDouble() / it },
            months = monthly(entries, today, months),
        )
    }

    public fun segments(entries: List<Entry>): List<Consumption> {
        val fills =
            entries
                .filter { it.kind == EntryKind.Refuel && it.odometer != null && it.volume != null }
                .sortedWith(compareBy<Entry>({ it.odometer }, { it.day }, { it.id.value }))
        val result = mutableListOf<Consumption>()
        var start: Long? = null
        var volume = 0L
        for (fill in fills) {
            val odometer = fill.odometer ?: continue
            if (fill.missedPrevious) {
                start = null
                volume = 0L
            }
            volume += fill.volume ?: 0L
            if (fill.fullTank) {
                val from = start
                if (from != null && odometer > from) result += Consumption(volume, odometer - from)
                start = odometer
                volume = 0L
            }
        }
        return result
    }

    public fun odometer(entries: List<Entry>): Long? = entries.mapNotNull { it.odometer }.maxOrNull()

    private fun distance(entries: List<Entry>): Long? {
        val readings = entries.mapNotNull { it.odometer }
        val first = readings.minOrNull() ?: return null
        val last = readings.maxOrNull() ?: return null
        return (last - first).takeIf { it > 0 }
    }

    private fun monthly(entries: List<Entry>, today: Day, months: Int): List<MonthTotal> {
        val last = today.monthIndex
        val first = last - months + 1
        val totals = entries.filter { it.day.monthIndex in first..last }.groupBy { it.day.monthIndex }
        return (first..last).map { index -> MonthTotal(index, totals[index].orEmpty().sumOf { it.cents }) }
    }

    private const val DEFAULT_MONTHS = 6
}
