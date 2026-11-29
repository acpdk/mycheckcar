package com.acpdk.mycheckcar.car

public data class Consumption(val volume: Long, val km: Long) {
    public val per100: Double get() = volume / 1000.0 * 100.0 / km
}

public data class MonthTotal(val monthIndex: Int, val cents: Long)

public data class Segment(val day: Day, val consumption: Consumption, val cents: Long)

public data class Point(val day: Day, val value: Double)

public data class Summary(
    val spent: Long,
    val byKind: Map<EntryKind, Long>,
    val consumption: Consumption?,
    val lastConsumption: Consumption?,
    val charging: Consumption? = null,
    val lastCharging: Consumption? = null,
    val distance: Long?,
    val costPerKm: Double?,
    val fuelPerKm: Double?,
    val months: List<MonthTotal>,
    val income: Long = 0,
) {
    val balance: Long get() = income - spent
}

public object Stats {
    public fun summary(entries: List<Entry>, today: Day, months: Int = DEFAULT_MONTHS): Summary {
        val costs = entries.filterNot { it.kind == EntryKind.Income }
        val spent = costs.sumOf { it.cents }
        val byKind = EntryKind.entries.associateWith { kind -> entries.filter { it.kind == kind }.sumOf { it.cents } }
        val segments = segments(entries.filterNot { it.electric })
        val charges = segments(entries.filter { it.electric })
        val distance = distance(entries)
        return Summary(
            spent = spent,
            byKind = byKind,
            consumption = segments.takeIf { it.isNotEmpty() }?.let { all -> Consumption(all.sumOf { it.volume }, all.sumOf { it.km }) },
            lastConsumption = segments.lastOrNull(),
            charging = charges.takeIf { it.isNotEmpty() }?.let { all -> Consumption(all.sumOf { it.volume }, all.sumOf { it.km }) },
            lastCharging = charges.lastOrNull(),
            distance = distance,
            costPerKm = distance?.takeIf { it > 0 }?.let { spent.toDouble() / it },
            fuelPerKm = distance?.takeIf { it > 0 }?.let { (byKind[EntryKind.Refuel] ?: 0L).toDouble() / it },
            months = monthly(costs, today, months),
            income = byKind[EntryKind.Income] ?: 0L,
        )
    }

    public fun segments(entries: List<Entry>): List<Consumption> = dated(entries).map { it.consumption }

    public fun dated(entries: List<Entry>): List<Segment> {
        val fills =
            entries
                .filter { it.kind == EntryKind.Refuel && it.odometer != null && it.volume != null }
                .sortedWith(compareBy<Entry>({ it.odometer }, { it.day }, { it.id.value }))
        val result = mutableListOf<Segment>()
        var start: Long? = null
        var volume = 0L
        var cents = 0L
        for (fill in fills) {
            val odometer = fill.odometer ?: continue
            if (fill.missedPrevious) {
                start = null
                volume = 0L
                cents = 0L
            }
            volume += fill.volume ?: 0L
            cents += fill.cents
            if (fill.fullTank) {
                val from = start
                if (from != null && odometer > from) result += Segment(fill.day, Consumption(volume, odometer - from), cents)
                start = odometer
                volume = 0L
                cents = 0L
            }
        }
        return result
    }

    public fun consumptionTrend(entries: List<Entry>, from: Day, electric: Boolean = false): List<Point> =
        dated(entries.filter { it.electric == electric }).filter { it.day >= from }.map { Point(it.day, it.consumption.per100) }

    public fun priceTrend(entries: List<Entry>, from: Day, electric: Boolean = false): List<Point> =
        entries
            .filter { it.kind == EntryKind.Refuel && it.electric == electric && it.day >= from && it.cents > 0 && (it.volume ?: 0L) > 0 }
            .sortedWith(compareBy<Entry>({ it.day }, { it.odometer ?: 0L }))
            .map { Point(it.day, it.cents * VOLUME_UNIT / (it.volume ?: 1L).toDouble()) }

    public fun monthly(entries: List<Entry>, today: Day, months: Int): List<MonthTotal> {
        val last = today.monthIndex
        val first = last - months + 1
        val totals = entries.filter { it.kind != EntryKind.Income && it.day.monthIndex in first..last }.groupBy { it.day.monthIndex }
        return (first..last).map { index -> MonthTotal(index, totals[index].orEmpty().sumOf { it.cents }) }
    }

    public fun odometer(entries: List<Entry>): Long? = entries.mapNotNull { it.odometer }.maxOrNull()

    private fun distance(entries: List<Entry>): Long? {
        val readings = entries.mapNotNull { it.odometer }
        if (readings.isEmpty()) return null
        return (readings.max() - readings.min()).takeIf { it > 0 }
    }

    private const val DEFAULT_MONTHS = 6
    private const val VOLUME_UNIT = 1000.0
}
