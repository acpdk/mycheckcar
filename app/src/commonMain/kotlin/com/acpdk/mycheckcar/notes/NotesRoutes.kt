package com.acpdk.mycheckcar.notes

import dev.acpdk.core.navigation.Route
import kotlinx.serialization.Serializable

@Serializable
internal data object NotesRoute : Route

@Serializable
internal data class NoteRoute(val id: Long? = null) : Route
