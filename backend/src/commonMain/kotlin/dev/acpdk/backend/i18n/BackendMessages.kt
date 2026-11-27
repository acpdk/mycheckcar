package dev.acpdk.backend.i18n

internal interface BackendMessages {
    val signInTitle: String
    val signInIntro: String
    val email: String
    val password: String
    val signIn: String
    val codeTitle: String
    val codeIntro: String
    val code: String
    val verify: String
    val useAnotherAccount: String
    val wrongCredentials: String
    val wrongCode: String
    val notVerified: String
    val challenge: String
    val offline: String
    val unreachableTitle: String
    val unreachableText: String
    val retry: String
    val account: String
    val signOut: String
    val devices: String
    val thisDevice: String
    val otherDevices: String
    val noOtherDevices: String
    val signOutDevice: String
    val signOutOthers: String
    val signOutOthersTitle: String
    val signOutOthersBody: String
    val signedOut: String
    val name: String
    val signUpTitle: String
    val signUpIntro: String
    val createAccount: String
    val noAccount: String
    val forgotPassword: String
    val forgotTitle: String
    val forgotIntro: String
    val sendLink: String
    val magicLink: String
    val magicTitle: String
    val magicIntro: String
    val checkEmailTitle: String
    val checkEmailBack: String
    val resetTitle: String
    val resetIntro: String
    val newPassword: String
    val savePassword: String
    val emailConfirmed: String
    val passwordChanged: String
    val linkInvalid: String
    val providerRefused: String
    val passkeySignIn: String
    val stepUpTitle: String
    val stepUpIntro: String
    val confirm: String
    val security: String
    val passkeys: String
    val addPasskey: String
    val noPasskeys: String
    val removePasskey: String
    val passkeyAdded: String
    val passkeyName: String

    fun checkEmailText(email: String): String

    fun continueWith(provider: String): String

    fun tooManyAttempts(seconds: Long): String

    fun failed(reference: String?): String

    fun deviceCount(count: Int): String

    fun lastActive(date: String): String
}
