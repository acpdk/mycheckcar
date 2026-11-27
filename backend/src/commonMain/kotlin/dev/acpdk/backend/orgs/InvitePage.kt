package dev.acpdk.backend.orgs

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import dev.acpdk.backend.api.Invite
import dev.acpdk.backend.api.Role
import dev.acpdk.backend.auth.rememberSubmission
import dev.acpdk.backend.i18n.backendMessages
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.core.shell.LocalToast
import dev.acpdk.kit.Banner
import dev.acpdk.kit.DkButton
import dev.acpdk.kit.Field
import dev.acpdk.kit.Group
import dev.acpdk.kit.Page
import dev.acpdk.kit.Tone
import dev.acpdk.kit.selectRow

@Composable
internal fun InvitePage(organizations: Organizations, navigator: Navigator) {
    val messages = backendMessages()
    val toast = LocalToast.current
    val org by organizations.active.collectAsState()
    val orgId = org?.id ?: return
    var email by rememberSaveable { mutableStateOf("") }
    var roles by remember { mutableStateOf(emptyList<Role>()) }
    var roleId by rememberSaveable { mutableStateOf("") }
    val submission = rememberSubmission(messages.failed(null))
    LaunchedEffect(orgId) {
        roles = runCatching { organizations.api.getOrgsByOrgIdRoles(orgId) }.getOrDefault(emptyList())
        if (roleId.isEmpty()) roleId = roles.firstOrNull { it.builtin == MEMBER }?.id ?: roles.lastOrNull()?.id.orEmpty()
    }
    val send = {
        submission.run {
            organizations.api.postOrgsByOrgIdInvitations(orgId, Invite(email.trim(), roleId))
            toast.show(messages.invitationSent)
            navigator.back()
        }
    }
    Page(messages.invite, navigator::back) {
        Field(messages.email, email, { email = it }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
        if (roles.isNotEmpty()) Group { selectRow(messages.role, roles.map { it.id to it.name }, roleId, { roleId = it }) }
        submission.error?.let { Banner(it, tone = Tone.Danger) }
        val ready = !submission.busy && email.isNotBlank() && roleId.isNotEmpty()
        DkButton(messages.sendInvitation, send, block = true, loading = submission.busy, enabled = ready)
    }
}

private const val MEMBER = "member"
