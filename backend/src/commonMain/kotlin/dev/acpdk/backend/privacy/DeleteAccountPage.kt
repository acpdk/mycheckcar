package dev.acpdk.backend.privacy

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.acpdk.backend.api.Api
import dev.acpdk.backend.i18n.backendMessages
import dev.acpdk.backend.i18n.describe
import dev.acpdk.backend.ui.RemoteModel
import dev.acpdk.backend.ui.RetryBanner
import dev.acpdk.core.Load
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.kit.Banner
import dev.acpdk.kit.BtnKind
import dev.acpdk.kit.ConfirmSheet
import dev.acpdk.kit.DkButton
import dev.acpdk.kit.DkTheme
import dev.acpdk.kit.Loading
import dev.acpdk.kit.Page
import dev.acpdk.kit.Tone

@Composable
internal fun DeleteAccountPage(model: RemoteModel<Erasure?>, api: Api, navigator: Navigator) {
    val messages = backendMessages()
    val state by model.state.collectAsState()
    val error by model.error.collectAsState()
    var confirming by remember { mutableStateOf(false) }
    Page(messages.deleteAccount, navigator::back) {
        Text(messages.deleteIntro, style = MaterialTheme.typography.bodyMedium, color = DkTheme.colors.textMuted)
        when (val current = state) {
            Load.Loading -> Loading()
            is Load.Failed -> RetryBanner(current.error, model::reload)
            is Load.Ready -> {
                val erasure = current.value
                when {
                    erasure == null -> DkButton(messages.deleteAccount, { confirming = true }, kind = BtnKind.Danger, block = true)
                    erasure.status == IN_PROGRESS -> Banner(messages.deleteInProgress, tone = Tone.Warn)
                    else -> {
                        Banner(messages.deleteScheduled(erasure.dueAt.take(DATE)), tone = Tone.Warn)
                        val cancel: suspend () -> Unit = { api.deletePrivacyErasure() }
                        DkButton(messages.cancelDeletion, { model.act(cancel) }, kind = BtnKind.Secondary, block = true)
                    }
                }
            }
        }
        error?.let { Banner(messages.describe(it, messages.failed(it.requestId)), tone = Tone.Danger) }
    }
    if (confirming) {
        ConfirmSheet(messages.deleteTitle, messages.deleteBody, messages.deleteAccount, {
            model.act({ api.postPrivacyErasure() })
        }, { confirming = false }, danger = true)
    }
}

private const val DATE = 10
private const val IN_PROGRESS = "in_progress"
