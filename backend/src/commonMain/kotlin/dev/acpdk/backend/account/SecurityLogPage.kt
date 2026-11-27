package dev.acpdk.backend.account

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import dev.acpdk.backend.api.Event
import dev.acpdk.backend.i18n.backendMessages
import dev.acpdk.backend.i18n.describe
import dev.acpdk.backend.ui.RemoteModel
import dev.acpdk.backend.ui.RetryBanner
import dev.acpdk.core.Load
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.kit.Banner
import dev.acpdk.kit.DkList
import dev.acpdk.kit.Loading
import dev.acpdk.kit.Page
import dev.acpdk.kit.RowItem
import dev.acpdk.kit.Tone
import dev.acpdk.kit.infoRow

@Composable
internal fun SecurityLogPage(model: RemoteModel<List<Event>>, navigator: Navigator) {
    val messages = backendMessages()
    val state by model.state.collectAsState()
    Page(messages.securityLog, navigator::back) {
        when (val events = state) {
            Load.Loading -> Loading()
            is Load.Failed -> RetryBanner(events.error, model::reload)
            is Load.Ready -> {
                val label = messages::event
                DkList {
                    if (events.value.isEmpty()) infoRow(messages.noEvents)
                    events.value.forEach { event -> row { RowItem(label(event.action), sub = moment(event.at), meta = event.ipPrefix) } }
                }
            }
        }
    }
}

internal fun moment(timestamp: String): String = timestamp.take(MINUTE).replace('T', ' ')

private const val MINUTE = 16
