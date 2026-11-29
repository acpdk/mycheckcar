package com.acpdk.mycheckcar.log

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.acpdk.mycheckcar.car.EntryId
import com.acpdk.mycheckcar.car.EntryKind
import com.acpdk.mycheckcar.car.Item
import com.acpdk.mycheckcar.garage.GarageStore
import com.acpdk.mycheckcar.messages.productMessages
import com.acpdk.mycheckcar.ui.decimalFor
import dev.acpdk.core.Feature
import dev.acpdk.core.SettingsSlot
import dev.acpdk.core.View
import dev.acpdk.core.links.Link
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.core.navigation.Route
import dev.acpdk.kit.DkIcons
import dev.acpdk.kit.Group
import dev.acpdk.kit.linkRow

public class LogFeature(private val store: GarageStore) : Feature {
    override val views: List<View> = listOf(View(LogRoute, DkIcons.Archive) { label() })

    override fun route(link: Link): Route? =
        if (link.path == QuickAdd.PATH) {
            EntryRoute(kind = link.query["kind"] ?: EntryKind.Refuel.id, electric = link.query["electric"] == "true")
        } else {
            null
        }

    override fun NavGraphBuilder.destinations(navigator: Navigator) {
        composable<LogRoute> {
            LogScreen(viewModel { LogModel(store) }, navigator)
        }
        composable<CategoriesRoute> { CategoriesScreen(store, navigator) }
        composable<EntryRoute> { entry ->
            val route = entry.toRoute<EntryRoute>()
            val decimal = decimalFor(productMessages())
            EntryScreen(
                viewModel {
                    EntryModel(
                        store,
                        route.id?.let(::EntryId),
                        EntryKind.of(route.kind ?: EntryKind.Refuel.id),
                        decimal,
                        route.electric,
                        route.category,
                        route.items?.let(Item::parse),
                    )
                },
                store::restore,
                navigator,
            )
        }
    }

    @Composable
    override fun Settings(slot: SettingsSlot, navigator: Navigator) {
        if (slot != SettingsSlot.Data) return
        val m = productMessages()
        Group(hint = m.categoriesHint) {
            linkRow(m.categories, icon = DkIcons.Folder) { navigator.open(CategoriesRoute) }
        }
    }

    @Composable
    private fun label() = productMessages().log
}
