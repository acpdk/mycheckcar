package com.acpdk.mycheckcar.log

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.acpdk.mycheckcar.car.Day
import com.acpdk.mycheckcar.car.Entry
import com.acpdk.mycheckcar.car.EntryId
import com.acpdk.mycheckcar.car.EntryKind
import com.acpdk.mycheckcar.car.ExpenseType
import com.acpdk.mycheckcar.car.Fuel
import com.acpdk.mycheckcar.car.IncomeType
import com.acpdk.mycheckcar.car.Item
import com.acpdk.mycheckcar.car.Maintenance
import com.acpdk.mycheckcar.car.Numbers
import com.acpdk.mycheckcar.car.Package
import com.acpdk.mycheckcar.car.ServiceType
import com.acpdk.mycheckcar.car.Stats
import com.acpdk.mycheckcar.car.Units
import com.acpdk.mycheckcar.car.VehicleId
import com.acpdk.mycheckcar.garage.GarageStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToLong

internal enum class EntryProblem { Date, Odometer, Amount, Volume }

internal data class EntryForm(
    val id: EntryId?,
    val vehicle: VehicleId?,
    val fuel: Fuel = Fuel.Petrol,
    val units: Units = Units.Metric,
    val electric: Boolean = false,
    val currency: String = "EUR",
    val kind: EntryKind = EntryKind.Refuel,
    val date: String = "",
    val odometer: String = "",
    val lastOdometer: Long? = null,
    val amount: String = "",
    val volume: String = "",
    val fullTank: Boolean = true,
    val missedPrevious: Boolean = false,
    val service: ServiceType = ServiceType.OilChange,
    val expense: ExpenseType = ExpenseType.Insurance,
    val income: IncomeType = IncomeType.Rides,
    val custom: String? = null,
    val pkg: Package? = null,
    val items: Set<Item> = emptySet(),
    val note: String = "",
    val loading: Boolean = true,
    val problems: Set<EntryProblem> = emptySet(),
    val saving: Boolean = false,
)

internal class EntryModel(
    private val store: GarageStore,
    id: EntryId?,
    kind: EntryKind,
    private val decimal: Char,
    electric: Boolean = false,
    private val category: String? = null,
    private val preset: Set<Item>? = null,
) : ViewModel() {
    private val current = MutableStateFlow(EntryForm(id, null, kind = kind))
    val state: StateFlow<EntryForm> = current.asStateFlow()

    init {
        viewModelScope.launch {
            val existing = id?.let { store.entry(it).first() }
            val vehicle = existing?.let { store.vehicle(it.vehicle).first() } ?: store.current.first()
            val history = vehicle?.let { store.entriesOf(it.id).first() }.orEmpty().filter { it.id != existing?.id }
            val units = vehicle?.units ?: Units.Metric
            val charged =
                when (vehicle?.fuel) {
                    Fuel.Electric -> true
                    Fuel.PlugInHybrid -> existing?.electric ?: electric
                    else -> false
                }
            current.value =
                EntryForm(
                    id = existing?.id,
                    vehicle = vehicle?.id,
                    fuel = vehicle?.fuel ?: Fuel.Petrol,
                    units = units,
                    electric = charged,
                    currency = vehicle?.currency ?: "EUR",
                    kind = existing?.kind ?: kind,
                    date = (existing?.day ?: store.today()).iso(),
                    odometer = existing?.odometer?.let { units.distance(it).roundToLong().toString() }.orEmpty(),
                    lastOdometer = Stats.odometer(history),
                    amount = existing?.let { input(it.cents, 2) }.orEmpty(),
                    volume = existing?.volume?.let { input((units.volume(it, charged) * THOUSAND).roundToLong(), VOLUME_PLACES) }.orEmpty(),
                    fullTank = existing?.fullTank ?: true,
                    missedPrevious = existing?.missedPrevious ?: false,
                    service = existing?.service ?: ServiceType.OilChange,
                    expense = existing?.expense ?: ExpenseType.Insurance,
                    income = existing?.income ?: IncomeType.Rides,
                    custom = existing?.category?.takeIf { existing.custom != null },
                    pkg = Package.of(existing?.category ?: category),
                    items = existing?.let(Maintenance::itemsOf).orEmpty(),
                    note = existing?.note.orEmpty(),
                    loading = false,
                )
            if (existing == null && kind == EntryKind.Service) {
                val fuel = vehicle?.fuel ?: Fuel.Petrol
                val pkg = Package.of(category) ?: if (fuel.electric) Package.Electric else Package.OilChange
                val items = preset ?: pkg.defaults(fuel, store.standard(pkg).first())
                current.update { it.copy(pkg = pkg, service = pkg.service, items = items) }
            }
        }
    }

    val categories = store.categories

    fun choose(key: String) {
        viewModelScope.launch {
            val form = current.value
            val pkg = Package.of(key)
            val service = ServiceType.of(key)
            val items =
                when {
                    pkg != null -> pkg.defaults(form.fuel, store.standard(pkg).first())
                    service != null -> Maintenance.legacy(service)
                    else -> form.items
                }
            edit { it.copy(pkg = pkg, service = pkg?.service ?: service ?: it.service, custom = null, items = items) }
        }
    }

    fun toggle(item: Item, on: Boolean) = edit { it.copy(items = if (on) it.items + item else it.items - item) }

    fun saveStandard() {
        val form = current.value
        val pkg = form.pkg ?: return
        viewModelScope.launch { store.saveStandard(pkg, form.items.filterTo(linkedSetOf()) { it !in pkg.required }) }
    }

    fun addCategory(name: String) {
        viewModelScope.launch {
            val category = store.addCategory(current.value.kind, name)
            edit { it.copy(custom = category.key) }
        }
    }

    fun edit(change: (EntryForm) -> EntryForm) = current.update { change(it).copy(problems = emptySet()) }

    fun save(then: () -> Unit) {
        val form = current.value
        val vehicle = form.vehicle
        if (form.loading || form.saving || vehicle == null) return
        val day = Day.parse(form.date)
        val odometer = form.odometer.takeIf { it.isNotBlank() }?.let(Numbers::whole)?.let { form.units.toKm(it.toDouble()) }
        val cents = Numbers.parse(form.amount, 2)
        val typed = if (form.kind == EntryKind.Refuel) Numbers.parse(form.volume, VOLUME_PLACES) else null
        val volume = typed?.let { form.units.toStored(it, form.electric) }
        val problems = problems(form, day, odometer, cents, volume)
        if (problems.isNotEmpty() || day == null || cents == null) {
            current.update { it.copy(problems = problems) }
            return
        }
        current.update { it.copy(saving = true) }
        val entry = entry(form, vehicle, day, odometer, cents, volume)
        viewModelScope.launch {
            store.save(entry)
            then()
        }
    }

    fun delete(then: (Entry?) -> Unit) {
        val id = current.value.id ?: return then(null)
        viewModelScope.launch { then(store.delete(id)) }
    }

    private fun problems(form: EntryForm, day: Day?, odometer: Long?, cents: Long?, volume: Long?): Set<EntryProblem> =
        buildSet {
            if (day == null) add(EntryProblem.Date)
            if (form.odometer.isNotBlank() && odometer == null) add(EntryProblem.Odometer)
            if (form.kind == EntryKind.Refuel && odometer == null) add(EntryProblem.Odometer)
            if (cents == null) add(EntryProblem.Amount)
            if (form.kind == EntryKind.Refuel && (volume == null || volume == 0L)) add(EntryProblem.Volume)
        }

    private fun entry(form: EntryForm, vehicle: VehicleId, day: Day, odometer: Long?, cents: Long, volume: Long?) =
        Entry(
            id = form.id ?: EntryId(GarageStore.NEW),
            vehicle = vehicle,
            kind = form.kind,
            day = day,
            odometer = odometer,
            cents = cents,
            category =
                when (form.kind) {
                    EntryKind.Refuel -> null
                    EntryKind.Service -> form.custom ?: form.pkg?.id ?: form.service.id
                    EntryKind.Expense -> form.custom ?: form.expense.id
                    EntryKind.Income -> form.income.id
                },
            note = form.note.trim(),
            volume = volume,
            fullTank = form.kind != EntryKind.Refuel || form.fullTank,
            missedPrevious = form.kind == EntryKind.Refuel && form.missedPrevious,
            electric = form.kind == EntryKind.Refuel && form.electric,
            items = if (form.kind == EntryKind.Service) form.items else emptySet(),
        )

    private fun input(value: Long, places: Int) = Numbers.fixed(value, places, decimal).filter { it.isDigit() || it == decimal }

    private companion object {
        const val VOLUME_PLACES = 3
        const val THOUSAND = 1_000.0
    }
}
