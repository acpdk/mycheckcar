package dev.acpdk.backend.orgs

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.acpdk.backend.api.ChangeRole
import dev.acpdk.backend.api.MemberInfo
import dev.acpdk.backend.api.Role
import dev.acpdk.backend.i18n.backendMessages
import dev.acpdk.backend.i18n.describe
import dev.acpdk.backend.ui.RemoteModel
import dev.acpdk.backend.ui.RetryBanner
import dev.acpdk.core.Load
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.kit.Banner
import dev.acpdk.kit.ChooseSheet
import dev.acpdk.kit.ConfirmSheet
import dev.acpdk.kit.DkList
import dev.acpdk.kit.Loading
import dev.acpdk.kit.MenuItem
import dev.acpdk.kit.MenuSheet
import dev.acpdk.kit.Page
import dev.acpdk.kit.RowItem
import dev.acpdk.kit.Tone

private enum class MemberAction { Menu, Role, Remove }

@Composable
internal fun MembersPage(model: RemoteModel<Team>, organizations: Organizations, navigator: Navigator) {
    val messages = backendMessages()
    val state by model.state.collectAsState()
    val error by model.error.collectAsState()
    val org by organizations.active.collectAsState()
    val orgId = org?.id ?: return
    val canManage = Organizations.MEMBERS_MANAGE in org?.permissions.orEmpty()
    var selected by remember { mutableStateOf<MemberInfo?>(null) }
    var action by remember { mutableStateOf(MemberAction.Menu) }
    val api = organizations.api
    Page(messages.members, navigator::back) {
        when (val team = state) {
            Load.Loading -> Loading()
            is Load.Failed -> RetryBanner(team.error, model::reload)
            is Load.Ready ->
                DkList {
                    team.value.members.forEach { member ->
                        row {
                            RowItem(
                                member.name.ifBlank { member.email },
                                sub = member.email,
                                meta = member.role,
                                onClick = if (canManage) ({ selected = member; action = MemberAction.Menu }) else null,
                            )
                        }
                    }
                }
        }
        error?.let { Banner(messages.describe(it, messages.failed(it.requestId)), tone = Tone.Danger) }
    }
    val member = selected ?: return
    val close = { selected = null }
    when (action) {
        MemberAction.Menu ->
            MenuSheet(
                listOf(
                    MenuItem(messages.changeRole) { action = MemberAction.Role },
                    MenuItem(messages.removeMember, danger = true, separatorBefore = true) { action = MemberAction.Remove },
                ),
                close,
            )
        MemberAction.Role -> {
            val roles = (state as? Load.Ready)?.value?.roles.orEmpty()
            ChooseSheet(messages.changeRole, roles.map { it.id to it.name }, member.roleId, { roleId ->
                model.act({ api.patchOrgsByOrgIdMembersByUserId(orgId, member.userId, ChangeRole(roleId)) })
            }, close)
        }
        MemberAction.Remove ->
            ConfirmSheet(messages.removeMemberTitle, messages.removeMemberBody, messages.remove, {
                model.act({ api.deleteOrgsByOrgIdMembersByUserId(orgId, member.userId) })
            }, close, danger = true)
    }
}
