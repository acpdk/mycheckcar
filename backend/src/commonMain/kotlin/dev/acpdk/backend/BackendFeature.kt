package dev.acpdk.backend

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalUriHandler
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import dev.acpdk.backend.account.DevicesModel
import dev.acpdk.backend.account.DevicesRoute
import dev.acpdk.backend.account.DevicesScreen
import dev.acpdk.backend.account.PasskeysModel
import dev.acpdk.backend.account.PasskeysRoute
import dev.acpdk.backend.account.PasskeysScreen
import dev.acpdk.backend.account.PasswordPage
import dev.acpdk.backend.account.PasswordRoute
import dev.acpdk.backend.account.ProfilePage
import dev.acpdk.backend.account.ProfileRoute
import dev.acpdk.backend.account.SecurityLogPage
import dev.acpdk.backend.account.SecurityLogRoute
import dev.acpdk.backend.account.TwoFactorPage
import dev.acpdk.backend.account.TwoFactorRoute
import dev.acpdk.backend.api.OrgDetail
import dev.acpdk.backend.auth.AccountGate
import dev.acpdk.backend.auth.StepUpPage
import dev.acpdk.backend.i18n.BackendMessages
import dev.acpdk.backend.i18n.backendMessages
import dev.acpdk.backend.i18n.describe
import dev.acpdk.backend.orgs.InvitationsPage
import dev.acpdk.backend.orgs.InvitationsRoute
import dev.acpdk.backend.orgs.InvitePage
import dev.acpdk.backend.orgs.InviteRoute
import dev.acpdk.backend.orgs.MembersPage
import dev.acpdk.backend.orgs.MembersRoute
import dev.acpdk.backend.orgs.OrgGeneralPage
import dev.acpdk.backend.orgs.OrgGeneralRoute
import dev.acpdk.backend.orgs.Organizations
import dev.acpdk.backend.orgs.OrganizationsPage
import dev.acpdk.backend.orgs.OrganizationsRoute
import dev.acpdk.backend.orgs.Team
import dev.acpdk.backend.session.Account
import dev.acpdk.backend.session.AccountState
import dev.acpdk.backend.session.Ceremonies
import dev.acpdk.backend.session.Notice
import dev.acpdk.backend.session.SessionStore
import dev.acpdk.backend.ui.RemoteModel
import dev.acpdk.core.AppInfo
import dev.acpdk.core.Feature
import dev.acpdk.core.Gate
import dev.acpdk.core.SettingsSlot
import dev.acpdk.core.View
import dev.acpdk.core.links.Link
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.core.shell.LocalToast
import dev.acpdk.core.storage.Preferences
import dev.acpdk.net.Problem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

public class BackendFeature(
    public val account: Account,
    public val ceremonies: Ceremonies,
    public val organizations: Organizations,
    private val linksHost: String,
    private val webOrigin: String,
) : Feature {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    override val views: List<View> = emptyList()
    override val gate: Gate = AccountGate(account, ceremonies)
    public val organization: StateFlow<OrgDetail?> get() = organizations.active

    override suspend fun start() {
        scope.launch {
            account.state.collect { state ->
                when (state) {
                    is AccountState.SignedIn -> if (organizations.active.value == null) account.report { joinOrganizations() }
                    AccountState.SignedOut -> organizations.clear()
                    else -> Unit
                }
            }
        }
        account.start()
    }

    override fun handle(link: Link): Boolean {
        val invitation = link.fragment[TOKEN].takeIf { link.host == linksHost && link.path == INVITATION }
        val ceremony = invitation == null && ceremonies.accepts(link)
        when {
            invitation != null -> scope.launch { join(invitation) }
            ceremony -> scope.launch { ceremonies.handle(link) }
        }
        return invitation != null || ceremony
    }

    private suspend fun join(invitation: String) {
        organizations.keepInvitation(invitation)
        if (account.state.value is AccountState.SignedIn) account.report { joinOrganizations() }
    }

    private suspend fun joinOrganizations() {
        if (organizations.acceptPending()) account.notify(Notice.InvitationAccepted) else organizations.load()
    }

    override fun NavGraphBuilder.destinations(navigator: Navigator) {
        composable<ProfileRoute> { ProfilePage(account, navigator) }
        composable<PasswordRoute> { PasswordPage(account, navigator) }
        composable<TwoFactorRoute> { TwoFactorPage(account, navigator) }
        composable<SecurityLogRoute> { SecurityLogPage(viewModel { RemoteModel { account.api.getMeSecurityLog() } }, navigator) }
        composable<DevicesRoute> { DevicesScreen(viewModel { DevicesModel(account.api) }, navigator) }
        composable<PasskeysRoute> {
            PasskeysScreen(viewModel { PasskeysModel(account.api, ceremonies) }, ceremonies.passkeysAvailable, navigator)
        }
        composable<OrganizationsRoute> { OrganizationsPage(organizations, navigator) }
        composable<OrgGeneralRoute> { OrgGeneralPage(organizations, navigator) }
        composable<MembersRoute> {
            val orgId = organizations.active.value?.id.orEmpty()
            val api = organizations.api
            val model = viewModel { RemoteModel { Team(api.getOrgsByOrgIdMembers(orgId), api.getOrgsByOrgIdRoles(orgId)) } }
            MembersPage(model, organizations, navigator)
        }
        composable<InvitationsRoute> {
            val orgId = organizations.active.value?.id.orEmpty()
            InvitationsPage(viewModel { RemoteModel { organizations.api.getOrgsByOrgIdInvitations(orgId) } }, organizations, navigator)
        }
        composable<InviteRoute> { InvitePage(organizations, navigator) }
    }

    @Composable
    override fun Overlay() {
        val asking by account.stepUp.pending.collectAsState()
        val state by account.state.collectAsState()
        val notice by account.notice.collectAsState()
        val toast = LocalToast.current
        val messages = backendMessages()
        LaunchedEffect(notice, state) {
            val shown = notice
            if (state !is AccountState.SignedIn || shown == null) return@LaunchedEffect
            when (shown) {
                Notice.InvitationAccepted -> toast.show(messages.invitationAccepted)
                is Notice.Failed -> toast.show(invitationProblem(shown.problem, messages), error = true)
                else -> Unit
            }
            account.notify(null)
        }
        if (asking) StepUpPage(account.stepUp)
    }

    @Composable
    override fun Settings(slot: SettingsSlot, navigator: Navigator) {
        val state by account.state.collectAsState()
        val me = (state as? AccountState.SignedIn)?.me ?: return
        val org by organizations.active.collectAsState()
        val uri = LocalUriHandler.current
        BackendSettings(slot, me, org, navigator, account) { path -> runCatching { uri.openUri("$webOrigin$path") } }
    }

    public companion object {
        private const val INVITATION = "/accept-invitation"
        private const val TOKEN = "token"

        public fun create(connection: BackendConnection, preferences: Preferences, info: AppInfo, appName: String): BackendFeature {
            val userAgent = "$appName/${info.version} (${info.device})"
            val store = SessionStore(connection.secrets, preferences)
            val account = Account(connection.engine, connection.origin, userAgent, store)
            return BackendFeature(
                account,
                Ceremonies(account, store, connection.passkeys, connection.browser, connection.linksHost),
                Organizations(account.api, preferences, connection.secrets),
                connection.linksHost,
                connection.origin,
            )
        }

        private fun invitationProblem(problem: Problem, messages: BackendMessages): String =
            if (problem.isType("forbidden")) messages.invitationWrongAccount else messages.describe(problem, messages.linkInvalid)
    }
}
