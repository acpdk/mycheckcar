package com.acpdk.mycheckcar.car

fun sample(
    id: Long,
    odometer: Long?,
    volume: Long?,
    full: Boolean = true,
    missed: Boolean = false,
    kind: EntryKind = EntryKind.Refuel,
    cents: Long = 5000,
    day: Day = Day.of(2026, 11, 1),
    category: String? = null,
) = Entry(EntryId(id), VehicleId(1), kind, day, odometer, cents, category, "", volume, full, missed)
