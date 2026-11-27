package dev.acpdk.backend.ui

import androidx.compose.runtime.Composable
import dev.acpdk.backend.i18n.backendMessages
import dev.acpdk.backend.i18n.describe
import dev.acpdk.kit.Banner
import dev.acpdk.kit.Tone

@Composable
internal fun RetryBanner(error: Throwable, retry: () -> Unit) {
    val messages = backendMessages()
    Banner(messages.describe(error, messages.failed(null)), tone = Tone.Danger, action = messages.retry, onAction = retry)
}
