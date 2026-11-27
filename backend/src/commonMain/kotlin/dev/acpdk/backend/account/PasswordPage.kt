package dev.acpdk.backend.account

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.acpdk.backend.api.ChangePassword
import dev.acpdk.backend.auth.rememberSubmission
import dev.acpdk.backend.i18n.backendMessages
import dev.acpdk.backend.session.Account
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.core.shell.LocalToast
import dev.acpdk.kit.Banner
import dev.acpdk.kit.DkButton
import dev.acpdk.kit.Field
import dev.acpdk.kit.Page
import dev.acpdk.kit.Tone

@Composable
internal fun PasswordPage(account: Account, navigator: Navigator) {
    val messages = backendMessages()
    val toast = LocalToast.current
    var current by remember { mutableStateOf("") }
    var next by remember { mutableStateOf("") }
    val submission = rememberSubmission(messages.wrongCredentials)
    val change = {
        submission.run {
            account.api.postAuthPassword(ChangePassword(current, next))
            toast.show(messages.passwordUpdated)
            navigator.back()
        }
    }
    Page(messages.changePassword, navigator::back) {
        Field(messages.currentPassword, current, { current = it }, password = true)
        Field(messages.newPassword, next, { next = it }, password = true)
        submission.error?.let { Banner(it, tone = Tone.Danger) }
        val ready = !submission.busy && current.isNotEmpty() && next.isNotEmpty()
        DkButton(messages.changePassword, change, block = true, loading = submission.busy, enabled = ready)
    }
}
