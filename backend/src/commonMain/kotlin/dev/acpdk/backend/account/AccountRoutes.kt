package dev.acpdk.backend.account

import dev.acpdk.core.navigation.Route
import kotlinx.serialization.Serializable

@Serializable
internal data object ProfileRoute : Route

@Serializable
internal data object PasswordRoute : Route

@Serializable
internal data object TwoFactorRoute : Route

@Serializable
internal data object SecurityLogRoute : Route
