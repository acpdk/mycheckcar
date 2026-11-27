package dev.acpdk.backend.auth

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import dev.acpdk.backend.i18n.backendMessages
import dev.acpdk.backend.i18n.describe
import dev.acpdk.backend.session.Account
import dev.acpdk.kit.Banner
import dev.acpdk.kit.DkButton
import dev.acpdk.kit.Field
import dev.acpdk.kit.Tone
import dev.acpdk.net.Problem
import kotlinx.coroutines.launch

@Composable
internal fun SignInForm(account: Account) {
    val messages = backendMessages()
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val submit: () -> Unit = {
        scope.launch {
            busy = true
            error = null
            try {
                account.signIn(email, password)
            } catch (problem: Problem) {
                error = messages.describe(problem, messages.wrongCredentials)
            }
            busy = false
        }
    }
    AuthFrame(messages.signInTitle, messages.signInIntro) {
        Field(
            messages.email,
            email,
            { email = it },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
        )
        Field(messages.password, password, { password = it }, password = true)
        error?.let { Banner(it, tone = Tone.Danger) }
        val ready = !busy && email.isNotBlank() && password.isNotEmpty()
        DkButton(messages.signIn, submit, block = true, loading = busy, enabled = ready)
    }
}
