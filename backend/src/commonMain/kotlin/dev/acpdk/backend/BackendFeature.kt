package dev.acpdk.backend

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import dev.acpdk.backend.account.DevicesModel
import dev.acpdk.backend.account.DevicesRoute
import dev.acpdk.backend.account.DevicesScreen
import dev.acpdk.backend.account.PasskeysModel
import dev.acpdk.backend.account.PasskeysRoute
import dev.acpdk.backend.account.PasskeysScreen
import dev.acpdk.backend.auth.AccountGate
import dev.acpdk.backend.auth.StepUpPage
import dev.acpdk.backend.i18n.backendMessages
import dev.acpdk.backend.session.Account
import dev.acpdk.backend.session.AccountState
import dev.acpdk.backend.session.Ceremonies
import dev.acpdk.backend.session.SessionStore
import dev.acpdk.core.AppInfo
import dev.acpdk.core.Feature
import dev.acpdk.core.Gate
import dev.acpdk.core.SettingsSlot
import dev.acpdk.core.View
import dev.acpdk.core.links.Link
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.core.shell.LocalAppScope
import dev.acpdk.core.storage.Preferences
import dev.acpdk.kit.Group
import dev.acpdk.kit.actionRow
import dev.acpdk.kit.infoRow
import dev.acpdk.kit.linkRow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

public class BackendFeature(public val account: Account, public val ceremonies: Ceremonies) : Feature {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    override val views: List<View> = emptyList()
    override val gate: Gate = AccountGate(account, ceremonies)

    override suspend fun start(): Unit = account.start()

    override fun handle(link: Link): Boolean {
        if (!ceremonies.accepts(link)) return false
        scope.launch { ceremonies.handle(link) }
        return true
    }

    override fun NavGraphBuilder.destinations(navigator: Navigator) {
        composable<DevicesRoute> { DevicesScreen(viewModel { DevicesModel(account.api) }, navigator) }
        composable<PasskeysRoute> {
            PasskeysScreen(viewModel { PasskeysModel(account.api, ceremonies) }, ceremonies.passkeysAvailable, navigator)
        }
    }

    @Composable
    override fun Overlay() {
        val asking by account.stepUp.pending.collectAsState()
        if (asking) StepUpPage(account.stepUp)
    }

    @Composable
    override fun Settings(slot: SettingsSlot, navigator: Navigator) {
        val messages = backendMessages()
        val state by account.state.collectAsState()
        val me = (state as? AccountState.SignedIn)?.me ?: return
        val scope = LocalAppScope.current
        when (slot) {
            SettingsSlot.Own ->
                Group(messages.account) {
                    infoRow(me.name.ifBlank { me.email }, small = me.email.takeIf { me.name.isNotBlank() })
                    actionRow(messages.signOut) { scope.launch { account.signOut() } }
                }
            SettingsSlot.Security -> Group(messages.security) { linkRow(messages.passkeys) { navigator.open(PasskeysRoute) } }
            SettingsSlot.Devices -> Group { linkRow(messages.devices) { navigator.open(DevicesRoute) } }
            SettingsSlot.Data -> Unit
        }
    }

    public companion object {
        public fun create(connection: BackendConnection, preferences: Preferences, info: AppInfo, appName: String): BackendFeature {
            val userAgent = "$appName/${info.version} (${info.device})"
            val store = SessionStore(connection.secrets, preferences)
            val account = Account(connection.engine, connection.origin, userAgent, store)
            return BackendFeature(account, Ceremonies(account, store, connection.passkeys, connection.browser, connection.linksHost))
        }
    }
}
