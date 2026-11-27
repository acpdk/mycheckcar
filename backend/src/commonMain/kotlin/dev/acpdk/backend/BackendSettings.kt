package dev.acpdk.backend

import androidx.compose.runtime.Composable
import dev.acpdk.backend.account.DevicesRoute
import dev.acpdk.backend.account.PasskeysRoute
import dev.acpdk.backend.account.PasswordRoute
import dev.acpdk.backend.account.ProfileRoute
import dev.acpdk.backend.account.SecurityLogRoute
import dev.acpdk.backend.account.TwoFactorRoute
import dev.acpdk.backend.api.Me
import dev.acpdk.backend.api.OrgDetail
import dev.acpdk.backend.billing.Billing
import dev.acpdk.backend.billing.PlanRoute
import dev.acpdk.backend.i18n.backendMessages
import dev.acpdk.backend.orgs.InvitationsRoute
import dev.acpdk.backend.orgs.MembersRoute
import dev.acpdk.backend.orgs.OrgGeneralRoute
import dev.acpdk.backend.orgs.Organizations
import dev.acpdk.backend.orgs.OrganizationsRoute
import dev.acpdk.backend.privacy.ConsentsRoute
import dev.acpdk.backend.privacy.DeleteAccountRoute
import dev.acpdk.backend.privacy.ExportsRoute
import dev.acpdk.backend.privacy.OrgExportsRoute
import dev.acpdk.backend.session.Account
import dev.acpdk.core.SettingsSlot
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.core.shell.LocalAppScope
import dev.acpdk.kit.Group
import dev.acpdk.kit.actionRow
import dev.acpdk.kit.linkRow
import kotlinx.coroutines.launch

@Composable
internal fun BackendSettings(
    slot: SettingsSlot,
    me: Me,
    org: OrgDetail?,
    navigator: Navigator,
    account: Account,
    openWeb: (String) -> Unit,
) {
    val messages = backendMessages()
    val scope = LocalAppScope.current
    val permissions = org?.permissions.orEmpty()
    when (slot) {
        SettingsSlot.Own -> {
            Group(messages.account) {
                linkRow(messages.profile, value = me.name.ifBlank { me.email }) { navigator.open(ProfileRoute) }
                actionRow(messages.signOut) { scope.launch { account.signOut() } }
            }
            if (org != null) {
                Group(messages.organization) {
                    linkRow(messages.organizations, value = org.name) { navigator.open(OrganizationsRoute) }
                    if (Organizations.ORG_UPDATE in permissions || Organizations.ORG_DELETE in permissions) {
                        linkRow(messages.general) { navigator.open(OrgGeneralRoute) }
                    }
                    if (Organizations.MEMBERS_READ in permissions) linkRow(messages.members) { navigator.open(MembersRoute) }
                    if (Organizations.MEMBERS_INVITE in permissions) linkRow(messages.invitations) { navigator.open(InvitationsRoute) }
                    if (Billing.BILLING_READ in permissions) linkRow(messages.plan) { navigator.open(PlanRoute) }
                    if (org.owner) linkRow(messages.exportOrganization) { navigator.open(OrgExportsRoute) }
                    linkRow(messages.moreOnWeb, small = messages.moreOnWebHint) { openWeb("/o/${org.id}/settings") }
                }
            }
        }
        SettingsSlot.Security ->
            Group(messages.security) {
                linkRow(messages.changePassword) { navigator.open(PasswordRoute) }
                linkRow(messages.twoFactor, value = if (me.mfaEnabled) messages.on else messages.off) { navigator.open(TwoFactorRoute) }
                linkRow(messages.passkeys) { navigator.open(PasskeysRoute) }
                linkRow(messages.securityLog) { navigator.open(SecurityLogRoute) }
            }
        SettingsSlot.Devices -> Group { linkRow(messages.devices) { navigator.open(DevicesRoute) } }
        SettingsSlot.Data ->
            Group(messages.yourData) {
                linkRow(messages.privacyChoices) { navigator.open(ConsentsRoute) }
                linkRow(messages.exportData) { navigator.open(ExportsRoute) }
                linkRow(messages.deleteAccount) { navigator.open(DeleteAccountRoute) }
            }
    }
}
