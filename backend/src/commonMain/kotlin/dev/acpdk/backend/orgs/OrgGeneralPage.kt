package dev.acpdk.backend.orgs

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.acpdk.backend.api.UpdateOrg
import dev.acpdk.backend.auth.rememberSubmission
import dev.acpdk.backend.i18n.backendMessages
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.core.shell.LocalToast
import dev.acpdk.kit.Banner
import dev.acpdk.kit.ConfirmSheet
import dev.acpdk.kit.Group
import dev.acpdk.kit.Page
import dev.acpdk.kit.Tone
import dev.acpdk.kit.actionRow
import dev.acpdk.kit.infoRow
import dev.acpdk.kit.inputRow
import dev.acpdk.kit.switchRow

@Composable
internal fun OrgGeneralPage(organizations: Organizations, navigator: Navigator) {
    val messages = backendMessages()
    val toast = LocalToast.current
    val org by organizations.active.collectAsState()
    val detail = org ?: return
    var deleting by remember { mutableStateOf(false) }
    val submission = rememberSubmission(messages.failed(null))
    val canUpdate = Organizations.ORG_UPDATE in detail.permissions
    val canDelete = Organizations.ORG_DELETE in detail.permissions && !detail.personal
    val update = { change: UpdateOrg ->
        submission.run {
            organizations.update(detail.id, change)
            toast.show(messages.saved)
        }
    }
    Page(messages.general, navigator::back) {
        Group {
            if (canUpdate) {
                inputRow(messages.organizationName, detail.name, { name ->
                    update(UpdateOrg(name = name))
                    null
                })
                switchRow(messages.requireMfa, detail.requireMfa, { update(UpdateOrg(requireMfa = it)) }, small = messages.requireMfaHint)
            } else {
                infoRow(messages.organizationName, small = detail.name)
            }
        }
        submission.error?.let { Banner(it, tone = Tone.Danger) }
        if (canDelete) Group { actionRow(messages.deleteOrganization, danger = true) { deleting = true } }
    }
    if (deleting) {
        ConfirmSheet(messages.deleteOrganizationTitle, messages.deleteOrganizationBody, messages.deleteOrganization, {
            submission.run {
                organizations.delete(detail.id)
                navigator.back()
            }
        }, { deleting = false }, danger = true)
    }
}
