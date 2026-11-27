package dev.acpdk.backend.auth

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import dev.acpdk.backend.i18n.backendMessages
import dev.acpdk.backend.i18n.describe
import dev.acpdk.backend.session.Account
import dev.acpdk.kit.Banner
import dev.acpdk.kit.BtnKind
import dev.acpdk.kit.DkButton
import dev.acpdk.kit.Field
import dev.acpdk.kit.Tone
import dev.acpdk.net.Problem
import kotlinx.coroutines.launch

@Composable
internal fun CodeForm(account: Account) {
    val messages = backendMessages()
    var code by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val submit: () -> Unit = {
        scope.launch {
            busy = true
            error = null
            try {
                account.verifyCode(code)
            } catch (problem: Problem) {
                error = messages.describe(problem, messages.wrongCode)
            }
            busy = false
        }
    }
    AuthFrame(messages.codeTitle, messages.codeIntro) {
        Field(messages.code, code, { code = it }, mono = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii))
        error?.let { Banner(it, tone = Tone.Danger) }
        DkButton(messages.verify, submit, block = true, loading = busy, enabled = !busy && code.isNotBlank())
        DkButton(messages.useAnotherAccount, { scope.launch { account.signOut() } }, kind = BtnKind.Ghost, block = true)
    }
}
