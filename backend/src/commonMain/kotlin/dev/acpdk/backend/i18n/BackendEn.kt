package dev.acpdk.backend.i18n

internal object BackendEn : BackendMessages {
    override val signInTitle = "Sign in"
    override val signInIntro = "Use the email and password of your account."
    override val email = "Email"
    override val password = "Password"
    override val signIn = "Sign in"
    override val codeTitle = "Two-step verification"
    override val codeIntro = "Type the 6-digit code from your authenticator app, or one of your recovery codes."
    override val code = "Code"
    override val verify = "Verify"
    override val useAnotherAccount = "Use another account"
    override val wrongCredentials = "The email or password is not correct."
    override val wrongCode = "That code is not valid."
    override val notVerified = "Confirm your email address first. We have sent you a link."
    override val challenge = "Signing in needs an extra check this app cannot do yet. Try again later or sign in on the web."
    override val offline = "No connection. Check your network and try again."
    override val unreachableTitle = "Can't reach the server"
    override val unreachableText = "Your session is still saved. Try again when you are online."
    override val retry = "Try again"
    override val account = "Account"
    override val signOut = "Sign out"
    override val devices = "Devices"
    override val thisDevice = "This device"
    override val otherDevices = "Other devices"
    override val noOtherDevices = "You are not signed in anywhere else."
    override val signOutDevice = "Sign out of this device"
    override val signOutOthers = "Sign out of all other devices"
    override val signOutOthersTitle = "Sign out of all other devices?"
    override val signOutOthersBody = "They will need to sign in again. This device stays signed in."
    override val signedOut = "Signed out"

    override fun tooManyAttempts(seconds: Long) = "Too many attempts. Try again in ${minutes(seconds)} min."

    override fun failed(reference: String?) = "Something went wrong." + reference?.let { " Reference: $it" }.orEmpty()

    override fun deviceCount(count: Int) = if (count == 1) "1 device" else "$count devices"

    override fun lastActive(date: String) = "Last active $date"
}

internal fun minutes(seconds: Long): Long = (seconds + SECONDS_PER_MINUTE - 1) / SECONDS_PER_MINUTE

private const val SECONDS_PER_MINUTE = 60
