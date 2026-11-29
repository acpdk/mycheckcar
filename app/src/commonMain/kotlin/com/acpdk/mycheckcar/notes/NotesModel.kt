package com.acpdk.mycheckcar.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.acpdk.core.Load
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

internal class NotesModel(store: NotesStore) : ViewModel() {
    val state: StateFlow<Load<List<Note>>> =
        store.notes
            .map { Load.Ready(it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), Load.Loading)

    private companion object {
        const val STOP_TIMEOUT = 5_000L
    }
}
