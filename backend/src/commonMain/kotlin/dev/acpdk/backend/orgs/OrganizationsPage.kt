package dev.acpdk.backend.orgs

import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.acpdk.backend.auth.rememberSubmission
import dev.acpdk.backend.i18n.backendMessages
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.kit.Banner
import dev.acpdk.kit.BtnKind
import dev.acpdk.kit.DkButton
import dev.acpdk.kit.DkIcons
import dev.acpdk.kit.DkList
import dev.acpdk.kit.DkTheme
import dev.acpdk.kit.Page
import dev.acpdk.kit.PromptSheet
import dev.acpdk.kit.RowItem
import dev.acpdk.kit.Tone

@Composable
internal fun OrganizationsPage(organizations: Organizations, navigator: Navigator) {
    val messages = backendMessages()
    val list by organizations.list.collectAsState()
    val active by organizations.active.collectAsState()
    var naming by remember { mutableStateOf(false) }
    val submission = rememberSubmission(messages.failed(null))
    val accent = DkTheme.colors.accent
    Page(messages.organizations, navigator::back) {
        DkList {
            list.forEach { org ->
                row {
                    RowItem(
                        org.name,
                        sub = if (org.personal) messages.personal else org.role,
                        trailing = if (org.id == active?.id) ({ Icon(DkIcons.Check, null, tint = accent) }) else null,
                        onClick = { submission.run { organizations.switchTo(org.id).also { navigator.back() } } },
                    )
                }
            }
        }
        submission.error?.let { Banner(it, tone = Tone.Danger) }
        DkButton(messages.newOrganization, { naming = true }, kind = BtnKind.Secondary, icon = DkIcons.Plus, block = true)
    }
    if (naming) {
        PromptSheet(messages.newOrganization, messages.organizationName, messages.create, { name ->
            submission.run {
                organizations.create(name)
                navigator.back()
            }
        }, { naming = false })
    }
}
