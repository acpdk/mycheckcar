package com.acpdk.mycheckcar.car

public object Csv {
    public val HEADER: List<String> =
        listOf(
            "vehicle",
            "make",
            "model",
            "plate",
            "date",
            "kind",
            "category",
            "odometer_km",
            "amount",
            "currency",
            "volume",
            "full_tank",
            "missed_previous",
            "note",
        )

    public fun export(vehicles: List<Vehicle>, entries: List<Entry>): String {
        val byId = vehicles.associateBy { it.id }
        val rows =
            entries
                .sortedWith(compareBy<Entry>({ it.vehicle.value }, { it.day }, { it.odometer ?: 0L }, { it.id.value }))
                .mapNotNull { entry -> byId[entry.vehicle]?.let { row(it, entry) } }
        return (listOf(HEADER) + rows).joinToString("\r\n", postfix = "\r\n") { fields -> fields.joinToString(",") { quote(it) } }
    }

    private fun row(vehicle: Vehicle, entry: Entry): List<String> =
        listOf(
            vehicle.name,
            vehicle.make,
            vehicle.model,
            vehicle.plate,
            entry.day.iso(),
            entry.kind.id,
            entry.category.orEmpty(),
            entry.odometer?.toString().orEmpty(),
            Numbers.plain(entry.cents, 2),
            vehicle.currency,
            entry.volume?.let { Numbers.plain(it, 3) }.orEmpty(),
            if (entry.kind == EntryKind.Refuel) entry.fullTank.toString() else "",
            if (entry.kind == EntryKind.Refuel) entry.missedPrevious.toString() else "",
            entry.note,
        )

    public fun quote(field: String): String {
        val safe = if (field.isNotEmpty() && field[0] in FORMULA) "'$field" else field
        return if (safe.any { it in QUOTED }) "\"" + safe.replace("\"", "\"\"") + "\"" else safe
    }

    private val FORMULA = setOf('=', '+', '-', '@', '\t', '\r')
    private val QUOTED = setOf(',', '"', '\n', '\r')
}
