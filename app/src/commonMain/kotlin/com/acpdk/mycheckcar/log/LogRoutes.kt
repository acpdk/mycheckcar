package com.acpdk.mycheckcar.log

import dev.acpdk.core.navigation.Route
import kotlinx.serialization.Serializable

@Serializable
internal data object LogRoute : Route

@Serializable
internal data class EntryRoute(val id: Long? = null, val kind: String? = null, val electric: Boolean = false) : Route

@Serializable
internal data object CategoriesRoute : Route
