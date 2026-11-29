package com.acpdk.mycheckcar.community

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.acpdk.mycheckcar.garage.GarageStore
import com.acpdk.mycheckcar.messages.productMessages
import dev.acpdk.core.Feature
import dev.acpdk.core.SettingsSlot
import dev.acpdk.core.View
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.core.navigation.Route
import dev.acpdk.kit.DkIcons
import dev.acpdk.kit.Group
import dev.acpdk.kit.linkRow
import dev.acpdk.kit.switchRow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
internal data object ConsentRoute : Route

@Serializable
internal data object SharedDataRoute : Route

public class CommunityFeature(
    private val community: Community,
    private val store: GarageStore,
    private val privacy: String,
    private val contact: String,
) : Feature {
    override val views: List<View> = emptyList()

    override fun NavGraphBuilder.destinations(navigator: Navigator) {
        composable<ConsentRoute> { ConsentScreen(community, store, navigator) }
        composable<SharedDataRoute> { SharedDataScreen(community, privacy, contact, navigator) }
    }

    @OptIn(FlowPreview::class)
    override suspend fun start() {
        combine(community.enabled, store.allVehicles, store.allEntries) { on, _, _ -> on }
            .debounce(SETTLE)
            .collectLatest {
                val problem = runCatching { community.sync() }.exceptionOrNull()
                if (problem is CancellationException) throw problem
            }
    }

    @Composable
    override fun Settings(slot: SettingsSlot, navigator: Navigator) {
        if (slot != SettingsSlot.Own) return
        val m = productMessages()
        val scope = rememberCoroutineScope()
        val enabled by community.enabled.collectAsState(false)
        Group(m.communityTitle, hint = m.communityHint) {
            switchRow(m.communityShare, enabled, { on -> toggle(on, navigator) { scope.launch { community.enable(false) } } })
            linkRow(m.sharedData, small = m.sharedDataRow, icon = DkIcons.Shield) { navigator.open(SharedDataRoute) }
        }
    }

    private fun toggle(on: Boolean, navigator: Navigator, off: () -> Unit) = if (on) navigator.open(ConsentRoute) else off()

    private companion object {
        const val SETTLE = 3_000L
    }
}
