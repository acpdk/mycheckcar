package dev.acpdk.backend.account

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import dev.acpdk.backend.api.CodeInput
import dev.acpdk.backend.auth.rememberSubmission
import dev.acpdk.backend.i18n.backendMessages
import dev.acpdk.backend.session.Account
import dev.acpdk.backend.session.AccountState
import dev.acpdk.backend.session.text
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.core.shell.LocalToast
import dev.acpdk.core.ui.plainClip
import dev.acpdk.kit.Banner
import dev.acpdk.kit.BtnKind
import dev.acpdk.kit.ConfirmSheet
import dev.acpdk.kit.DkButton
import dev.acpdk.kit.DkIcons
import dev.acpdk.kit.DkTheme
import dev.acpdk.kit.Field
import dev.acpdk.kit.Group
import dev.acpdk.kit.IconBtn
import dev.acpdk.kit.Page
import dev.acpdk.kit.Tone
import dev.acpdk.kit.actionRow
import dev.acpdk.kit.infoRow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject

private class Setup(val secret: String, val url: String)

@Composable
internal fun TwoFactorPage(account: Account, navigator: Navigator) {
    val messages = backendMessages()
    val state by account.state.collectAsState()
    val enabled = (state as? AccountState.SignedIn)?.me?.mfaEnabled == true
    var setup by remember { mutableStateOf<Setup?>(null) }
    var codes by remember { mutableStateOf<List<String>?>(null) }
    var confirming by remember { mutableStateOf(false) }
    val submission = rememberSubmission(messages.wrongCode)
    Page(messages.twoFactor, navigator::back) {
        val shownCodes = codes
        val shownSetup = setup
        when {
            shownCodes != null -> RecoveryCodes(shownCodes, navigator::back)
            enabled -> {
                Group {
                    infoRow(messages.twoFactor) { Text(messages.on, color = DkTheme.colors.text) }
                    actionRow(messages.turnOff, danger = true) { confirming = true }
                }
                submission.error?.let { Banner(it, tone = Tone.Danger) }
            }
            shownSetup != null -> SetupForm(shownSetup, submission.busy, submission.error) { code ->
                submission.run {
                    val reply = account.api.postAuthTotpConfirm(CodeInput(code))
                    codes = reply["recovery_codes"]?.jsonArray?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }.orEmpty()
                    account.accept(reply)
                }
            }
            else -> {
                Text(messages.twoFactorIntro, style = MaterialTheme.typography.bodyMedium, color = DkTheme.colors.textMuted)
                submission.error?.let { Banner(it, tone = Tone.Danger) }
                DkButton(messages.setUp, {
                    submission.run {
                        val reply = account.api.postAuthTotp().jsonObject
                        setup = Setup(reply.text("secret").orEmpty(), reply.text("otpauth_url").orEmpty())
                    }
                }, block = true, loading = submission.busy)
            }
        }
    }
    if (confirming) {
        ConfirmSheet(messages.turnOffTitle, messages.turnOffBody, messages.turnOff, {
            submission.run {
                account.api.deleteAuthTotp()
                account.refresh()
            }
        }, { confirming = false }, danger = true)
    }
}

@Composable
private fun SetupForm(setup: Setup, busy: Boolean, error: String?, confirm: (String) -> Unit) {
    val messages = backendMessages()
    val uri = LocalUriHandler.current
    val clipboard = LocalClipboard.current
    val toast = LocalToast.current
    val scope = rememberCoroutineScope()
    var code by remember { mutableStateOf("") }
    Text(messages.setupIntro, style = MaterialTheme.typography.bodyMedium, color = DkTheme.colors.textMuted)
    DkButton(messages.openAuthenticator, { runCatching { uri.openUri(setup.url) } }, kind = BtnKind.Secondary, block = true)
    val copy = messages.copy
    Group {
        infoRow(messages.setupKey, small = setup.secret, mono = true) {
            IconBtn(DkIcons.Copy, copy, {
                scope.launch {
                    clipboard.setClipEntry(plainClip(setup.secret, sensitive = true))
                    toast.show(messages.copied)
                }
            })
        }
    }
    Field(messages.code, code, { code = it }, mono = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
    error?.let { Banner(it, tone = Tone.Danger) }
    DkButton(messages.turnOn, { confirm(code) }, block = true, loading = busy, enabled = !busy && code.isNotBlank())
}

@Composable
private fun RecoveryCodes(codes: List<String>, done: () -> Unit) {
    val messages = backendMessages()
    val clipboard = LocalClipboard.current
    val toast = LocalToast.current
    val scope = rememberCoroutineScope()
    Text(messages.recoveryIntro, style = MaterialTheme.typography.bodyMedium, color = DkTheme.colors.textMuted)
    Group(messages.recoveryCodes) { codes.forEach { infoRow(it, mono = true) } }
    DkButton(messages.copy, {
        scope.launch {
            clipboard.setClipEntry(plainClip(codes.joinToString("\n"), sensitive = true))
            toast.show(messages.copied)
        }
    }, kind = BtnKind.Secondary, block = true)
    DkButton(messages.done, done, block = true)
}
