package com.acpdk.mycheckcar.reminders

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.acpdk.mycheckcar.car.ReminderId
import com.acpdk.mycheckcar.garage.GarageStore
import com.acpdk.mycheckcar.messages.productMessages
import dev.acpdk.core.Feature
import dev.acpdk.core.View
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.kit.DkIcons

public class RemindersFeature(private val store: GarageStore) : Feature {
    override val views: List<View> = listOf(View(RemindersRoute, DkIcons.Alert) { label() })

    override fun NavGraphBuilder.destinations(navigator: Navigator) {
        composable<RemindersRoute> {
            RemindersScreen(viewModel { RemindersModel(store) }, navigator)
        }
        composable<ReminderRoute> { entry ->
            val id = entry.toRoute<ReminderRoute>().id?.let(::ReminderId)
            ReminderScreen(viewModel { ReminderModel(store, id) }, navigator)
        }
    }

    @Composable
    private fun label() = productMessages().reminders
}
