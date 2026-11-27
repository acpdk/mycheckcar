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

    fun tooManyAttempts(seconds: Long): String

    fun failed(reference: String?): String

    fun deviceCount(count: Int): String

    fun lastActive(date: String): String
}
