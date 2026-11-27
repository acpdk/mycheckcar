package dev.acpdk.backend.orgs

import dev.acpdk.core.navigation.Route
import kotlinx.serialization.Serializable

@Serializable
internal data object OrganizationsRoute : Route

@Serializable
internal data object OrgGeneralRoute : Route

@Serializable
internal data object MembersRoute : Route

@Serializable
internal data object InvitationsRoute : Route

@Serializable
internal data object InviteRoute : Route
