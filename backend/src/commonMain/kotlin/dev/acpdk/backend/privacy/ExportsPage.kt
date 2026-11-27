package dev.acpdk.backend.privacy

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.acpdk.backend.api.ExportView
import dev.acpdk.backend.i18n.backendMessages
import dev.acpdk.backend.i18n.describe
import dev.acpdk.backend.push.Push
import dev.acpdk.backend.ui.RemoteModel
import dev.acpdk.backend.ui.RetryBanner
import dev.acpdk.core.Load
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.core.platform.Sharing
import dev.acpdk.core.shell.LocalAppScope
import dev.acpdk.core.shell.LocalToast
import dev.acpdk.kit.Banner
import dev.acpdk.kit.BtnKind
import dev.acpdk.kit.BtnSize
import dev.acpdk.kit.DkButton
import dev.acpdk.kit.DkList
import dev.acpdk.kit.DkTheme
import dev.acpdk.kit.Loading
import dev.acpdk.kit.Page
import dev.acpdk.kit.RowItem
import dev.acpdk.kit.Tone
import dev.acpdk.kit.infoRow
import kotlinx.coroutines.launch

@Composable
internal fun ExportsPage(
    model: RemoteModel<List<ExportView>>,
    source: ExportSource,
    sharing: Sharing,
    push: Push?,
    navigator: Navigator,
) {
    val messages = backendMessages()
    val toast = LocalToast.current
    val state by model.state.collectAsState()
    val error by model.error.collectAsState()
    val organization = source is ExportSource.Organization
    val intro = if (organization) messages.exportOrganizationIntro else messages.exportIntro
    Page(if (organization) messages.exportOrganization else messages.exportData, navigator::back) {
        Text(intro, style = MaterialTheme.typography.bodyMedium, color = DkTheme.colors.textMuted)
        when (val exports = state) {
            Load.Loading -> Loading()
            is Load.Failed -> RetryBanner(exports.error, model::reload)
            is Load.Ready -> {
                val statuses = messages.exportStatuses
                val download = messages.download
                DkList {
                    if (exports.value.isEmpty()) infoRow(messages.noExports)
                    exports.value.forEach { export ->
                        row {
                            val day = export.createdAt.take(DATE)
                            val save: suspend () -> Unit = {
                                sharing.share("${source.prefix}-$day.json", JSON, source.document(export.id).toString().encodeToByteArray())
                            }
                            val trailing: @Composable RowScope.() -> Unit = {
                                DkButton(download, { model.act(save) }, kind = BtnKind.Secondary, size = BtnSize.Sm)
                            }
                            val label = statuses[export.status] ?: export.status
                            RowItem(label, sub = day, trailing = trailing.takeIf { export.status == READY })
                        }
                    }
                }
            }
        }
        error?.let { Banner(messages.describe(it, messages.failed(it.requestId)), tone = Tone.Danger) }
        val requested = messages.exportRequested
        val scope = LocalAppScope.current
        var offer by remember { mutableStateOf(false) }
        if (offer && push != null) {
            Banner(messages.notifyWhenReady, action = messages.notifyMe) {
                offer = false
                scope.launch { push.enable() }
            }
        }
        DkButton(messages.requestExport, {
            model.act(source::request) {
                toast.show(requested)
                scope.launch { offer = push?.allowed() == false }
            }
        }, block = true)
    }
}

private const val DATE = 10
private const val READY = "ready"
private const val JSON = "application/json"
