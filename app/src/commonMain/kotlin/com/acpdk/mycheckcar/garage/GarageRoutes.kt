package com.acpdk.mycheckcar.garage

import dev.acpdk.core.navigation.Route
import kotlinx.serialization.Serializable

@Serializable
internal data object VehiclesRoute : Route

@Serializable
internal data class VehicleRoute(val id: Long? = null) : Route
