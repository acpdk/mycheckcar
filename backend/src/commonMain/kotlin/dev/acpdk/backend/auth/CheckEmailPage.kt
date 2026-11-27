package dev.acpdk.backend.auth

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import dev.acpdk.backend.i18n.backendMessages
import dev.acpdk.kit.BtnKind
import dev.acpdk.kit.DkButton
import dev.acpdk.kit.DkTheme
import dev.acpdk.kit.Page

@Composable
internal fun CheckEmailPage(email: String, onBack: () -> Unit) {
    val messages = backendMessages()
    Page(messages.checkEmailTitle, onBack) {
        Text(messages.checkEmailText(email), style = MaterialTheme.typography.bodyMedium, color = DkTheme.colors.text)
        DkButton(messages.checkEmailBack, onBack, kind = BtnKind.Secondary, block = true)
    }
}
