package com.acpdk.mycheckcar.car

public enum class Item(public val id: String, public val engine: Boolean = false) {
    EngineOil("engine_oil", true),
    OilFilter("oil_filter", true),
    AirFilter("air_filter", true),
    CabinFilter("cabin_filter"),
    FuelFilter("fuel_filter", true),
    SparkPlugs("spark_plugs", true),
    BrakeFluid("brake_fluid"),
    Coolant("coolant"),
    TimingBelt("timing_belt", true),
    AccessoryBelt("accessory_belt", true),
    BrakePads("brake_pads"),
    BrakeDiscs("brake_discs"),
    Tyres("tyres"),
    TyreRotation("tyre_rotation"),
    Alignment("alignment"),
    Battery("battery"),
    Wipers("wipers"),
    TransmissionOil("transmission_oil"),
    AirConditioning("air_conditioning"),
    Inspection("inspection"),
    Checkup("checkup"),
    ;

    public companion object {
        public fun of(id: String?): Item? = entries.firstOrNull { it.id == id }

        public fun parse(text: String): Set<Item> = text.split(',').mapNotNullTo(linkedSetOf(), ::of)

        public fun join(items: Set<Item>): String = items.joinToString(",") { it.id }
    }
}

public enum class Package(
    public val id: String,
    public val service: ServiceType,
    public val required: Set<Item>,
    public val optional: List<Pair<Item, Boolean>>,
) {
    OilChange(
        "oil_change",
        ServiceType.OilChange,
        setOf(Item.EngineOil),
        listOf(Item.OilFilter to true, Item.AirFilter to false, Item.CabinFilter to false, Item.FuelFilter to false),
    ),
    Basic(
        "basic_service",
        ServiceType.General,
        setOf(Item.EngineOil, Item.OilFilter, Item.Checkup),
        listOf(Item.CabinFilter to true, Item.AirFilter to false, Item.Wipers to false, Item.TyreRotation to false),
    ),
    Intermediate(
        "intermediate_service",
        ServiceType.General,
        setOf(Item.EngineOil, Item.OilFilter, Item.Checkup),
        listOf(
            Item.AirFilter to true, Item.CabinFilter to true, Item.TyreRotation to true, Item.BrakeFluid to false,
            Item.SparkPlugs to false, Item.Wipers to false,
        ),
    ),
    Full(
        "full_service",
        ServiceType.General,
        setOf(Item.EngineOil, Item.OilFilter, Item.Checkup),
        listOf(
            Item.AirFilter to true, Item.CabinFilter to true, Item.FuelFilter to true, Item.SparkPlugs to true, Item.BrakeFluid to true,
            Item.TyreRotation to true, Item.Wipers to true, Item.Coolant to false, Item.AccessoryBelt to false,
            Item.TransmissionOil to false,
        ),
    ),
    Electric(
        "ev_service",
        ServiceType.General,
        setOf(Item.Checkup),
        listOf(
            Item.CabinFilter to true, Item.BrakeFluid to true, Item.TyreRotation to true, Item.Wipers to false, Item.Coolant to false,
            Item.AirConditioning to false, Item.TransmissionOil to false,
        ),
    ),
    Brakes("brakes", ServiceType.BrakePads, setOf(Item.BrakePads), listOf(Item.BrakeDiscs to false, Item.BrakeFluid to false)),
    Tyres("tyres", ServiceType.Tyres, setOf(Item.Tyres), listOf(Item.Alignment to true, Item.TyreRotation to false)),
    TimingBelt("timing_belt", ServiceType.TimingBelt, setOf(Item.TimingBelt), listOf(Item.AccessoryBelt to true, Item.Coolant to true)),
    Inspection("inspection", ServiceType.Inspection, setOf(Item.Inspection), emptyList()),
    Battery("battery", ServiceType.Battery, setOf(Item.Battery), emptyList()),
    AirConditioning("air_conditioning", ServiceType.AirConditioning, setOf(Item.AirConditioning), listOf(Item.CabinFilter to false)),
    Repair("repair", ServiceType.Repair, emptySet(), emptyList()),
    ;

    public fun fits(fuel: Fuel): Boolean = !fuel.electric || required.none { it.engine }

    public fun optional(fuel: Fuel): List<Pair<Item, Boolean>> = optional.filter { (item, _) -> !fuel.electric || !item.engine }

    public fun defaults(fuel: Fuel, standard: Set<Item>?): Set<Item> =
        required + optional(fuel).filter { (item, on) -> standard?.contains(item) ?: on }.map { it.first }

    public companion object {
        public fun of(id: String?): Package? = entries.firstOrNull { it.id == id }
    }
}

public data class ItemPlan(
    val vehicle: VehicleId,
    val item: Item,
    val months: Int?,
    val km: Long?,
    val enabled: Boolean = true,
    val lastDay: Day? = null,
    val lastKm: Long? = null,
)

public data class ItemStatus(val plan: ItemPlan, val lastDay: Day?, val lastKm: Long?, val dueDay: Day?, val dueKm: Long?) {
    val item: Item get() = plan.item
}

public object Maintenance {
    public fun defaults(fuel: Fuel): Map<Item, Interval> {
        val electric = fuel.electric
        val hybrid = fuel == Fuel.Hybrid || fuel == Fuel.PlugInHybrid
        return buildMap {
            if (!electric) {
                put(Item.EngineOil, Interval(12, 15_000))
                put(Item.OilFilter, Interval(12, 15_000))
                put(Item.AirFilter, Interval(24, 30_000))
                put(Item.FuelFilter, if (fuel == Fuel.Diesel) Interval(24, 30_000) else Interval(48, 60_000))
                if (fuel != Fuel.Diesel) put(Item.SparkPlugs, Interval(60, 60_000))
                put(Item.TimingBelt, Interval(72, 120_000))
                put(Item.AccessoryBelt, Interval(72, 120_000))
            }
            put(Item.CabinFilter, Interval(12, 15_000))
            put(Item.BrakeFluid, Interval(24, null))
            put(Item.Coolant, Interval(60, 100_000))
            put(Item.BrakePads, Interval(null, if (electric || hybrid) 70_000 else 40_000))
            put(Item.BrakeDiscs, Interval(null, if (electric || hybrid) 120_000 else 80_000))
            put(Item.Tyres, Interval(72, 50_000))
            put(Item.TyreRotation, Interval(null, 10_000))
            put(Item.Alignment, Interval(24, 20_000))
            put(Item.Battery, Interval(48, null))
            put(Item.Wipers, Interval(12, null))
            put(Item.TransmissionOil, Interval(null, 90_000))
            put(Item.AirConditioning, Interval(24, null))
            put(Item.Inspection, Interval(24, null))
            put(Item.Checkup, Interval(12, if (electric) 20_000 else 15_000))
        }
    }

    public fun legacy(service: ServiceType): Set<Item> = LEGACY[service].orEmpty()

    public fun itemsOf(entry: Entry): Set<Item> =
        when {
            entry.kind != EntryKind.Service -> emptySet()
            entry.items.isNotEmpty() -> entry.items
            else -> Package.of(entry.category)?.let { it.required + it.optional.filter { (_, on) -> on }.map { (item) -> item } }
                ?: ServiceType.of(entry.category)?.let(::legacy).orEmpty()
        }

    public fun status(vehicle: Vehicle, plans: List<ItemPlan>, entries: List<Entry>): List<ItemStatus> {
        val own = plans.associateBy { it.item }
        val done =
            entries
                .filter { it.vehicle == vehicle.id }
                .flatMap { entry -> itemsOf(entry).map { it to entry } }
                .groupBy({ it.first }, { it.second })
        return defaults(vehicle.fuel).map { (item, interval) ->
            val plan = own[item] ?: ItemPlan(vehicle.id, item, interval.months, interval.km)
            val last = done[item].orEmpty().maxWithOrNull(compareBy<Entry>({ it.day }, { it.odometer ?: 0L }))
            val lastDay = listOfNotNull(last?.day, plan.lastDay).maxOrNull()
            val lastKm = listOfNotNull(last?.odometer, plan.lastKm).maxOrNull()
            ItemStatus(
                plan,
                lastDay,
                lastKm,
                plan.months?.let { months -> lastDay?.plusMonths(months) },
                plan.km?.let { km -> lastKm?.plus(km) },
            )
        }
    }

    public fun reminders(vehicle: Vehicle, statuses: List<ItemStatus>): List<Reminder> =
        statuses
            .filter { it.plan.enabled && (it.dueDay != null || it.dueKm != null) }
            .map { status ->
                Reminder(
                    ReminderId(-(vehicle.id.value * ITEMS + status.item.ordinal + 1)),
                    vehicle.id,
                    "",
                    null,
                    status.dueDay,
                    status.dueKm,
                    status.plan.months,
                    status.plan.km,
                    item = status.item,
                )
            }

    public fun suggest(items: Set<Item>, fuel: Fuel): Package? =
        Package.entries
            .filter { pkg -> pkg.fits(fuel) && pkg.required.any(items::contains) }
            .maxByOrNull { pkg -> (pkg.required + pkg.optional(fuel).map { it.first }).count(items::contains) * BIG - pkg.optional.size }

    private val LEGACY: Map<ServiceType, Set<Item>> =
        mapOf(
            ServiceType.General to setOf(Item.EngineOil, Item.OilFilter, Item.Checkup),
            ServiceType.OilChange to setOf(Item.EngineOil, Item.OilFilter),
            ServiceType.AirFilter to setOf(Item.AirFilter),
            ServiceType.CabinFilter to setOf(Item.CabinFilter),
            ServiceType.FuelFilter to setOf(Item.FuelFilter),
            ServiceType.SparkPlugs to setOf(Item.SparkPlugs),
            ServiceType.BrakePads to setOf(Item.BrakePads),
            ServiceType.BrakeDiscs to setOf(Item.BrakeDiscs),
            ServiceType.BrakeFluid to setOf(Item.BrakeFluid),
            ServiceType.Coolant to setOf(Item.Coolant),
            ServiceType.TimingBelt to setOf(Item.TimingBelt),
            ServiceType.Battery to setOf(Item.Battery),
            ServiceType.Tyres to setOf(Item.Tyres),
            ServiceType.TyreRotation to setOf(Item.TyreRotation),
            ServiceType.Alignment to setOf(Item.Alignment),
            ServiceType.AirConditioning to setOf(Item.AirConditioning),
            ServiceType.Inspection to setOf(Item.Inspection),
        )
    private const val ITEMS = 1_000L
    private const val BIG = 100
}
