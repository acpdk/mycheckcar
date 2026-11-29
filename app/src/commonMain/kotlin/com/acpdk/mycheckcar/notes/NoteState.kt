package com.acpdk.mycheckcar.notes

internal data class NoteState(
    val id: NoteId?,
    val title: String,
    val body: String,
    val loading: Boolean,
)
