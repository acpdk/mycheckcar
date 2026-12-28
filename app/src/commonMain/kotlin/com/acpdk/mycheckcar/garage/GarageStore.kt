package com.acpdk.mycheckcar.garage

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.acpdk.mycheckcar.AppDatabase
import com.acpdk.mycheckcar.car.Category
import com.acpdk.mycheckcar.car.Csv
import com.acpdk.mycheckcar.car.Day
import com.acpdk.mycheckcar.car.DistanceUnit
import com.acpdk.mycheckcar.car.Due
import com.acpdk.mycheckcar.car.Economy
import com.acpdk.mycheckcar.car.Entry
import com.acpdk.mycheckcar.car.EntryId
import com.acpdk.mycheckcar.car.EntryKind
import com.acpdk.mycheckcar.car.ExpenseType
import com.acpdk.mycheckcar.car.Fuel
import com.acpdk.mycheckcar.car.Item
import com.acpdk.mycheckcar.car.ItemPlan
import com.acpdk.mycheckcar.car.ItemStatus
import com.acpdk.mycheckcar.car.Maintenance
import com.acpdk.mycheckcar.car.Package
import com.acpdk.mycheckcar.car.Reminder
import com.acpdk.mycheckcar.car.ReminderId
import com.acpdk.mycheckcar.car.ServiceType
import com.acpdk.mycheckcar.car.Units
import com.acpdk.mycheckcar.car.Vehicle
import com.acpdk.mycheckcar.car.VehicleId
import com.acpdk.mycheckcar.car.VolumeUnit
import dev.acpdk.core.storage.PreferenceKey
import dev.acpdk.core.storage.Preferences
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.withContext

@Suppress("TooManyFunctions")
public class GarageStore(
    database: AppDatabase,
    private val preferences: Preferences,
    private val io: CoroutineContext,
    private val now: () -> Long,
    public val today: () -> Day,
) {
    private val vehicles = database.vehicleQueries
    private val entries = database.entryQueries
    private val reminders = database.reminderQueries
    private val categoryQueries = database.categoryQueries
    private val planQueries = database.planQueries

    public val allVehicles: Flow<List<Vehicle>> = vehicles.all(::vehicle).asFlow().mapToList(io)

    public val allEntries: Flow<List<Entry>> = entries.all(::entry).asFlow().mapToList(io)

    public val allPlans: Flow<List<ItemPlan>> = planQueries.all(::plan).asFlow().mapToList(io)

    public val allMaintenance: Flow<List<Reminder>> =
        combine(allVehicles, allEntries, allPlans) { vehicles, entries, plans ->
            vehicles.filterNot { it.archived }.flatMap { vehicle ->
                Maintenance.reminders(vehicle, Maintenance.status(vehicle, plans.filter { it.vehicle == vehicle.id }, entries))
            }
        }

    public val categories: Flow<List<Category>> =
        categoryQueries.all { id, kind, name -> Category(id, EntryKind.of(kind), name) }.asFlow().mapToList(io)

    public val allReminders: Flow<List<Reminder>> = reminders.all(::reminder).asFlow().mapToList(io)

    public val current: Flow<Vehicle?> =
        combine(allVehicles, preferences.value(SELECTED)) { list, selected ->
            val active = list.filterNot { it.archived }
            active.firstOrNull { it.id.value == selected } ?: active.firstOrNull() ?: list.firstOrNull()
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    public val currentEntries: Flow<List<Entry>> =
        current.flatMapLatest { vehicle -> vehicle?.let { entriesOf(it.id) } ?: flowOf(emptyList()) }

    @OptIn(ExperimentalCoroutinesApi::class)
    public val currentReminders: Flow<List<Reminder>> =
        current.flatMapLatest { vehicle -> vehicle?.let { remindersOf(it.id) } ?: flowOf(emptyList()) }

    @OptIn(ExperimentalCoroutinesApi::class)
    public val currentMaintenance: Flow<List<ItemStatus>> =
        current.flatMapLatest { vehicle ->
            if (vehicle == null) {
                flowOf(emptyList())
            } else {
                combine(entriesOf(vehicle.id), plansOf(vehicle.id)) { entries, plans -> Maintenance.status(vehicle, plans, entries) }
            }
        }

    public fun plansOf(id: VehicleId): Flow<List<ItemPlan>> = planQueries.forVehicle(id.value, ::plan).asFlow().mapToList(io)

    public suspend fun save(plan: ItemPlan): Unit =
        withContext(io) {
            planQueries.upsert(
                plan.vehicle.value,
                plan.item.id,
                plan.months?.toLong(),
                plan.km,
                flag(plan.enabled),
                plan.lastDay?.epochDay,
                plan.lastKm,
            )
        }

    public suspend fun reset(vehicle: VehicleId, item: Item): Unit = withContext(io) { planQueries.reset(vehicle.value, item.id) }

    public fun standard(pkg: Package): Flow<Set<Item>?> = preferences.value(standardKey(pkg))

    public suspend fun saveStandard(pkg: Package, items: Set<Item>): Unit = preferences.set(standardKey(pkg), items)

    public suspend fun migrateReminders() {
        if (preferences.value(MIGRATED).first()) return
        withContext(io) {
            vehicles.transaction {
                reminders.all(::reminder).executeAsList().forEach { old ->
                    val items = old.service?.let(Maintenance::legacy).orEmpty()
                    if (items.isEmpty() || (old.everyMonths == null && old.everyKm == null)) return@forEach
                    items.forEach { item ->
                        planQueries.upsert(old.vehicle.value, item.id, old.everyMonths?.toLong(), old.everyKm, 1L, null, null)
                    }
                    reminders.delete(old.id.value)
                }
            }
        }
        preferences.set(MIGRATED, true)
    }

    public fun vehicle(id: VehicleId): Flow<Vehicle?> = vehicles.byId(id.value, ::vehicle).asFlow().mapToOneOrNull(io)

    public fun entriesOf(id: VehicleId): Flow<List<Entry>> = entries.forVehicle(id.value, ::entry).asFlow().mapToList(io)

    public fun entry(id: EntryId): Flow<Entry?> = entries.byId(id.value, ::entry).asFlow().mapToOneOrNull(io)

    public fun remindersOf(id: VehicleId): Flow<List<Reminder>> = reminders.forVehicle(id.value, ::reminder).asFlow().mapToList(io)

    public fun reminder(id: ReminderId): Flow<Reminder?> = reminders.byId(id.value, ::reminder).asFlow().mapToOneOrNull(io)

    public suspend fun select(id: VehicleId): Unit = preferences.set(SELECTED, id.value)

    public suspend fun save(vehicle: Vehicle): VehicleId = withContext(io) { vehicles.transactionWithResult { write(vehicle) } }

    private fun write(vehicle: Vehicle): VehicleId =
        if (vehicle.id.value == NEW) {
            vehicles.insert(
                vehicle.name,
                vehicle.make,
                vehicle.model,
                vehicle.year?.toLong(),
                vehicle.plate,
                vehicle.fuel.id,
                vehicle.currency,
                flag(vehicle.work),
                vehicle.units.distance.id,
                vehicle.units.volume.id,
                vehicle.units.economy.id,
                now(),
            )
            VehicleId(vehicles.lastId().executeAsOne())
        } else {
            vehicles.update(
                vehicle.name,
                vehicle.make,
                vehicle.model,
                vehicle.year?.toLong(),
                vehicle.plate,
                vehicle.fuel.id,
                vehicle.currency,
                flag(vehicle.archived),
                flag(vehicle.work),
                vehicle.units.distance.id,
                vehicle.units.volume.id,
                vehicle.units.economy.id,
                vehicle.id.value,
            )
            vehicle.id
        }

    public suspend fun deleteVehicle(id: VehicleId): Unit =
        withContext(io) {
            vehicles.transaction {
                entries.deleteForVehicle(id.value)
                reminders.deleteForVehicle(id.value)
                planQueries.deleteForVehicle(id.value)
                vehicles.delete(id.value)
            }
        }

    public suspend fun import(rows: List<Csv.Row>): Int {
        val known = allVehicles.first().toMutableList()
        val existing = allEntries.first().map(::fingerprint).toMutableSet()
        val custom = categories.first().toMutableList()
        return withContext(io) {
            vehicles.transactionWithResult {
                var added = 0
                rows.forEach { (vehicle, entry) ->
                    val id =
                        known.firstOrNull { it.name == vehicle.name && it.plate == vehicle.plate }?.id
                            ?: write(vehicle.copy(id = VehicleId(NEW))).also { known += vehicle.copy(id = it) }
                    if (entry.kind == EntryKind.Income) markWork(id, known)
                    val imported = entry.copy(id = EntryId(NEW), vehicle = id, category = resolve(entry, custom))
                    if (existing.add(fingerprint(imported))) {
                        write(imported, reschedule = false)
                        added++
                    }
                }
                added
            }
        }
    }

    public suspend fun addCategory(kind: EntryKind, name: String): Category =
        withContext(io) { categoryQueries.transactionWithResult { insertCategory(kind, name) } }

    private fun insertCategory(kind: EntryKind, name: String): Category {
        categoryQueries.insert(kind.id, name.trim())
        return Category(categoryQueries.lastId().executeAsOne(), kind, name.trim())
    }

    public suspend fun rename(category: Category, name: String): Unit = withContext(io) { categoryQueries.rename(name.trim(), category.id) }

    public suspend fun delete(category: Category): Unit = withContext(io) { categoryQueries.delete(category.id) }

    public suspend fun deleteAll(): Unit =
        withContext(io) {
            vehicles.transaction {
                categoryQueries.deleteAll()
                planQueries.deleteAll()
                entries.deleteAll()
                reminders.deleteAll()
                vehicles.deleteAll()
            }
            preferences.set(SELECTED, 0L)
        }

    private fun resolve(entry: Entry, custom: MutableList<Category>): String? {
        val name = entry.category?.takeIf { it.startsWith(Csv.CUSTOM) }?.removePrefix(Csv.CUSTOM)?.trim() ?: return entry.category
        val found = custom.firstOrNull { it.kind == entry.kind && it.name.equals(name, ignoreCase = true) }
        return (found ?: insertCategory(entry.kind, name).also { custom += it }).key
    }

    private fun markWork(id: VehicleId, known: MutableList<Vehicle>) {
        val index = known.indexOfFirst { it.id == id }
        val vehicle = known.getOrNull(index)?.takeUnless { it.work } ?: return
        known[index] = vehicle.copy(work = true)
        write(known[index])
    }

    private fun fingerprint(entry: Entry) =
        listOf(entry.vehicle.value, entry.day.epochDay, entry.kind, entry.odometer, entry.cents, entry.volume)

    public suspend fun save(entry: Entry): EntryId = withContext(io) { entries.transactionWithResult { write(entry) } }

    private fun write(entry: Entry, reschedule: Boolean = true): EntryId {
        val before = if (reschedule) entries.byId(entry.id.value, ::entry).executeAsOneOrNull() else null
        val id =
            if (entry.id.value == NEW) {
                entries.insert(
                    entry.vehicle.value,
                    entry.kind.id,
                    entry.day.epochDay,
                    entry.odometer,
                    entry.cents,
                    entry.category,
                    entry.note,
                    entry.volume,
                    flag(entry.fullTank),
                    flag(entry.missedPrevious),
                    flag(entry.electric),
                    Item.join(entry.items),
                )
                EntryId(entries.lastId().executeAsOne())
            } else {
                entries.update(
                    entry.kind.id,
                    entry.day.epochDay,
                    entry.odometer,
                    entry.cents,
                    entry.category,
                    entry.note,
                    entry.volume,
                    flag(entry.fullTank),
                    flag(entry.missedPrevious),
                    flag(entry.electric),
                    Item.join(entry.items),
                    entry.id.value,
                )
                entry.id
            }
        if (reschedule) reschedule(entry, before)
        return id
    }

    public suspend fun delete(id: EntryId): Entry? =
        withContext(io) {
            entries.transactionWithResult {
                entries.byId(id.value, ::entry).executeAsOneOrNull().also { entries.delete(id.value) }
            }
        }

    public suspend fun restore(entry: Entry): Unit =
        withContext(io) {
            entries.restore(
                entry.id.value,
                entry.vehicle.value,
                entry.kind.id,
                entry.day.epochDay,
                entry.odometer,
                entry.cents,
                entry.category,
                entry.note,
                entry.volume,
                flag(entry.fullTank),
                flag(entry.missedPrevious),
                flag(entry.electric),
                Item.join(entry.items),
            )
        }

    public suspend fun save(reminder: Reminder): Unit =
        withContext(io) {
            if (reminder.id.value == NEW) {
                reminders.insert(
                    reminder.vehicle.value,
                    reminder.title,
                    reminder.service?.id,
                    reminder.dueDay?.epochDay,
                    reminder.dueOdometer,
                    reminder.everyMonths?.toLong(),
                    reminder.everyKm,
                    reminder.expense?.id,
                )
            } else {
                reminders.update(
                    reminder.title,
                    reminder.service?.id,
                    reminder.dueDay?.epochDay,
                    reminder.dueOdometer,
                    reminder.everyMonths?.toLong(),
                    reminder.everyKm,
                    reminder.expense?.id,
                    reminder.id.value,
                )
            }
        }

    public suspend fun delete(id: ReminderId): Unit = withContext(io) { reminders.delete(id.value) }

    private fun reschedule(saved: Entry, before: Entry?) {
        if (remindersFor(saved).isEmpty()) return
        val byAge = compareBy<Entry>({ it.day }, { it.odometer ?: 0L })
        val newest =
            entries.forVehicle(saved.vehicle.value, ::entry).executeAsList().filter { sameType(it, saved) }.maxWithOrNull(byAge) ?: saved
        val wasNewest = before != null && sameType(before, saved) && byAge.compare(before, newest) >= 0
        when {
            byAge.compare(saved, newest) >= 0 -> reschedule(saved)
            wasNewest -> listOf(saved, newest).forEach(::reschedule)
        }
    }

    private fun sameType(one: Entry, other: Entry) = one.service == other.service && one.expense == other.expense

    private fun remindersFor(done: Entry): List<Reminder> =
        done.service?.let { reminders.forService(done.vehicle.value, it.id, ::reminder).executeAsList() }
            ?: done.expense?.let { reminders.forExpense(done.vehicle.value, it.id, ::reminder).executeAsList() }.orEmpty()

    private fun reschedule(done: Entry) {
        remindersFor(done).forEach { reminder ->
            val next = Due.next(reminder, done)
            if (next.dueDay == null && next.dueOdometer == null) {
                reminders.delete(reminder.id.value)
            } else {
                reminders.reschedule(next.dueDay?.epochDay, next.dueOdometer, reminder.id.value)
            }
        }
    }

    private fun flag(value: Boolean) = if (value) 1L else 0L

    private fun plan(
        vehicle: Long,
        item: String,
        months: Long?,
        km: Long?,
        enabled: Long,
        lastDay: Long?,
        lastKm: Long?,
    ) = ItemPlan(VehicleId(vehicle), Item.of(item) ?: Item.Checkup, months?.toInt(), km, enabled != 0L, lastDay?.let(::Day), lastKm)

    private fun standardKey(pkg: Package) =
        PreferenceKey<Set<Item>?>("package.${pkg.id}", null, { it?.let(Item::join) ?: "" }, { text -> Item.parse(text) })

    private fun vehicle(
        id: Long,
        name: String,
        make: String,
        model: String,
        year: Long?,
        plate: String,
        fuel: String,
        currency: String,
        archived: Long,
        work: Long,
        distance: String,
        volume: String,
        economy: String,
    ) = Vehicle(
        VehicleId(id),
        name,
        make,
        model,
        year?.toInt(),
        plate,
        Fuel.of(fuel),
        currency,
        archived != 0L,
        work != 0L,
        Units(DistanceUnit.of(distance), VolumeUnit.of(volume), Economy.of(economy)),
    )

    private fun entry(
        id: Long,
        vehicle: Long,
        kind: String,
        day: Long,
        odometer: Long?,
        cents: Long,
        category: String?,
        note: String,
        volume: Long?,
        fullTank: Long,
        missedPrevious: Long,
        electric: Long,
        items: String,
    ) = Entry(
        EntryId(id),
        VehicleId(vehicle),
        EntryKind.of(kind),
        Day(day),
        odometer,
        cents,
        category,
        note,
        volume,
        fullTank != 0L,
        missedPrevious != 0L,
        electric != 0L,
        Item.parse(items),
    )

    private fun reminder(
        id: Long,
        vehicle: Long,
        title: String,
        service: String?,
        dueDay: Long?,
        dueOdometer: Long?,
        everyMonths: Long?,
        everyKm: Long?,
        expense: String?,
    ) = Reminder(
        ReminderId(id),
        VehicleId(vehicle),
        title,
        ServiceType.of(service),
        dueDay?.let(::Day),
        dueOdometer,
        everyMonths?.toInt(),
        everyKm,
        ExpenseType.of(expense),
    )

    public companion object {
        public const val NEW: Long = 0L
        private val SELECTED = PreferenceKey("vehicle", 0L, { it.toString() }, { it.toLongOrNull() })
        private val MIGRATED = PreferenceKey("maintenance.migrated", false, { it.toString() }, { it.toBooleanStrictOrNull() })
    }
}
