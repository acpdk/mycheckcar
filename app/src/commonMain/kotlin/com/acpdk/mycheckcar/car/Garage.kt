package com.acpdk.mycheckcar.car

import kotlin.jvm.JvmInline

@JvmInline
public value class VehicleId(public val value: Long)

@JvmInline
public value class EntryId(public val value: Long)

@JvmInline
public value class ReminderId(public val value: Long)

public data class Vehicle(
    val id: VehicleId,
    val name: String,
    val make: String,
    val model: String,
    val year: Int?,
    val plate: String,
    val fuel: Fuel,
    val currency: String,
    val archived: Boolean,
    val work: Boolean = false,
    val units: Units = Units.Metric,
)

public data class Entry(
    val id: EntryId,
    val vehicle: VehicleId,
    val kind: EntryKind,
    val day: Day,
    val odometer: Long?,
    val cents: Long,
    val category: String?,
    val note: String,
    val volume: Long?,
    val fullTank: Boolean,
    val missedPrevious: Boolean,
    val electric: Boolean = false,
    val items: Set<Item> = emptySet(),
) {
    val service: ServiceType? get() = if (kind == EntryKind.Service) ServiceType.of(category) ?: Package.of(category)?.service else null

    val expense: ExpenseType? get() = if (kind == EntryKind.Expense) ExpenseType.of(category) else null

    val income: IncomeType? get() = if (kind == EntryKind.Income) IncomeType.of(category) else null

    val custom: Long? get() = Category.idOf(category)
}

public data class Reminder(
    val id: ReminderId,
    val vehicle: VehicleId,
    val title: String,
    val service: ServiceType?,
    val dueDay: Day?,
    val dueOdometer: Long?,
    val everyMonths: Int?,
    val everyKm: Long?,
    val expense: ExpenseType? = null,
    val item: Item? = null,
)
