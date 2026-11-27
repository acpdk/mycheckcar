package dev.acpdk.backend.auth

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import dev.acpdk.backend.i18n.backendMessages
import dev.acpdk.backend.i18n.describe
import dev.acpdk.backend.session.Account
import dev.acpdk.backend.session.Ceremonies
import dev.acpdk.backend.session.Notice
import dev.acpdk.kit.Banner
import dev.acpdk.kit.BtnKind
import dev.acpdk.kit.DkButton
import dev.acpdk.kit.Field
import dev.acpdk.kit.Tone

@Composable
internal fun SignInForm(account: Account, ceremonies: Ceremonies, open: (SignedOutScreen) -> Unit) {
    val messages = backendMessages()
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var providers by remember { mutableStateOf(emptyList<String>()) }
    val notice by account.notice.collectAsState()
    val submission = rememberSubmission(messages.wrongCredentials)
    val other = rememberSubmission(messages.linkInvalid)
    LaunchedEffect(account) { providers = ceremonies.providers() }
    AuthFrame(messages.signInTitle, messages.signInIntro) {
        when (val shown = notice) {
            Notice.EmailConfirmed -> Banner(messages.emailConfirmed, tone = Tone.Ok)
            Notice.PasswordChanged -> Banner(messages.passwordChanged, tone = Tone.Ok)
            is Notice.Failed -> Banner(messages.describe(shown.problem, messages.linkInvalid), tone = Tone.Danger)
            Notice.InvitationAccepted, null -> Unit
        }
        Field(
            messages.email,
            email,
            { email = it },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
        )
        Field(messages.password, password, { password = it }, password = true)
        (submission.error ?: other.error)?.let { Banner(it, tone = Tone.Danger) }
        val ready = !submission.busy && email.isNotBlank() && password.isNotEmpty()
        val signIn = {
            account.notify(null)
            submission.run { account.signIn(email, password) }
        }
        DkButton(messages.signIn, signIn, block = true, loading = submission.busy, enabled = ready)
        if (ceremonies.passkeysAvailable) {
            val passkey = { other.run { ceremonies.signInWithPasskey() } }
            DkButton(messages.passkeySignIn, passkey, kind = BtnKind.Secondary, block = true, loading = other.busy)
        }
        providers.forEach { provider -> ProviderButton(provider, ceremonies) { other.run { ceremonies.signInWith(provider) } } }
        DkButton(messages.magicLink, { open(SignedOutScreen.MagicLink) }, kind = BtnKind.Ghost, block = true)
        DkButton(messages.forgotPassword, { open(SignedOutScreen.ForgotPassword) }, kind = BtnKind.Ghost, block = true)
        DkButton(messages.noAccount, { open(SignedOutScreen.SignUp) }, kind = BtnKind.Ghost, block = true)
    }
}

@Composable
private fun ProviderButton(provider: String, ceremonies: Ceremonies, start: () -> Unit) {
    val apple = ceremonies.apple.takeIf { provider == APPLE }
    if (apple != null) {
        apple.Button(start, Modifier.fillMaxWidth())
    } else {
        DkButton(backendMessages().continueWith(provider), start, kind = BtnKind.Secondary, block = true)
    }
}

private const val APPLE = "apple"
