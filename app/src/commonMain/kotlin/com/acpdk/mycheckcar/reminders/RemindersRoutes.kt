package com.acpdk.mycheckcar.reminders

import dev.acpdk.core.navigation.Route
import kotlinx.serialization.Serializable

@Serializable
internal data object RemindersRoute : Route

@Serializable
internal data class ReminderRoute(val id: Long? = null) : Route
