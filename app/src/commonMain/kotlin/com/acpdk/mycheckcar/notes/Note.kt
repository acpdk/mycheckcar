package com.acpdk.mycheckcar.notes

public data class Note(
    val id: NoteId,
    val title: String,
    val body: String,
    val updatedAt: Long,
)
