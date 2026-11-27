package dev.acpdk.backend.session

import dev.acpdk.net.Problem

public sealed interface Notice {
    public data object EmailConfirmed : Notice

    public data object PasswordChanged : Notice

    public data object InvitationAccepted : Notice

    public data class Failed(val problem: Problem) : Notice
}
