package dev.acpdk.backend.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.acpdk.backend.i18n.backendMessages
import dev.acpdk.backend.session.Ceremonies
import dev.acpdk.kit.Banner
import dev.acpdk.kit.BtnKind
import dev.acpdk.kit.DkButton
import dev.acpdk.kit.Field
import dev.acpdk.kit.Tone

@Composable
internal fun ResetForm(ceremonies: Ceremonies, token: String) {
    val messages = backendMessages()
    var password by remember { mutableStateOf("") }
    val submission = rememberSubmission(messages.linkInvalid)
    AuthFrame(messages.resetTitle, messages.resetIntro) {
        Field(messages.newPassword, password, { password = it }, password = true)
        submission.error?.let { Banner(it, tone = Tone.Danger) }
        val save = { submission.run { ceremonies.resetPassword(token, password) } }
        DkButton(messages.savePassword, save, block = true, loading = submission.busy, enabled = !submission.busy && password.isNotEmpty())
        DkButton(messages.checkEmailBack, ceremonies::cancelReset, kind = BtnKind.Ghost, block = true)
    }
}
