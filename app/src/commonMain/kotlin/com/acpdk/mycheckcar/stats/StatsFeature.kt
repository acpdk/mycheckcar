package com.acpdk.mycheckcar.stats

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.acpdk.mycheckcar.garage.GarageStore
import com.acpdk.mycheckcar.messages.productMessages
import dev.acpdk.core.Feature
import dev.acpdk.core.View
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.kit.DkIcons

public class StatsFeature(private val store: GarageStore) : Feature {
    override val views: List<View> = listOf(View(StatsRoute, DkIcons.Star) { label() })

    override fun NavGraphBuilder.destinations(navigator: Navigator) {
        composable<StatsRoute> {
            StatsScreen(viewModel { StatsModel(store) }, navigator)
        }
    }

    @Composable
    private fun label() = productMessages().stats
}
