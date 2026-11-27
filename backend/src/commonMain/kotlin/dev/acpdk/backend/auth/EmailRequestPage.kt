package dev.acpdk.backend.auth

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import dev.acpdk.backend.i18n.backendMessages
import dev.acpdk.kit.Banner
import dev.acpdk.kit.DkButton
import dev.acpdk.kit.DkTheme
import dev.acpdk.kit.Field
import dev.acpdk.kit.Page
import dev.acpdk.kit.Tone

@Composable
internal fun EmailRequestPage(
    title: String,
    intro: String,
    onBack: () -> Unit,
    onSent: (String) -> Unit,
    request: suspend (String) -> Unit,
) {
    val messages = backendMessages()
    var email by rememberSaveable { mutableStateOf("") }
    val submission = rememberSubmission(messages.failed(null))
    Page(title, onBack) {
        Text(intro, style = MaterialTheme.typography.bodyMedium, color = DkTheme.colors.textMuted)
        Field(messages.email, email, { email = it }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
        submission.error?.let { Banner(it, tone = Tone.Danger) }
        DkButton(messages.sendLink, {
            submission.run {
                request(email)
                onSent(email.trim())
            }
        }, block = true, loading = submission.busy, enabled = !submission.busy && email.isNotBlank())
    }
}
