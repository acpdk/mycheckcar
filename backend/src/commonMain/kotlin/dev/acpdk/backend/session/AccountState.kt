package dev.acpdk.backend.session

import dev.acpdk.backend.api.Me

public sealed interface AccountState {
    public data object Checking : AccountState

    public data object SignedOut : AccountState

    public data object SecondFactor : AccountState

    public data object Unreachable : AccountState

    public data class ResetPassword(val token: String) : AccountState

    public data class SignedIn(val me: Me) : AccountState
}
