package com.acpdk.mycheckcar.community

import com.acpdk.mycheckcar.car.Day
import com.acpdk.mycheckcar.car.Vehicle

public data class Spread(val reports: Long, val low: Double, val middle: Double, val high: Double)

public data class PeerGroup(val level: String, val spread: Spread)

public data class FuelPrice(val month: String, val perUnit: Double, val reports: Long)

public data class Peers(val consumption: PeerGroup?, val costPerKm: Spread?, val fuelPrice: FuelPrice?) {
    val empty: Boolean get() = consumption == null && costPerKm == null && fuelPrice == null
}

public class Knowledge private constructor(private val root: Json.Obj) {
    public fun peers(vehicle: Vehicle, today: Day, country: String?): Peers =
        Peers(consumption(vehicle), costPerKm(vehicle, today), fuelPrice(vehicle, country))

    private fun consumption(vehicle: Vehicle): PeerGroup? {
        val rows = root.list("consumption").filterIsInstance<Json.Obj>().filter { it.long("quarter") == 0L }
        val fuel = vehicle.fuel.id
        val make = normalize(vehicle.make)
        val model = normalize(vehicle.model)
        val keys =
            buildList {
                if (make.isNotEmpty() && model.isNotEmpty()) add("model" to "$fuel/$make/$model")
                if (make.isNotEmpty()) add("make" to "$fuel/$make")
                add("fuel" to fuel)
            }
        return keys.firstNotNullOfOrNull { (level, key) ->
            rows.firstOrNull { it.string("level") == level && it.string("key") == key }?.let { row ->
                spread(row, "p10", "p50", "p90")?.let { PeerGroup(level, it) }
            }
        }
    }

    private fun costPerKm(vehicle: Vehicle, today: Day): Spread? {
        val rows =
            root.list("cost_per_km").filterIsInstance<Json.Obj>()
                .filter { it.string("currency") == vehicle.currency && it.string("fuel") == vehicle.fuel.id }
        val age = vehicle.year?.let { today.year - it }?.let(::ageBucket)
        return listOfNotNull(age, "all").firstNotNullOfOrNull { bucket ->
            rows.firstOrNull { it.string("age") == bucket }?.let { spread(it, "p25", "p50", "p75") }
        }
    }

    private fun fuelPrice(vehicle: Vehicle, country: String?): FuelPrice? =
        root.list("fuel_prices").filterIsInstance<Json.Obj>()
            .filter { it.string("country") == country && it.string("currency") == vehicle.currency && it.string("fuel") == vehicle.fuel.id }
            .maxByOrNull { it.string("month").orEmpty() }
            ?.let { row ->
                val price = row.number("p50") ?: return@let null
                FuelPrice(row.string("month").orEmpty(), price, row.long("reports") ?: 0L)
            }

    private fun spread(row: Json.Obj, low: String, middle: String, high: String): Spread? {
        val center = row.number(middle) ?: return null
        return Spread(row.long("reports") ?: 0L, row.number(low) ?: center, center, row.number(high) ?: center)
    }

    public companion object {
        public const val SCHEMA: Long = 1
        private val SPACES = Regex("\\s+")

        public fun parse(text: String): Knowledge? =
            runCatching { Json.parse(text) as? Json.Obj }.getOrNull()
                ?.takeIf { it.long("schema") == SCHEMA }
                ?.let(::Knowledge)

        public fun normalize(text: String): String = text.trim().lowercase().replace(SPACES, " ")

        private fun ageBucket(age: Int): String =
            when {
                age <= 3 -> "0-3"
                age <= 7 -> "4-7"
                age <= 12 -> "8-12"
                else -> "13+"
            }
    }
}
