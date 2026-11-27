package dev.acpdk.backend.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import dev.acpdk.backend.i18n.backendMessages
import dev.acpdk.backend.session.Account
import dev.acpdk.kit.BtnKind
import dev.acpdk.kit.DkButton
import kotlinx.coroutines.launch

@Composable
internal fun UnreachableNotice(account: Account) {
    val messages = backendMessages()
    val scope = rememberCoroutineScope()
    AuthFrame(messages.unreachableTitle, messages.unreachableText) {
        DkButton(messages.retry, { scope.launch { account.refresh() } }, block = true)
        DkButton(messages.signOut, { scope.launch { account.signOut() } }, kind = BtnKind.Ghost, block = true)
    }
}
