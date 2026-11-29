package com.acpdk.mycheckcar.garage

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.acpdk.mycheckcar.car.VehicleId
import com.acpdk.mycheckcar.messages.productMessages
import dev.acpdk.core.Feature
import dev.acpdk.core.View
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.kit.DkIcons

public class GarageFeature(private val store: GarageStore) : Feature {
    override val views: List<View> = listOf(View(VehiclesRoute, DkIcons.Key) { label() })

    override fun NavGraphBuilder.destinations(navigator: Navigator) {
        composable<VehiclesRoute> {
            VehiclesScreen(viewModel { VehiclesModel(store) }, navigator)
        }
        composable<VehicleRoute> { entry ->
            val id = entry.toRoute<VehicleRoute>().id?.let(::VehicleId)
            VehicleScreen(viewModel { VehicleModel(store, id) }, navigator)
        }
    }

    @Composable
    private fun label() = productMessages().vehicles
}
