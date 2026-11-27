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
    val profile: String
    val emailLanguage: String
    val saved: String
    val changePassword: String
    val currentPassword: String
    val passwordUpdated: String
    val twoFactor: String
    val on: String
    val off: String
    val twoFactorIntro: String
    val setUp: String
    val openAuthenticator: String
    val setupKey: String
    val setupIntro: String
    val turnOn: String
    val turnOff: String
    val turnOffTitle: String
    val turnOffBody: String
    val recoveryCodes: String
    val recoveryIntro: String
    val copy: String
    val copied: String
    val done: String
    val securityLog: String
    val noEvents: String
    val organization: String
    val organizations: String
    val personal: String
    val newOrganization: String
    val organizationName: String
    val create: String
    val general: String
    val requireMfa: String
    val requireMfaHint: String
    val deleteOrganization: String
    val deleteOrganizationTitle: String
    val deleteOrganizationBody: String
    val members: String
    val changeRole: String
    val removeMember: String
    val removeMemberTitle: String
    val removeMemberBody: String
    val remove: String
    val invitations: String
    val invite: String
    val role: String
    val sendInvitation: String
    val invitationSent: String
    val noInvitations: String
    val revokeInvitation: String
    val invitationAccepted: String
    val invitationWrongAccount: String
    val moreOnWeb: String
    val moreOnWebHint: String
    val yourData: String
    val privacyChoices: String
    val privacyIntro: String
    val exportData: String
    val exportIntro: String
    val exportOrganization: String
    val exportOrganizationIntro: String
    val requestExport: String
    val exportRequested: String
    val noExports: String
    val download: String
    val deleteAccount: String
    val deleteIntro: String
    val deleteTitle: String
    val deleteBody: String
    val deleteInProgress: String
    val cancelDeletion: String
    val plan: String
    val free: String
    val features: String
    val limits: String
    val managePlan: String
    val upgradeNeeded: String
    val legalBefore: String
    val legalTerms: String
    val legalBetween: String
    val legalPrivacy: String
    val legalAfter: String
    val notificationChannel: String
    val notifications: Map<String, String>
    val notifyWhenReady: String
    val notifyMe: String

    fun checkEmailText(email: String): String

    fun continueWith(provider: String): String

    fun deleteScheduled(date: String): String

    fun renews(date: String): String

    val purposes: Map<String, String>

    val exportStatuses: Map<String, String>

    val subscriptionStatuses: Map<String, String>

    fun expires(date: String): String

    fun event(action: String): String

    fun tooManyAttempts(seconds: Long): String

    fun failed(reference: String?): String

    fun deviceCount(count: Int): String

    fun lastActive(date: String): String
}
