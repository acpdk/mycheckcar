package dev.acpdk.backend.privacy

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import dev.acpdk.backend.api.ConsentState
import dev.acpdk.backend.api.Update
import dev.acpdk.backend.i18n.backendMessages
import dev.acpdk.backend.i18n.describe
import dev.acpdk.backend.ui.RemoteModel
import dev.acpdk.backend.ui.RetryBanner
import dev.acpdk.core.Load
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.kit.Banner
import dev.acpdk.kit.DkTheme
import dev.acpdk.kit.Group
import dev.acpdk.kit.Loading
import dev.acpdk.kit.Page
import dev.acpdk.kit.Tone
import dev.acpdk.kit.switchRow
import dev.acpdk.backend.api.Api

@Composable
internal fun ConsentsPage(model: RemoteModel<List<ConsentState>>, api: Api, policyVersion: String, navigator: Navigator) {
    val messages = backendMessages()
    val state by model.state.collectAsState()
    val error by model.error.collectAsState()
    Page(messages.privacyChoices, navigator::back) {
        Text(messages.privacyIntro, style = MaterialTheme.typography.bodyMedium, color = DkTheme.colors.textMuted)
        when (val consents = state) {
            Load.Loading -> Loading()
            is Load.Failed -> RetryBanner(consents.error, model::reload)
            is Load.Ready -> {
                val labels = messages.purposes
                Group {
                    consents.value.forEach { consent ->
                        switchRow(labels[consent.purpose] ?: consent.purpose, consent.granted, { granted ->
                            model.act({ api.putPrivacyConsents(Update(granted, policyVersion, consent.purpose)) })
                        })
                    }
                }
            }
        }
        error?.let { Banner(messages.describe(it, messages.failed(it.requestId)), tone = Tone.Danger) }
    }
}
