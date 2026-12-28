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
            "year",
            "fuel",
            "electric",
        )

    public const val CUSTOM: String = "custom:"

    public fun export(vehicles: List<Vehicle>, entries: List<Entry>, categories: List<Category> = emptyList()): String {
        val names = categories.associate { it.key to CUSTOM + it.name }
        val byId = vehicles.associateBy { it.id }
        val rows =
            entries
                .sortedWith(compareBy<Entry>({ it.vehicle.value }, { it.day }, { it.odometer ?: 0L }, { it.id.value }))
                .mapNotNull { entry -> byId[entry.vehicle]?.let { row(it, entry, names) } }
        return (listOf(HEADER) + rows).joinToString("\r\n", postfix = "\r\n") { fields -> fields.joinToString(",") { quote(it) } }
    }

    private fun row(vehicle: Vehicle, entry: Entry, names: Map<String, String>): List<String> =
        listOf(
            vehicle.name,
            vehicle.make,
            vehicle.model,
            vehicle.plate,
            entry.day.iso(),
            entry.kind.id,
            entry.category?.let { names[it] ?: it }.orEmpty(),
            entry.odometer?.toString().orEmpty(),
            Numbers.plain(entry.cents, 2),
            vehicle.currency,
            entry.volume?.let { Numbers.plain(it, 3) }.orEmpty(),
            if (entry.kind == EntryKind.Refuel) entry.fullTank.toString() else "",
            if (entry.kind == EntryKind.Refuel) entry.missedPrevious.toString() else "",
            entry.note,
            vehicle.year?.toString().orEmpty(),
            vehicle.fuel.id,
            if (entry.kind == EntryKind.Refuel) entry.electric.toString() else "",
        )

    public fun quote(field: String): String {
        val safe = if (field.isNotEmpty() && field[0] in FORMULA) "'$field" else field
        return if (safe.any { it in QUOTED }) "\"" + safe.replace("\"", "\"\"") + "\"" else safe
    }

    public data class Row(val vehicle: Vehicle, val entry: Entry)

    public class Invalid(public val line: Int) : Exception("Invalid CSV line $line")

    public fun import(text: String): List<Row> {
        val records = Records(text.removePrefix("\uFEFF")).all()
        val header = records.firstOrNull()?.map { it.trim() }.orEmpty()
        if (!header.containsAll(REQUIRED)) throw Invalid(1)
        val last = records.last()
        val cutShort = text.last() !in LINE_ENDS && last.size < header.size && last.any { it.isNotBlank() }
        if (cutShort) throw Invalid(records.size)
        val at = header.withIndex().associate { (index, name) -> name to index }
        return records.drop(1).withIndex().filterNot { (_, fields) -> fields.all { it.isBlank() } }.map { (index, fields) ->
            val line = index + 2
            row(line) { name -> at[name]?.let { fields.getOrNull(it) }?.let(::unquote).orEmpty() }
        }
    }

    private fun row(line: Int, field: (String) -> String): Row {
        fun <T> need(value: T?): T = value ?: throw Invalid(line)
        val kind = need(EntryKind.entries.firstOrNull { it.id == field("kind") })
        val refuel = kind == EntryKind.Refuel
        fun flag(name: String) = field(name).takeIf { refuel && it.isNotBlank() }?.let { need(it.lowercase().toBooleanStrictOrNull()) }
        val vehicle =
            Vehicle(
                VehicleId(0),
                need(field("vehicle").ifBlank { null }),
                field("make"),
                field("model"),
                field("year").toIntOrNull(),
                field("plate"),
                Fuel.of(field("fuel")),
                field("currency").ifBlank { "EUR" },
                false,
            )
        val entry =
            Entry(
                EntryId(0),
                vehicle.id,
                kind,
                need(Day.parse(field("date"))),
                field("odometer_km").ifBlank { null }?.let { need(it.toLongOrNull()) },
                need(Numbers.parse(field("amount"), 2)),
                field("category").ifBlank { null }?.takeUnless { refuel },
                field("note"),
                field("volume").ifBlank { null }?.let { need(Numbers.parse(it, VOLUME_PLACES)) }?.takeIf { refuel },
                flag("full_tank") ?: true,
                flag("missed_previous") ?: false,
                flag("electric") ?: (refuel && vehicle.fuel.electric),
            )
        return Row(vehicle, entry)
    }

    private fun unquote(field: String): String =
        if (field.length > 1 && field[0] == '\'' && field[1] in FORMULA) field.substring(1) else field

    private class Records(private val text: String) {
        private val records = mutableListOf<List<String>>()
        private var fields = mutableListOf<String>()
        private val field = StringBuilder()
        private var quoted = false
        private var index = 0

        fun all(): List<List<String>> {
            while (index < text.length) {
                if (quoted) inQuotes(text[index]) else outside(text[index])
                index++
            }
            if (quoted) throw Invalid(records.size + 1)
            if (field.isNotEmpty() || fields.isNotEmpty()) end()
            return records
        }

        private fun inQuotes(char: Char) {
            when {
                char == '"' && text.getOrNull(index + 1) == '"' -> field.append('"').also { index++ }
                char == '"' -> {
                    quoted = false
                    if (index + 1 < text.length && text[index + 1] !in FIELD_ENDS) throw Invalid(records.size + 1)
                }
                else -> field.append(char)
            }
        }

        private fun outside(char: Char) {
            when (char) {
                '"' -> if (field.isEmpty()) quoted = true else field.append(char)
                ',' -> fields += field.toString().also { field.clear() }
                '\r' -> {
                    if (text.getOrNull(index + 1) == '\n') index++
                    end()
                }
                '\n' -> end()
                else -> field.append(char)
            }
        }

        private fun end() {
            fields += field.toString()
            field.clear()
            records += fields
            fields = mutableListOf()
        }
    }

    private const val VOLUME_PLACES = 3
    private val REQUIRED = listOf("vehicle", "date", "kind", "amount")
    private val FORMULA = setOf('=', '+', '-', '@', '\t', '\r')
    private val LINE_ENDS = setOf('\n', '\r')
    private val FIELD_ENDS = setOf(',', '\n', '\r')
    private val QUOTED = setOf(',', '"', '\n', '\r')
}
