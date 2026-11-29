package com.acpdk.mycheckcar.car

public enum class Fuel(public val id: String) {
    Petrol("petrol"),
    Diesel("diesel"),
    Hybrid("hybrid"),
    PlugInHybrid("plugin_hybrid"),
    Electric("electric"),
    Lpg("lpg"),
    Cng("cng"),
    ;

    public val electric: Boolean get() = this == Electric

    public companion object {
        public fun of(id: String): Fuel = entries.firstOrNull { it.id == id } ?: Petrol
    }
}

public enum class EntryKind(public val id: String) {
    Refuel("refuel"),
    Service("service"),
    Expense("expense"),
    Income("income"),
    ;

    public companion object {
        public fun of(id: String): EntryKind = entries.firstOrNull { it.id == id } ?: Expense
    }
}

public enum class ServiceType(public val id: String) {
    General("general"),
    OilChange("oil_change"),
    AirFilter("air_filter"),
    CabinFilter("cabin_filter"),
    FuelFilter("fuel_filter"),
    SparkPlugs("spark_plugs"),
    Fluids("fluids"),
    BrakePads("brake_pads"),
    BrakeDiscs("brake_discs"),
    BrakeFluid("brake_fluid"),
    Coolant("coolant"),
    TimingBelt("timing_belt"),
    Battery("battery"),
    Tyres("tyres"),
    TyreRotation("tyre_rotation"),
    Alignment("alignment"),
    Clutch("clutch"),
    Suspension("suspension"),
    AirConditioning("air_conditioning"),
    Inspection("inspection"),
    Repair("repair"),
    ;

    public companion object {
        public fun of(id: String?): ServiceType? = entries.firstOrNull { it.id == id }
    }
}

public enum class ExpenseType(public val id: String) {
    Insurance("insurance"),
    Tax("tax"),
    Parking("parking"),
    Tolls("tolls"),
    Washing("washing"),
    Fine("fine"),
    Financing("financing"),
    Accessories("accessories"),
    Other("other"),
    ;

    public companion object {
        public fun of(id: String?): ExpenseType? = entries.firstOrNull { it.id == id }
    }
}

public enum class IncomeType(public val id: String) {
    Rides("rides"),
    Tips("tips"),
    Delivery("delivery"),
    Mileage("mileage"),
    Other("other"),
    ;

    public companion object {
        public fun of(id: String?): IncomeType? = entries.firstOrNull { it.id == id }
    }
}

public data class Category(val id: Long, val kind: EntryKind, val name: String) {
    val key: String get() = PREFIX + id

    public companion object {
        public const val PREFIX: String = "custom:"

        public fun idOf(key: String?): Long? = key?.takeIf { it.startsWith(PREFIX) }?.removePrefix(PREFIX)?.toLongOrNull()
    }
}

public data class Interval(val months: Int?, val km: Long?)

public object Templates {
    public val services: Map<ServiceType, Interval> =
        mapOf(
            ServiceType.General to Interval(12, 15_000),
            ServiceType.OilChange to Interval(12, 15_000),
            ServiceType.AirFilter to Interval(24, 30_000),
            ServiceType.CabinFilter to Interval(12, 15_000),
            ServiceType.FuelFilter to Interval(48, 60_000),
            ServiceType.SparkPlugs to Interval(60, 60_000),
            ServiceType.Fluids to Interval(12, 15_000),
            ServiceType.BrakePads to Interval(null, 40_000),
            ServiceType.BrakeDiscs to Interval(null, 80_000),
            ServiceType.BrakeFluid to Interval(24, null),
            ServiceType.Coolant to Interval(48, 60_000),
            ServiceType.TimingBelt to Interval(60, 100_000),
            ServiceType.Battery to Interval(48, null),
            ServiceType.Tyres to Interval(60, 40_000),
            ServiceType.TyreRotation to Interval(null, 10_000),
            ServiceType.Alignment to Interval(24, 20_000),
            ServiceType.AirConditioning to Interval(24, null),
            ServiceType.Inspection to Interval(24, null),
        )

    public val expenses: Map<ExpenseType, Interval> =
        mapOf(
            ExpenseType.Insurance to Interval(12, null),
            ExpenseType.Tax to Interval(12, null),
            ExpenseType.Financing to Interval(1, null),
        )
}
