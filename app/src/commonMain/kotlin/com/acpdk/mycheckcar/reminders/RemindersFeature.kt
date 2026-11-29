package com.acpdk.mycheckcar.reminders

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.acpdk.mycheckcar.car.Alert
import com.acpdk.mycheckcar.car.Alerts
import com.acpdk.mycheckcar.car.Item
import com.acpdk.mycheckcar.car.ReminderId
import com.acpdk.mycheckcar.garage.GarageStore
import com.acpdk.mycheckcar.messages.ProductMessages
import com.acpdk.mycheckcar.messages.productMessages
import dev.acpdk.core.Feature
import dev.acpdk.core.SettingsSlot
import dev.acpdk.core.View
import dev.acpdk.core.links.Link
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.core.navigation.Route
import dev.acpdk.core.shell.LocalToast
import dev.acpdk.core.storage.PreferenceKey
import dev.acpdk.core.storage.Preferences
import dev.acpdk.kit.DkIcons
import dev.acpdk.kit.Group
import dev.acpdk.kit.switchRow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

public class RemindersFeature(
    private val store: GarageStore,
    private val preferences: Preferences,
    private val notifier: Notifier,
) : Feature {
    override val views: List<View> = listOf(View(RemindersRoute, DkIcons.Alert) { label() })

    override fun route(link: Link): Route? = RemindersRoute.takeIf { link.path == PATH }

    override suspend fun start(): Unit = store.migrateReminders()

    override fun NavGraphBuilder.destinations(navigator: Navigator) {
        composable<RemindersRoute> {
            RemindersScreen(viewModel { RemindersModel(store) }, navigator)
        }
        composable<MaintenanceRoute> { MaintenanceScreen(store, navigator) }
        composable<PackagesRoute> { PackagesScreen(store, navigator) }
        composable<ItemRoute> { entry ->
            val item = Item.of(entry.toRoute<ItemRoute>().item) ?: Item.Checkup
            ItemScreen(viewModel { ItemModel(store, item) }, item, navigator)
        }
        composable<ReminderRoute> { entry ->
            val id = entry.toRoute<ReminderRoute>().id?.let(::ReminderId)
            ReminderScreen(viewModel { ReminderModel(store, id, ::askIfNeeded) }, navigator)
        }
    }

    @Composable
    override fun Overlay() {
        val m = productMessages()
        val enabled by preferences.value(NOTIFY).collectAsState(null)
        val vehicles by store.allVehicles.collectAsState(null)
        val reminders by store.allReminders.collectAsState(null)
        val parts by store.allMaintenance.collectAsState(null)
        val notices =
            remember(enabled, vehicles, reminders, parts, m) {
                val on = enabled ?: return@remember null
                val loadedVehicles = vehicles ?: return@remember null
                val loadedReminders = (reminders ?: return@remember null) + (parts ?: return@remember null)
                if (on) Alerts.plan(loadedVehicles, loadedReminders, store.today()).map { notice(it, m) } else emptyList()
            }
        LaunchedEffect(notices) { notices?.let { notifier.schedule(m.reminders, it) } }
    }

    @Composable
    override fun Settings(slot: SettingsSlot, navigator: Navigator) {
        if (slot != SettingsSlot.Own) return
        val m = productMessages()
        val toast = LocalToast.current
        val scope = rememberCoroutineScope()
        val enabled by preferences.value(NOTIFY).collectAsState(false)
        Group(m.notifyTitle, hint = m.notifyHint) {
            switchRow(m.notifyReminders, enabled, { on ->
                scope.launch {
                    when {
                        !on -> preferences.set(NOTIFY, false)
                        notifier.allow() -> preferences.set(NOTIFY, true)
                        else -> toast.show(m.notifyBlocked, error = true)
                    }
                }
            })
        }
    }

    public suspend fun reset(): Unit = preferences.set(NOTIFY, true)

    private suspend fun askIfNeeded() {
        if (preferences.value(NOTIFY).first() && !notifier.allowed()) notifier.allow()
    }

    private fun notice(alert: Alert, m: ProductMessages) =
        Notice(
            alert.key,
            alert.day.epochDay,
            if (alert.items.isEmpty()) alert.reminder.title else alert.items.joinToString(", ") { m.item(it) },
            m.alert(alert.kind, alert.vehicle.name),
        )

    @Composable
    private fun label() = productMessages().reminders

    private companion object {
        const val PATH = "/reminders"
        val NOTIFY = PreferenceKey("notify.reminders", true, { it.toString() }, { it.toBooleanStrictOrNull() })
    }
}
