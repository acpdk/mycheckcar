package com.acpdk.mycheckcar.reminders

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.acpdk.mycheckcar.car.Day
import com.acpdk.mycheckcar.car.Fuel
import com.acpdk.mycheckcar.car.Item
import com.acpdk.mycheckcar.car.ItemPlan
import com.acpdk.mycheckcar.car.ItemStatus
import com.acpdk.mycheckcar.car.Numbers
import com.acpdk.mycheckcar.car.Package
import com.acpdk.mycheckcar.car.Units
import com.acpdk.mycheckcar.car.Vehicle
import com.acpdk.mycheckcar.garage.GarageStore
import com.acpdk.mycheckcar.messages.ProductMessages
import com.acpdk.mycheckcar.messages.productMessages
import com.acpdk.mycheckcar.ui.Formats
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.core.navigation.Route
import dev.acpdk.kit.BtnKind
import dev.acpdk.kit.DkButton
import dev.acpdk.kit.Field
import dev.acpdk.kit.Group
import dev.acpdk.kit.Loading
import dev.acpdk.kit.Page
import dev.acpdk.kit.infoRow
import dev.acpdk.kit.linkRow
import dev.acpdk.kit.switchRow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlin.math.roundToLong

@Serializable
internal data object MaintenanceRoute : Route

@Serializable
internal data class ItemRoute(val item: String) : Route

@Serializable
internal data object PackagesRoute : Route

@Composable
internal fun MaintenanceScreen(store: GarageStore, navigator: Navigator) {
    val m = productMessages()
    val vehicle by store.current.collectAsState(null)
    val parts by store.currentMaintenance.collectAsState(emptyList())
    val f = Formats(m, vehicle?.units ?: Units.Metric)
    Page(m.maintenancePlan, navigator::back) {
        val (off, on) = parts.partition { !it.plan.enabled }
        val (known, unknown) = on.partition { it.lastDay != null || it.lastKm != null }
        val sections =
            listOf(
                m.maintenanceScheduled to known.sortedBy { it.dueDay?.epochDay ?: Long.MAX_VALUE },
                m.maintenanceUnknown to unknown,
                m.maintenanceOff to off,
            )
        sections
            .filter { it.second.isNotEmpty() }
            .forEach { (title, list) ->
                Group(title, hint = if (title == m.maintenanceUnknown) m.maintenanceUnknownHint else null) {
                    list.forEach { status ->
                        linkRow(m.item(status.item), small = summary(status, m, f)) { navigator.open(ItemRoute(status.item.id)) }
                    }
                }
            }
        Group { linkRow(m.packages, small = m.packagesHint) { navigator.open(PackagesRoute) } }
    }
}

internal fun every(plan: ItemPlan, m: ProductMessages, f: Formats): String =
    listOfNotNull(plan.months?.let(m::everyMonths), plan.km?.let { f.km(it) }).joinToString(" · ").ifEmpty { m.maintenanceNoInterval }

private fun summary(status: ItemStatus, m: ProductMessages, f: Formats): String {
    val next = listOfNotNull(status.dueDay?.let(f::date), status.dueKm?.let(f::km)).joinToString(" · ")
    return listOfNotNull(every(status.plan, m, f), next.takeIf { it.isNotEmpty() }?.let(m::maintenanceNext)).joinToString(" — ")
}

internal data class ItemForm(
    val status: ItemStatus? = null,
    val units: Units = Units.Metric,
    val months: String = "",
    val distance: String = "",
    val lastDate: String = "",
    val lastOdometer: String = "",
    val enabled: Boolean = true,
    val invalid: Boolean = false,
)

internal class ItemModel(private val store: GarageStore, private val item: Item) : ViewModel() {
    private val current = MutableStateFlow(ItemForm())
    val state: StateFlow<ItemForm> = current.asStateFlow()

    init {
        viewModelScope.launch {
            val vehicle = store.current.first() ?: return@launch
            val status = store.currentMaintenance.first().firstOrNull { it.item == item } ?: return@launch
            fun shown(km: Long?) = km?.let { vehicle.units.distance(it).roundToLong().toString() }.orEmpty()
            current.value =
                ItemForm(
                    status,
                    vehicle.units,
                    status.plan.months?.toString().orEmpty(),
                    shown(status.plan.km),
                    status.plan.lastDay?.iso().orEmpty(),
                    shown(status.plan.lastKm),
                    status.plan.enabled,
                )
        }
    }

    fun edit(change: (ItemForm) -> ItemForm) = current.update { change(it).copy(invalid = false) }

    fun save(then: () -> Unit) {
        val form = current.value
        val status = form.status ?: return
        val plan = parse(form, status.plan)
        if (plan == null) {
            current.update { it.copy(invalid = true) }
            return
        }
        viewModelScope.launch {
            store.save(plan)
            then()
        }
    }

    private fun parse(form: ItemForm, base: ItemPlan): ItemPlan? {
        fun distance(text: String): Long? = Numbers.whole(text)?.let { form.units.toKm(it.toDouble()) }
        val months = optional(form.months) { it.toIntOrNull()?.takeIf { months -> months in 1..MAX_MONTHS } }
        val km = optional(form.distance, ::distance)
        val lastDay = optional(form.lastDate, Day::parse)
        val lastKm = optional(form.lastOdometer, ::distance)
        val values = listOf(months, km, lastDay, lastKm)
        if (values.any { it == Invalid }) return null
        return base.copy(
            months = months as? Int,
            km = km as? Long,
            enabled = form.enabled,
            lastDay = lastDay as? Day,
            lastKm = lastKm as? Long,
        )
    }

    private fun <T : Any> optional(text: String, parse: (String) -> T?): Any? = text.trim().ifEmpty { null }?.let { parse(it) ?: Invalid }

    private object Invalid

    fun reset(then: () -> Unit) {
        val status = current.value.status ?: return
        viewModelScope.launch {
            store.reset(status.plan.vehicle, status.item)
            then()
        }
    }

    private companion object {
        const val MAX_MONTHS = 240
    }
}

@Composable
internal fun ItemScreen(model: ItemModel, item: Item, navigator: Navigator) {
    val m = productMessages()
    val form by model.state.collectAsState()
    val unit = form.units.distance.label
    val number = KeyboardOptions(keyboardType = KeyboardType.Number)
    Page(m.item(item), navigator::back) {
        if (form.status == null) {
            Loading()
            return@Page
        }
        Group(hint = m.maintenanceItemHint) {
            switchRow(m.maintenanceRemind, form.enabled, { on -> model.edit { it.copy(enabled = on) } })
        }
        Field(m.reminderEveryMonths, form.months, { value -> model.edit { it.copy(months = value) } }, keyboardOptions = number)
        Field(m.reminderEveryDistance(unit), form.distance, { value -> model.edit { it.copy(distance = value) } }, keyboardOptions = number)
        Field(
            m.maintenanceLastDate,
            form.lastDate,
            { value -> model.edit { it.copy(lastDate = value) } },
            hint = m.maintenanceLastHint,
            error = if (form.invalid) m.reminderNumberInvalid else null,
        )
        Field(
            m.reminderOdometer(unit),
            form.lastOdometer,
            { value -> model.edit { it.copy(lastOdometer = value) } },
            keyboardOptions = number,
        )
        DkButton(m.save, { model.save(navigator::back) }, block = true)
        DkButton(m.maintenanceReset, { model.reset(navigator::back) }, kind = BtnKind.Secondary, block = true)
    }
}

@Composable
internal fun PackagesScreen(store: GarageStore, navigator: Navigator) {
    val m = productMessages()
    val scope = rememberCoroutineScope()
    val vehicle: Vehicle? by store.current.collectAsState(null)
    Page(m.packages, navigator::back) {
        Group(hint = m.packagesHint) { infoRow(m.packagesIntro) }
        Package.entries.filter { it.optional.isNotEmpty() }.forEach { pkg ->
            val standard by store.standard(pkg).collectAsState(null)
            val fuel = vehicle?.fuel ?: Fuel.Petrol
            val chosen = pkg.defaults(fuel, standard)
            Group(m.pkg(pkg)) {
                pkg.required.forEach { infoRow(m.item(it), small = m.serviceAlways) }
                pkg.optional(fuel).forEach { (item, _) ->
                    switchRow(m.item(item), item in chosen, { on ->
                        val next = (chosen - pkg.required).let { if (on) it + item else it - item }
                        scope.launch { store.saveStandard(pkg, next) }
                    })
                }
            }
        }
    }
}
