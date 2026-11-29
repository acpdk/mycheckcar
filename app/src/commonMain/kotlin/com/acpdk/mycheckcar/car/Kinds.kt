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
    OilChange("oil_change"),
    AirFilter("air_filter"),
    CabinFilter("cabin_filter"),
    FuelFilter("fuel_filter"),
    SparkPlugs("spark_plugs"),
    BrakePads("brake_pads"),
    BrakeDiscs("brake_discs"),
    BrakeFluid("brake_fluid"),
    Coolant("coolant"),
    TimingBelt("timing_belt"),
    Battery("battery"),
    Tyres("tyres"),
    Alignment("alignment"),
    Clutch("clutch"),
    Suspension("suspension"),
    AirConditioning("air_conditioning"),
    Inspection("inspection"),
    General("general"),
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
