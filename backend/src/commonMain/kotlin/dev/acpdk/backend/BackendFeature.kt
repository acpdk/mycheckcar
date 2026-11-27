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
import dev.acpdk.backend.auth.AccountGate
import dev.acpdk.backend.i18n.backendMessages
import dev.acpdk.backend.session.Account
import dev.acpdk.backend.session.AccountState
import dev.acpdk.backend.session.SessionStore
import dev.acpdk.core.AppInfo
import dev.acpdk.core.Feature
import dev.acpdk.core.Gate
import dev.acpdk.core.SettingsSlot
import dev.acpdk.core.View
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.core.shell.LocalAppScope
import dev.acpdk.core.storage.Preferences
import dev.acpdk.core.storage.SecretStore
import dev.acpdk.kit.Group
import dev.acpdk.kit.actionRow
import dev.acpdk.kit.infoRow
import dev.acpdk.kit.linkRow
import io.ktor.client.engine.HttpClientEngine
import kotlinx.coroutines.launch

public class BackendFeature(public val account: Account) : Feature {
    override val views: List<View> = emptyList()
    override val gate: Gate = AccountGate(account)

    override suspend fun start(): Unit = account.start()

    override fun NavGraphBuilder.destinations(navigator: Navigator) {
        composable<DevicesRoute> { DevicesScreen(viewModel { DevicesModel(account.api) }, navigator) }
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
            SettingsSlot.Devices -> Group { linkRow(messages.devices) { navigator.open(DevicesRoute) } }
            SettingsSlot.Security, SettingsSlot.Data -> Unit
        }
    }

    public companion object {
        public fun create(
            origin: String,
            engine: HttpClientEngine,
            secrets: SecretStore,
            preferences: Preferences,
            info: AppInfo,
            appName: String,
        ): BackendFeature {
            val userAgent = "$appName/${info.version} (${info.device})"
            return BackendFeature(Account(engine, origin, userAgent, SessionStore(secrets, preferences)))
        }
    }
}
