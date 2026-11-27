package dev.acpdk.backend.auth

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import dev.acpdk.backend.i18n.backendMessages
import dev.acpdk.backend.session.Ceremonies
import dev.acpdk.core.i18n.LocalLanguage
import dev.acpdk.kit.Banner
import dev.acpdk.kit.DkButton
import dev.acpdk.kit.DkTheme
import dev.acpdk.kit.Field
import dev.acpdk.kit.Page
import dev.acpdk.kit.Tone

@Composable
internal fun SignUpPage(ceremonies: Ceremonies, onSent: (String) -> Unit, onBack: () -> Unit) {
    val messages = backendMessages()
    val locale = LocalLanguage.current.tag
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val submission = rememberSubmission(messages.failed(null))
    Page(messages.signUpTitle, onBack) {
        Text(messages.signUpIntro, style = MaterialTheme.typography.bodyMedium, color = DkTheme.colors.textMuted)
        Field(messages.name, name, { name = it })
        Field(messages.email, email, { email = it }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
        Field(messages.password, password, { password = it }, password = true)
        submission.error?.let { Banner(it, tone = Tone.Danger) }
        val ready = !submission.busy && name.isNotBlank() && email.isNotBlank() && password.isNotEmpty()
        DkButton(messages.createAccount, {
            submission.run {
                ceremonies.signUp(name, email, password, locale)
                onSent(email.trim())
            }
        }, block = true, loading = submission.busy, enabled = ready)
    }
}
