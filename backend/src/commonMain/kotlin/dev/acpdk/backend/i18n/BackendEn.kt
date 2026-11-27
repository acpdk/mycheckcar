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
    override val challenge = "We could not confirm this device. Try again later or continue on the web."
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
    override val name = "Name"
    override val signUpTitle = "Create an account"
    override val signUpIntro = "Use at least 15 characters for the password, or 8 if you will turn on two-step verification."
    override val createAccount = "Create account"
    override val noAccount = "Create an account"
    override val forgotPassword = "Forgot your password?"
    override val forgotTitle = "Reset your password"
    override val forgotIntro = "We will email you a link to choose a new password."
    override val sendLink = "Send link"
    override val magicLink = "Email me a sign-in link"
    override val magicTitle = "Sign in with a link"
    override val magicIntro = "We will email you a link that signs you in on this device."
    override val checkEmailTitle = "Check your email"
    override val checkEmailBack = "Back to sign in"
    override val resetTitle = "Choose a new password"
    override val resetIntro = "You will sign in again on every device."
    override val newPassword = "New password"
    override val savePassword = "Save password"
    override val emailConfirmed = "Your address is confirmed. Sign in to continue."
    override val passwordChanged = "Your password is changed. Sign in with the new one."
    override val linkInvalid = "That link has expired or was opened on another device. Ask for a new one here."
    override val providerRefused = "Signing in with that provider was cancelled."
    override val passkeySignIn = "Sign in with a passkey"
    override val stepUpTitle = "Confirm it's you"
    override val stepUpIntro = "Type your password to continue."
    override val confirm = "Confirm"
    override val security = "Security"
    override val passkeys = "Passkeys"
    override val addPasskey = "Add a passkey"
    override val noPasskeys = "You have no passkeys yet."
    override val removePasskey = "Remove passkey"
    override val passkeyAdded = "Passkey added"
    override val passkeyName = "This device"
    override val profile = "Profile"
    override val emailLanguage = "Email language"
    override val saved = "Saved"
    override val changePassword = "Change password"
    override val currentPassword = "Current password"
    override val passwordUpdated = "Password changed"
    override val twoFactor = "Two-step verification"
    override val on = "On"
    override val off = "Off"
    override val twoFactorIntro = "Ask for a code from an authenticator app when you sign in."
    override val setUp = "Set up"
    override val openAuthenticator = "Open in authenticator app"
    override val setupKey = "Setup key"
    override val setupIntro = "Add this account to your authenticator app, then type the code it shows."
    override val turnOn = "Turn on"
    override val turnOff = "Turn off"
    override val turnOffTitle = "Turn off two-step verification?"
    override val turnOffBody = "Signing in will only need your password, and your other devices are signed out."
    override val recoveryCodes = "Recovery codes"
    override val recoveryIntro =
        "Keep these codes somewhere safe. Each one signs you in once if you lose your authenticator. They are not shown again."
    override val copy = "Copy"
    override val copied = "Copied"
    override val done = "Done"
    override val securityLog = "Security log"
    override val noEvents = "No activity yet."
    override val organization = "Organization"
    override val organizations = "Organizations"
    override val personal = "Personal"
    override val newOrganization = "New organization"
    override val organizationName = "Name"
    override val create = "Create"
    override val general = "General"
    override val requireMfa = "Require two-step verification"
    override val requireMfaHint = "Members without it cannot open the organization."
    override val deleteOrganization = "Delete organization"
    override val deleteOrganizationTitle = "Delete this organization?"
    override val deleteOrganizationBody = "Its members lose access and its data is deleted. This cannot be undone."
    override val members = "Members"
    override val changeRole = "Change role"
    override val removeMember = "Remove from organization"
    override val removeMemberTitle = "Remove this member?"
    override val removeMemberBody = "They lose access to the organization straight away."
    override val remove = "Remove"
    override val invitations = "Invitations"
    override val invite = "Invite someone"
    override val role = "Role"
    override val sendInvitation = "Send invitation"
    override val invitationSent = "Invitation sent"
    override val noInvitations = "No pending invitations."
    override val revokeInvitation = "Revoke invitation"
    override val invitationAccepted = "You have joined the organization"
    override val invitationWrongAccount = "This invitation is for another email address. Sign in with that account to accept it."
    override val moreOnWeb = "Roles, API keys and audit log"
    override val moreOnWebHint = "Opens the web app."
    override val yourData = "Your data"
    override val privacyChoices = "Privacy choices"
    override val privacyIntro = "Choose what we may use your data for. You can change it at any time."
    override val exportData = "Export your data"
    override val exportIntro =
        "Get a copy of your personal data as a JSON file. It is ready in a few minutes and can be downloaded for 7 days."
    override val exportOrganization = "Export organization data"
    override val exportOrganizationIntro =
        "A machine-readable copy of everything this organization stores, to keep or to move to another service."
    override val requestExport = "Request a copy"
    override val exportRequested = "Copy requested"
    override val noExports = "You have not requested any copy."
    override val download = "Download"
    override val deleteAccount = "Delete account"
    override val deleteIntro =
        "Your account and personal data are deleted after a grace period, and you can cancel until then. Organizations you own need another owner or must be deleted first."
    override val deleteTitle = "Delete your account?"
    override val deleteBody = "Your account is deleted at the end of the grace period. You can cancel it until then."
    override val deleteInProgress = "Your account is being deleted."
    override val cancelDeletion = "Keep my account"
    override val plan = "Plan"
    override val free = "Free"
    override val features = "Features"
    override val limits = "Limits"
    override val managePlan = "Manage plan"
    override val upgradeNeeded = "This is not included in your organization's plan."
    override val legalBefore = "By creating an account you accept the "
    override val legalTerms = "terms of use"
    override val legalBetween = " and the "
    override val legalPrivacy = "privacy policy"
    override val legalAfter = "."
    override val notificationChannel = "Account updates"
    override val notifications = mapOf("privacy.export_ready" to "Your data export is ready to download.")
    override val notifyWhenReady = "Get a notification when your copy is ready."
    override val notifyMe = "Notify me"

    override fun checkEmailText(email: String) = "If $email has an account, we have sent a link to it. It works for 15 minutes."

    override fun continueWith(provider: String) = "Continue with ${provider.replaceFirstChar { it.uppercase() }}"

    override fun deleteScheduled(date: String) = "Your account will be deleted on $date."

    override fun renews(date: String) = "Renews on $date"

    override val purposes = PURPOSES

    override val exportStatuses = EXPORTS

    override val subscriptionStatuses = SUBSCRIPTIONS

    override fun expires(date: String) = "Expires $date"

    override fun event(action: String) = EVENTS[action] ?: action

    override fun tooManyAttempts(seconds: Long) = "Too many attempts. Try again in ${minutes(seconds)} min."

    override fun failed(reference: String?) = "Something went wrong." + reference?.let { " Reference: $it" }.orEmpty()

    override fun deviceCount(count: Int) = if (count == 1) "1 device" else "$count devices"

    override fun lastActive(date: String) = "Last active $date"
}

internal fun minutes(seconds: Long): Long = (seconds + SECONDS_PER_MINUTE - 1) / SECONDS_PER_MINUTE

private const val SECONDS_PER_MINUTE = 60

private val EVENTS =
    mapOf(
        "identity.login" to "Signed in",
        "identity.login_failed" to "Failed sign-in",
        "identity.logout" to "Signed out",
        "identity.signup" to "Account created",
        "identity.password_changed" to "Password changed",
        "identity.password_reset" to "Password reset",
        "identity.totp_enabled" to "Two-step verification turned on",
        "identity.totp_disabled" to "Two-step verification turned off",
        "identity.recovery_code_used" to "Recovery code used",
        "identity.session_revoked" to "Device signed out",
        "identity.passkey_added" to "Passkey added",
        "identity.passkey_removed" to "Passkey removed",
        "identity.provider_linked" to "Provider linked",
        "identity.provider_unlinked" to "Provider unlinked",
    )

private val PURPOSES =
    mapOf(
        "marketing_email" to "Marketing emails",
        "product_analytics" to "Product analytics",
        "personalized_ads" to "Personalized ads",
    )

private val EXPORTS = mapOf("pending" to "Preparing", "ready" to "Ready", "expired" to "Expired", "failed" to "Failed")

private val SUBSCRIPTIONS =
    mapOf("active" to "Active", "trialing" to "Trial", "past_due" to "Payment due", "paused" to "Paused", "canceled" to "Cancelled")
