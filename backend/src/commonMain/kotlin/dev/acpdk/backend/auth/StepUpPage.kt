package dev.acpdk.backend.auth

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import dev.acpdk.backend.i18n.backendMessages
import dev.acpdk.backend.session.StepUp
import dev.acpdk.kit.DkButton
import dev.acpdk.kit.DkTheme
import dev.acpdk.kit.Field
import dev.acpdk.kit.Page

@Composable
internal fun StepUpPage(stepUp: StepUp) {
    val messages = backendMessages()
    var password by remember { mutableStateOf("") }
    val cancel = { stepUp.answer(null) }
    NavigationBackHandler(rememberNavigationEventState(NavigationEventInfo.None), onBackCompleted = cancel)
    Page(messages.stepUpTitle, cancel) {
        Text(messages.stepUpIntro, style = MaterialTheme.typography.bodyMedium, color = DkTheme.colors.textMuted)
        Field(messages.password, password, { password = it }, password = true)
        DkButton(messages.confirm, { stepUp.answer(password) }, block = true, enabled = password.isNotEmpty())
    }
}
