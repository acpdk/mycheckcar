package com.acpdk.mycheckcar.log

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.acpdk.mycheckcar.car.Entry
import com.acpdk.mycheckcar.car.EntryKind
import com.acpdk.mycheckcar.car.Fuel
import com.acpdk.mycheckcar.car.Urgency
import com.acpdk.mycheckcar.car.Vehicle
import com.acpdk.mycheckcar.car.VehicleId
import com.acpdk.mycheckcar.garage.VehicleRoute
import com.acpdk.mycheckcar.messages.ProductMessages
import com.acpdk.mycheckcar.messages.productMessages
import com.acpdk.mycheckcar.reminders.RemindersRoute
import com.acpdk.mycheckcar.ui.Formats
import com.acpdk.mycheckcar.ui.VehiclePicker
import com.acpdk.mycheckcar.ui.dueText
import dev.acpdk.core.Load
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.core.shell.LocalBrand
import dev.acpdk.core.shell.PrimaryAction
import dev.acpdk.core.shell.ViewFrame
import dev.acpdk.kit.Banner
import dev.acpdk.kit.DkIcons
import dev.acpdk.kit.DkSpace
import dev.acpdk.kit.Empty
import dev.acpdk.kit.Loading
import dev.acpdk.kit.MenuItem
import dev.acpdk.kit.MenuSheet
import dev.acpdk.kit.Panel
import dev.acpdk.kit.RowItem
import dev.acpdk.kit.Tone

@Composable
internal fun LogScreen(model: LogModel, navigator: Navigator) {
    val m = productMessages()
    val f = Formats(m)
    val state by model.state.collectAsState()
    var choosing by remember { mutableStateOf(false) }
    val ready = (state as? Load.Ready)?.value
    val primary = if (ready?.current != null) PrimaryAction(m.entryNew, DkIcons.Plus) { choosing = true } else null
    ViewFrame(LogRoute, primary = primary) {
        when (val load = state) {
            Load.Loading -> Loading(modifier = Modifier.padding(DkSpace.s5))
            is Load.Failed -> throw load.error
            is Load.Ready -> {
                val log = load.value
                val vehicle = log.current
                when {
                    vehicle == null ->
                        Empty(
                            m.logNoVehicleTitle,
                            m.logNoVehicleText,
                            brand = LocalBrand.current,
                            action = m.vehicleNew,
                            onAction = { navigator.open(VehicleRoute()) },
                        )
                    else -> LogList(log, vehicle, m, f.with(vehicle.units), model::select, navigator)
                }
            }
        }
    }
    if (choosing) {
        val fuel = ready?.current?.fuel
        val refuel = MenuItem(m.entryRefuel, DkIcons.Plus) { navigator.open(EntryRoute(kind = EntryKind.Refuel.id)) }
        val charge = MenuItem(m.entryCharge, DkIcons.Plus) { navigator.open(EntryRoute(kind = EntryKind.Refuel.id, electric = true)) }
        MenuSheet(
            when (fuel) {
                Fuel.Electric -> listOf(charge)
                Fuel.PlugInHybrid -> listOf(refuel, charge)
                else -> listOf(refuel)
            } +
                listOf(
                    MenuItem(m.entryService, DkIcons.Gear) { navigator.open(EntryRoute(kind = EntryKind.Service.id)) },
                    MenuItem(m.entryExpense, DkIcons.Archive) { navigator.open(EntryRoute(kind = EntryKind.Expense.id)) },
                ) +
                listOfNotNull(
                    MenuItem(m.entryIncome, DkIcons.Star) { navigator.open(EntryRoute(kind = EntryKind.Income.id)) }
                        .takeIf { ready?.current?.work == true },
                ),
        ) { choosing = false }
    }
}

@Composable
private fun LogList(
    log: LogState,
    vehicle: Vehicle,
    m: ProductMessages,
    f: Formats,
    onSelect: (VehicleId) -> Unit,
    navigator: Navigator,
) = LazyColumn(
    Modifier.fillMaxSize(),
    contentPadding = PaddingValues(DkSpace.s4, DkSpace.s4, DkSpace.s4, LIST_BOTTOM),
    verticalArrangement = Arrangement.spacedBy(DkSpace.s2),
) {
    item(key = "picker") { VehiclePicker(log.vehicles, vehicle, onSelect, Modifier.padding(bottom = DkSpace.s2)) }
    log.service?.let { group ->
        item(key = "service") {
            Banner(
                m.serviceDue(group.items.joinToString(", ") { m.item(it) }, dueText(group.daysLeft, group.kmLeft, m, f)),
                tone = if (group.urgency == Urgency.Overdue) Tone.Danger else Tone.Warn,
                action = m.reminderOpen,
                onAction = { navigator.open(RemindersRoute) },
            )
        }
    }
    items(log.due, key = { "due-${it.reminder.id.value}" }) { due ->
        Banner(
            "${due.reminder.title}: ${dueText(due, m, f)}",
            tone = if (due.urgency == Urgency.Overdue) Tone.Danger else Tone.Warn,
            action = m.reminderOpen,
            onAction = { navigator.open(RemindersRoute) },
        )
    }
    if (log.entries.isEmpty()) {
        item(key = "empty") { Empty(m.logEmptyTitle, m.logEmptyText, brand = LocalBrand.current) }
    }
    items(log.entries, key = { it.id.value }) { entry ->
        Panel {
            RowItem(
                title(entry, m, log.names),
                sub = details(entry, f),
                meta = (if (entry.kind == EntryKind.Income) "+" else "") + f.money(entry.cents, vehicle.currency),
                onClick = { navigator.open(EntryRoute(id = entry.id.value)) },
            )
        }
    }
}

internal fun title(entry: Entry, m: ProductMessages, names: Map<String, String> = emptyMap()): String =
    entry.category?.let(names::get) ?: when (entry.kind) {
        EntryKind.Refuel -> if (entry.electric) m.entryCharge else m.entryRefuel
        EntryKind.Service -> entry.service?.let(m::service) ?: m.entryService
        EntryKind.Expense -> entry.expense?.let(m::expense) ?: m.entryExpense
        EntryKind.Income -> entry.income?.let(m::income) ?: m.entryIncome
    }

private fun details(entry: Entry, f: Formats): String =
    listOfNotNull(
        f.date(entry.day),
        entry.odometer?.let(f::km),
        entry.volume?.let { f.volume(it, entry.electric) },
        entry.note.takeIf { it.isNotBlank() },
    ).joinToString(" · ")

private val LIST_BOTTOM = 96.dp
