package com.acpdk.mycheckcar.community

import com.acpdk.mycheckcar.car.Day
import com.acpdk.mycheckcar.car.Entry
import com.acpdk.mycheckcar.car.EntryKind
import com.acpdk.mycheckcar.car.Maintenance
import com.acpdk.mycheckcar.car.ServiceType
import com.acpdk.mycheckcar.car.Stats
import com.acpdk.mycheckcar.car.Vehicle
import com.acpdk.mycheckcar.community.Json.Raw

public data class Draft(val key: String, val payload: String, val open: Boolean = false)

public object Reports {
    public const val SCHEMA: Int = 2
    public const val BATCH: Int = 50
    private const val MONTHS = 12
    private const val ODOMETER_STEP = 10_000L
    private const val NAME_LIMIT = 40
    private val YEARS = 1950..2100
    private val VERSION = Regex("[A-Za-z0-9.+-]{1,24}")
    private val FUEL_KM = 50L..20_000L
    private val COST_KM = 1_000L..200_000L
    private val INTERVAL_KM = 0L..500_000L
    private val INTERVAL_MONTHS = 0L..240L

    public fun build(vehicles: List<Vehicle>, entries: List<Entry>, today: Day, country: String?): List<Draft> {
        val byVehicle = entries.groupBy { it.vehicle }
        return vehicles.flatMap { vehicle ->
            val own = byVehicle[vehicle.id].orEmpty()
            val context = Context(vehicle, country)
            fuel(context, own, today) + services(context, own) + intervals(context, own, today) + costs(context, own, today)
        }
    }

    /** A batch says which app sent it and which consent text the user accepted, never which install. */
    public fun batch(reports: List<Pair<String, String>>, app: String?, consent: Long): String =
        Json.obj(
            "schema" to SCHEMA,
            "client" to Raw(Json.obj("app" to app?.takeIf { it.matches(VERSION) }, "consent" to consent)),
            "reports" to Raw(reports.joinToString(",", "[", "]") { (id, payload) -> withId(id, payload) }),
        )

    private fun withId(id: String, payload: String) = "{\"id\":${Json.quote(id)}," + payload.removePrefix("{")

    private class Context(val vehicle: Vehicle, val country: String?) {
        val described: Raw? =
            vehicle.year?.takeIf { it in YEARS && vehicle.make.isNotBlank() && vehicle.model.isNotBlank() }?.let { year ->
                Raw(
                    Json.obj(
                        "make" to vehicle.make.trim().take(NAME_LIMIT),
                        "model" to vehicle.model.trim().take(NAME_LIMIT),
                        "year" to year,
                        "fuel" to vehicle.fuel.id,
                    ),
                )
            }

        fun report(kind: String, body: String, money: Boolean): String =
            Json.obj(
                "kind" to kind,
                "vehicle" to described,
                "country" to country,
                "currency" to vehicle.currency.takeIf { money },
                "body" to Raw(body),
            )
    }

    private fun fuel(context: Context, entries: List<Entry>, today: Day): List<Draft> {
        val segments = Stats.dated(entries.filter { it.electric == context.vehicle.fuel.electric })
        return segments
            .filter { it.day.monthIndex < today.monthIndex }
            .groupBy { it.day.monthIndex }
            .mapNotNull { (month, list) ->
                val km = list.sumOf { it.consumption.km }
                val litres = list.sumOf { it.consumption.volume }
                val spent = list.sumOf { it.cents }
                if (km !in FUEL_KM || litres <= 0) return@mapNotNull null
                val body = Json.obj("month" to month % MONTHS + 1, "km" to km, "volume" to litres, "cents" to spent.takeIf { it > 0 })
                Draft("fuel/${context.vehicle.id.value}/$month", context.report("fuel", body, spent > 0))
            }
    }

    private fun services(context: Context, entries: List<Entry>): List<Draft> =
        entries
            .filter { it.kind == EntryKind.Service && it.cents > 0 }
            .mapNotNull { entry ->
                val service = ServiceType.of(entry.category) ?: return@mapNotNull null
                val body =
                    Json.obj(
                        "service" to service.id,
                        "cents" to entry.cents,
                        "odometer" to entry.odometer?.let { it / ODOMETER_STEP * ODOMETER_STEP },
                    )
                Draft("service/${entry.id.value}", context.report("service", body, true))
            }

    private fun intervals(context: Context, entries: List<Entry>, today: Day): List<Draft> {
        val odometer = entries.mapNotNull { it.odometer }.maxOrNull()
        return entries
            .filter { it.kind == EntryKind.Service && it.odometer != null }
            .flatMap { entry -> Maintenance.itemsOf(entry).map { it to entry } }
            .groupBy({ it.first }, { it.second })
            .flatMap { (item, list) ->
                val done = list.sortedWith(compareBy<Entry>({ it.day }, { it.odometer }))
                done.mapIndexedNotNull { index, from ->
                    val to = done.getOrNull(index + 1)
                    val km = (to?.odometer ?: odometer ?: return@mapIndexedNotNull null) - (from.odometer ?: 0L)
                    val months = months(from.day, to?.day ?: today)
                    if (km !in INTERVAL_KM || months !in INTERVAL_MONTHS) return@mapIndexedNotNull null
                    val body = Json.obj("service" to item.id, "km" to km, "months" to months, "done" to (to != null))
                    Draft("interval/${from.id.value}/${item.id}", context.report("interval", body, false), open = to == null)
                }
            }
    }

    private fun costs(context: Context, entries: List<Entry>, today: Day): List<Draft> =
        entries
            .filterNot { it.kind == EntryKind.Income }
            .groupBy { it.day.year }
            .filterKeys { it < today.year }
            .mapNotNull { (year, list) ->
                val end = list.mapNotNull { it.odometer }.maxOrNull() ?: return@mapNotNull null
                val start =
                    entries.filter { it.day.year < year }.mapNotNull { it.odometer }.maxOrNull()
                        ?: list.mapNotNull { it.odometer }.min()
                val km = end - start
                val cents = list.sumOf { it.cents }
                if (km !in COST_KM || cents <= 0) return@mapNotNull null
                Draft("cost/${context.vehicle.id.value}/$year", context.report("cost", Json.obj("km" to km, "cents" to cents), true))
            }

    private fun months(from: Day, to: Day): Long {
        val whole = to.monthIndex - from.monthIndex - if (to.dayOfMonth < from.dayOfMonth) 1 else 0
        return whole.toLong().coerceAtLeast(0)
    }
}
