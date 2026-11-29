package com.acpdk.mycheckcar.reminders

import androidx.compose.foundation.layout.Arrangement
import dev.acpdk.kit.DkTheme
import dev.acpdk.kit.DkButton
import dev.acpdk.kit.BtnKind
import com.acpdk.mycheckcar.log.EntryRoute
import com.acpdk.mycheckcar.car.Maintenance
import com.acpdk.mycheckcar.car.Item
import com.acpdk.mycheckcar.car.EntryKind
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.acpdk.mycheckcar.car.DueReminder
import com.acpdk.mycheckcar.car.Urgency
import com.acpdk.mycheckcar.garage.VehicleRoute
import com.acpdk.mycheckcar.messages.ProductMessages
import com.acpdk.mycheckcar.car.Units
import com.acpdk.mycheckcar.messages.productMessages
import com.acpdk.mycheckcar.ui.Formats
import com.acpdk.mycheckcar.ui.VehiclePicker
import com.acpdk.mycheckcar.ui.dueText
import com.acpdk.mycheckcar.ui.urgencyLabel
import dev.acpdk.core.Load
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.core.shell.LocalBrand
import dev.acpdk.core.shell.PrimaryAction
import dev.acpdk.core.shell.ViewFrame
import dev.acpdk.kit.Badge
import dev.acpdk.kit.DkIcons
import dev.acpdk.kit.DkSpace
import dev.acpdk.kit.Empty
import dev.acpdk.kit.Loading
import dev.acpdk.kit.Panel
import dev.acpdk.kit.RowItem
import dev.acpdk.kit.Tone

@Composable
internal fun RemindersScreen(model: RemindersModel, navigator: Navigator) {
    val m = productMessages()
    val state by model.state.collectAsState()
    val ready = (state as? Load.Ready)?.value
    val f = Formats(m, ready?.current?.units ?: Units.Metric)
    val primary = if (ready?.current != null) PrimaryAction(m.reminderNew, DkIcons.Plus) { navigator.open(ReminderRoute()) } else null
    ViewFrame(RemindersRoute, primary = primary) {
        when (val load = state) {
            Load.Loading -> Loading(modifier = Modifier.padding(DkSpace.s5))
            is Load.Failed -> throw load.error
            is Load.Ready -> {
                val value = load.value
                if (value.current == null) {
                    Empty(
                        m.logNoVehicleTitle,
                        m.logNoVehicleText,
                        brand = LocalBrand.current,
                        action = m.vehicleNew,
                        onAction = { navigator.open(VehicleRoute()) },
                    )
                } else {
                    LazyColumn(
                        Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(DkSpace.s4, DkSpace.s4, DkSpace.s4, LIST_BOTTOM),
                        verticalArrangement = Arrangement.spacedBy(DkSpace.s2),
                    ) {
                        item(key = "picker") { VehiclePicker(value.vehicles, value.current, model::select) }
                        item(key = "service") { ServiceCard(value, m, f, navigator) }
                        if (value.reminders.isEmpty()) {
                            item(key = "empty") { Empty(m.remindersEmptyTitle, m.remindersEmptyText, brand = LocalBrand.current) }
                        }
                        items(value.reminders, key = { it.reminder.id.value }) { due ->
                            ReminderRow(due, m, f) { navigator.open(ReminderRoute(due.reminder.id.value)) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReminderRow(due: DueReminder, m: ProductMessages, f: Formats, onOpen: () -> Unit) =
    Panel {
        val plan =
            listOfNotNull(
                due.reminder.dueDay?.let { f.date(it) },
                due.reminder.dueOdometer?.let { f.km(it) },
            ).joinToString(" · ")
        RowItem(
            due.reminder.title,
            sub = listOf(plan, dueText(due, m, f)).filter { it.isNotBlank() }.joinToString(" · "),
            trailing = {
                Badge(
                    urgencyLabel(due.urgency, m),
                    tone =
                        when (due.urgency) {
                            Urgency.Overdue -> Tone.Danger
                            Urgency.Soon -> Tone.Warn
                            Urgency.Later -> Tone.Plain
                        },
                )
            },
            onClick = onOpen,
        )
    }

private val LIST_BOTTOM = 96.dp

@Composable
private fun ServiceCard(state: RemindersState, m: ProductMessages, f: Formats, navigator: Navigator) {
    val group = state.service
    val vehicle = state.current ?: return
    Panel {
        Column(Modifier.padding(DkSpace.s4), Arrangement.spacedBy(DkSpace.s3)) {
            Text(m.serviceNext, style = MaterialTheme.typography.titleSmall, color = DkTheme.colors.textMuted)
            if (group == null) {
                Text(m.serviceNothingDue, style = MaterialTheme.typography.bodyMedium, color = DkTheme.colors.text)
            } else {
                val pkg = Maintenance.suggest(group.items.toSet(), vehicle.fuel)
                Text(
                    group.items.joinToString(", ") { m.item(it) },
                    style = MaterialTheme.typography.bodyLarge,
                    color = DkTheme.colors.text,
                )
                Text(
                    listOfNotNull(pkg?.let(m::pkg), dueText(group.daysLeft, group.kmLeft, m, f)).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (group.urgency == Urgency.Overdue) DkTheme.colors.danger else DkTheme.colors.textMuted,
                )
                DkButton(
                    m.serviceLog,
                    {
                        val items = Item.join(group.items.toSet() + pkg?.required.orEmpty())
                        navigator.open(EntryRoute(kind = EntryKind.Service.id, category = pkg?.id, items = items))
                    },
                    block = true,
                )
            }
            DkButton(m.maintenancePlan, { navigator.open(MaintenanceRoute) }, kind = BtnKind.Secondary, block = true)
        }
    }
}
