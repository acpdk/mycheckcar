package dev.acpdk.backend.privacy

import dev.acpdk.core.navigation.Route
import kotlinx.serialization.Serializable

@Serializable
internal data object ConsentsRoute : Route

@Serializable
internal data object ExportsRoute : Route

@Serializable
internal data object OrgExportsRoute : Route

@Serializable
internal data object DeleteAccountRoute : Route
