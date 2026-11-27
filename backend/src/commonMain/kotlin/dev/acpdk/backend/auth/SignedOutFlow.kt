package dev.acpdk.backend.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import dev.acpdk.backend.i18n.backendMessages
import dev.acpdk.backend.session.Account
import dev.acpdk.backend.session.Ceremonies

@Composable
internal fun SignedOutFlow(account: Account, ceremonies: Ceremonies) {
    val messages = backendMessages()
    var screen by rememberSaveable { mutableStateOf(SignedOutScreen.SignIn) }
    var sentTo by rememberSaveable { mutableStateOf<String?>(null) }
    val back = {
        sentTo = null
        screen = SignedOutScreen.SignIn
    }
    val sent = { email: String -> sentTo = email }
    NavigationBackHandler(
        rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = screen != SignedOutScreen.SignIn,
        onBackCompleted = back,
    )
    val email = sentTo
    when {
        email != null -> CheckEmailPage(email, back)
        screen == SignedOutScreen.SignUp -> SignUpPage(ceremonies, sent, back)
        screen == SignedOutScreen.ForgotPassword ->
            EmailRequestPage(messages.forgotTitle, messages.forgotIntro, back, sent) { ceremonies.forgotPassword(it) }
        screen == SignedOutScreen.MagicLink ->
            EmailRequestPage(messages.magicTitle, messages.magicIntro, back, sent) { ceremonies.requestMagicLink(it) }
        else -> SignInForm(account, ceremonies) { screen = it }
    }
}
