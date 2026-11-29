package com.acpdk.mycheckcar.reminders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.acpdk.mycheckcar.car.Day
import com.acpdk.mycheckcar.car.Numbers
import com.acpdk.mycheckcar.car.Reminder
import com.acpdk.mycheckcar.car.ReminderId
import com.acpdk.mycheckcar.car.ServiceType
import com.acpdk.mycheckcar.car.VehicleId
import com.acpdk.mycheckcar.garage.GarageStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal enum class ReminderProblem { Title, Date, Odometer, EveryMonths, EveryKm, Due }

internal data class ReminderForm(
    val id: ReminderId?,
    val vehicle: VehicleId? = null,
    val title: String = "",
    val service: ServiceType? = null,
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
            current.value =
                ReminderForm(
                    id = existing?.id,
                    vehicle = vehicle,
                    title = existing?.title.orEmpty(),
                    service = existing?.service,
                    dueDate = existing?.dueDay?.iso().orEmpty(),
                    dueOdometer = existing?.dueOdometer?.toString().orEmpty(),
                    everyMonths = existing?.everyMonths?.toString().orEmpty(),
                    everyKm = existing?.everyKm?.toString().orEmpty(),
                    loading = false,
                )
        }
    }

    fun edit(change: (ReminderForm) -> ReminderForm) = current.update { change(it).copy(problems = emptySet()) }

    fun pick(service: ServiceType?, title: String) =
        edit { form -> form.copy(service = service, title = if (form.title.isBlank() && service != null) title else form.title) }

    fun save(then: () -> Unit) {
        val form = current.value
        val vehicle = form.vehicle
        if (form.loading || form.saving || vehicle == null) return
        val day = optional(form.dueDate) { Day.parse(it) }
        val odometer = optional(form.dueOdometer, Numbers::whole)
        val months = optional(form.everyMonths) { text -> text.trim().toIntOrNull()?.takeIf { it in 1..MAX_MONTHS } }
        val km = optional(form.everyKm) { text -> Numbers.whole(text)?.takeIf { it > 0 } }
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

    private fun <T : Any> optional(text: String, parse: (String) -> T?): Any? =
        if (text.isBlank()) null else parse(text) ?: Invalid

    private data object Invalid

    private companion object {
        const val MAX_MONTHS = 240
    }
}
