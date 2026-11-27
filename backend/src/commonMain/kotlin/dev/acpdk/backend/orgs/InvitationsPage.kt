package dev.acpdk.backend.orgs

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import dev.acpdk.backend.api.Invitation
import dev.acpdk.backend.i18n.backendMessages
import dev.acpdk.backend.i18n.describe
import dev.acpdk.backend.ui.RemoteModel
import dev.acpdk.backend.ui.RetryBanner
import dev.acpdk.core.Load
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.kit.Banner
import dev.acpdk.kit.DkButton
import dev.acpdk.kit.DkIcons
import dev.acpdk.kit.DkList
import dev.acpdk.kit.IconBtn
import dev.acpdk.kit.Loading
import dev.acpdk.kit.Page
import dev.acpdk.kit.RowItem
import dev.acpdk.kit.Tone
import dev.acpdk.kit.infoRow

@Composable
internal fun InvitationsPage(model: RemoteModel<List<Invitation>>, organizations: Organizations, navigator: Navigator) {
    val messages = backendMessages()
    val state by model.state.collectAsState()
    val error by model.error.collectAsState()
    val org by organizations.active.collectAsState()
    val orgId = org?.id ?: return
    Page(messages.invitations, navigator::back) {
        when (val invitations = state) {
            Load.Loading -> Loading()
            is Load.Failed -> RetryBanner(invitations.error, model::reload)
            is Load.Ready -> {
                val revoke = messages.revokeInvitation
                val expires = messages::expires
                DkList {
                    if (invitations.value.isEmpty()) infoRow(messages.noInvitations)
                    invitations.value.forEach { invitation ->
                        row {
                            RowItem(invitation.email, sub = expires(invitation.expiresAt.take(DATE)), trailing = {
                                IconBtn(DkIcons.X, revoke, {
                                    model.act({ organizations.api.deleteOrgsByOrgIdInvitationsById(orgId, invitation.id) })
                                })
                            })
                        }
                    }
                }
            }
        }
        error?.let { Banner(messages.describe(it, messages.failed(it.requestId)), tone = Tone.Danger) }
        DkButton(messages.invite, { navigator.open(InviteRoute) }, icon = DkIcons.Plus, block = true)
    }
}

private const val DATE = 10
