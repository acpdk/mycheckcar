package com.acpdk.mycheckcar.reminders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.acpdk.mycheckcar.car.Day
import com.acpdk.mycheckcar.car.DistanceUnit
import com.acpdk.mycheckcar.car.ExpenseType
import com.acpdk.mycheckcar.car.Interval
import com.acpdk.mycheckcar.car.Numbers
import com.acpdk.mycheckcar.car.Reminder
import com.acpdk.mycheckcar.car.ReminderId
import com.acpdk.mycheckcar.car.ServiceType
import com.acpdk.mycheckcar.car.Stats
import com.acpdk.mycheckcar.car.Templates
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

internal enum class ReminderProblem { Title, Date, Odometer, EveryMonths, EveryKm, Due }

internal data class ReminderForm(
    val id: ReminderId?,
    val vehicle: VehicleId? = null,
    val title: String = "",
    val service: ServiceType? = null,
    val expense: ExpenseType? = null,
    val units: Units = Units.Metric,
    val autoTitle: String = "",
    val dueDate: String = "",
    val dueOdometer: String = "",
    val everyMonths: String = "",
    val everyKm: String = "",
    val loading: Boolean = true,
    val problems: Set<ReminderProblem> = emptySet(),
    val saving: Boolean = false,
)

internal class ReminderModel(
    private val store: GarageStore,
    id: ReminderId?,
    private val dated: suspend () -> Unit = {},
) : ViewModel() {
    private val current = MutableStateFlow(ReminderForm(id))
    val state: StateFlow<ReminderForm> = current.asStateFlow()

    init {
        viewModelScope.launch {
            val existing = id?.let { store.reminder(it).first() }
            val vehicle = existing?.vehicle ?: store.current.first()?.id
            val units = vehicle?.let { store.vehicle(it).first()?.units } ?: Units.Metric
            fun shown(km: Long?) = km?.let { units.distance(it).roundToLong().toString() }.orEmpty()
            current.value =
                ReminderForm(
                    id = existing?.id,
                    vehicle = vehicle,
                    units = units,
                    title = existing?.title.orEmpty(),
                    service = existing?.service,
                    expense = existing?.expense,
                    dueDate = existing?.dueDay?.iso().orEmpty(),
                    dueOdometer = shown(existing?.dueOdometer),
                    everyMonths = existing?.everyMonths?.toString().orEmpty(),
                    everyKm = shown(existing?.everyKm),
                    loading = false,
                )
        }
    }

    fun edit(change: (ReminderForm) -> ReminderForm) = current.update { change(it).copy(problems = emptySet()) }

    fun pick(service: ServiceType?, expense: ExpenseType?, title: String) {
        viewModelScope.launch {
            val form = current.value
            val interval = service?.let(Templates.services::get) ?: expense?.let(Templates.expenses::get) ?: Interval(null, null)
            val history = form.vehicle?.let { store.entriesOf(it).first() }.orEmpty()
            val last = history.filter { it.service == service && it.expense == expense }.maxByOrNull { it.day }
            val from = last?.day ?: store.today()
            val odometer = last?.odometer ?: Stats.odometer(history)
            edit {
                it.copy(
                    service = service,
                    expense = expense,
                    title = if (it.title.isBlank() || it.title == it.autoTitle) title else it.title,
                    autoTitle = title,
                    everyMonths = it.everyMonths.ifBlank { interval.months?.toString().orEmpty() },
                    everyKm = it.everyKm.ifBlank { interval.km?.let { km -> round(it.units, km).toString() }.orEmpty() },
                    dueDate = it.dueDate.ifBlank { interval.months?.let { months -> from.plusMonths(months).iso() }.orEmpty() },
                    dueOdometer = it.dueOdometer.ifBlank { next(it.units, odometer, interval.km) },
                )
            }
        }
    }

    fun save(then: () -> Unit) {
        val form = current.value
        val vehicle = form.vehicle
        if (form.loading || form.saving || vehicle == null) return
        val day = optional(form.dueDate) { Day.parse(it) }
        val odometer = optional(form.dueOdometer) { text -> distance(form.units, text) }
        val months = optional(form.everyMonths) { text -> text.trim().toIntOrNull()?.takeIf { it in 1..MAX_MONTHS } }
        val km = optional(form.everyKm) { text -> distance(form.units, text)?.takeIf { it > 0 } }
        val problems =
            buildSet {
                if (form.title.isBlank()) add(ReminderProblem.Title)
                if (day == Invalid) add(ReminderProblem.Date)
                if (odometer == Invalid) add(ReminderProblem.Odometer)
                if (months == Invalid) add(ReminderProblem.EveryMonths)
                if (km == Invalid) add(ReminderProblem.EveryKm)
                if (day == null && odometer == null) add(ReminderProblem.Due)
            }
        if (problems.isNotEmpty()) {
            current.update { it.copy(problems = problems) }
            return
        }
        current.update { it.copy(saving = true) }
        val reminder =
            Reminder(
                id = form.id ?: ReminderId(GarageStore.NEW),
                vehicle = vehicle,
                title = form.title.trim(),
                service = form.service,
                expense = form.expense,
                dueDay = day as? Day,
                dueOdometer = odometer as? Long,
                everyMonths = months as? Int,
                everyKm = km as? Long,
            )
        viewModelScope.launch {
            store.save(reminder)
            if (reminder.dueDay != null) runCatching { dated() }
            then()
        }
    }

    fun delete(then: () -> Unit) {
        val id = current.value.id ?: return then()
        viewModelScope.launch {
            store.delete(id)
            then()
        }
    }

    private fun distance(units: Units, text: String): Long? = Numbers.whole(text)?.let { units.toKm(it.toDouble()) }

    private fun next(units: Units, odometer: Long?, every: Long?): String =
        if (odometer == null || every == null) "" else (units.distance(odometer).roundToLong() + round(units, every)).toString()

    private fun round(units: Units, km: Long): Long {
        val shown = units.distance(km).roundToLong()
        return if (units.distance == DistanceUnit.Km) shown else ((shown + STEP / 2) / STEP * STEP)
    }

    private fun <T : Any> optional(text: String, parse: (String) -> T?): Any? =
        if (text.isBlank()) null else parse(text) ?: Invalid

    private data object Invalid

    private companion object {
        const val MAX_MONTHS = 240
        const val STEP = 500L
    }
}
