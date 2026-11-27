package dev.acpdk.backend.account

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import dev.acpdk.backend.api.UpdateMe
import dev.acpdk.backend.i18n.backendMessages
import dev.acpdk.backend.i18n.describe
import dev.acpdk.backend.session.Account
import dev.acpdk.backend.session.AccountState
import dev.acpdk.core.i18n.Language
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.core.shell.LocalAppScope
import dev.acpdk.core.shell.LocalToast
import dev.acpdk.kit.DkTheme
import dev.acpdk.kit.Group
import dev.acpdk.kit.Page
import dev.acpdk.kit.infoRow
import dev.acpdk.kit.inputRow
import dev.acpdk.kit.selectRow
import dev.acpdk.net.Problem
import kotlinx.coroutines.launch

@Composable
internal fun ProfilePage(account: Account, navigator: Navigator) {
    val messages = backendMessages()
    val toast = LocalToast.current
    val scope = LocalAppScope.current
    val state by account.state.collectAsState()
    val me = (state as? AccountState.SignedIn)?.me ?: return
    val save = { update: UpdateMe ->
        scope.launch {
            try {
                account.api.patchMe(update)
                account.refresh()
                toast.show(messages.saved)
            } catch (problem: Problem) {
                toast.show(messages.describe(problem, messages.failed(problem.requestId)), error = true)
            }
        }
    }
    val emailColor = DkTheme.colors.textMuted
    Page(messages.profile, navigator::back) {
        Group {
            inputRow(messages.name, me.name, { name ->
                save(UpdateMe(name = name))
                null
            })
            infoRow(messages.email) { Text(me.email, color = emailColor) }
            selectRow(
                messages.emailLanguage,
                Language.entries.map { it.tag to it.nativeName },
                me.locale,
                { locale -> save(UpdateMe(locale = locale)) },
            )
        }
    }
}
