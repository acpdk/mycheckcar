package com.example.app.notes

internal data class NoteState(
    val id: NoteId?,
    val title: String,
    val body: String,
    val loading: Boolean,
)
