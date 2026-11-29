package com.acpdk.mycheckcar.community

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.navigation.NavGraphBuilder
import com.acpdk.mycheckcar.garage.GarageStore
import com.acpdk.mycheckcar.messages.productMessages
import dev.acpdk.core.Feature
import dev.acpdk.core.SettingsSlot
import dev.acpdk.core.View
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.kit.ConfirmSheet
import dev.acpdk.kit.Group
import dev.acpdk.kit.switchRow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch

public class CommunityFeature(private val community: Community, private val store: GarageStore) : Feature {
    override val views: List<View> = emptyList()

    override fun NavGraphBuilder.destinations(navigator: Navigator): Unit = Unit

    @OptIn(FlowPreview::class)
    override suspend fun start() {
        combine(community.enabled, store.allVehicles, store.allEntries) { on, _, _ -> on }
            .debounce(SETTLE)
            .collectLatest { on ->
                if (on) {
                    val problem = runCatching { community.sync() }.exceptionOrNull()
                    if (problem is CancellationException) throw problem
                }
            }
    }

    @Composable
    override fun Settings(slot: SettingsSlot, navigator: Navigator) {
        if (slot != SettingsSlot.Own) return
        val m = productMessages()
        val scope = rememberCoroutineScope()
        val enabled by community.enabled.collectAsState(false)
        var asking by remember { mutableStateOf(false) }
        Group(m.communityTitle, hint = m.communityHint) {
            switchRow(m.communityShare, enabled, { on -> if (on) asking = true else scope.launch { community.enable(false) } })
        }
        if (asking) {
            ConfirmSheet(
                m.communityConfirmTitle,
                m.communityConfirmText,
                m.communityConfirm,
                { scope.launch { community.enable(true) } },
                { asking = false },
            )
        }
    }

    private companion object {
        const val SETTLE = 3_000L
    }
}
