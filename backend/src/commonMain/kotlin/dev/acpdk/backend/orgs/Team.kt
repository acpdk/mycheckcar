package dev.acpdk.backend.orgs

import dev.acpdk.backend.api.MemberInfo
import dev.acpdk.backend.api.Role

internal class Team(val members: List<MemberInfo>, val roles: List<Role>)
