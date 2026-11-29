package com.acpdk.mycheckcar.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal class NoteModel(
    private val store: NotesStore,
    id: NoteId?,
) : ViewModel() {
    private val current = MutableStateFlow(NoteState(id, "", "", loading = id != null))
    private val saving = Mutex()
    private var pending: Job? = null
    val state: StateFlow<NoteState> = current.asStateFlow()

    init {
        if (id != null) {
            viewModelScope.launch {
                val note = store.note(id).first()
                current.value = NoteState(note?.id, note?.title.orEmpty(), note?.body.orEmpty(), loading = false)
            }
        }
    }

    fun title(value: String) = edit { it.copy(title = value) }

    fun body(value: String) = edit { it.copy(body = value) }

    fun close(then: () -> Unit) {
        pending?.cancel()
        viewModelScope.launch {
            save()
            then()
        }
    }

    fun delete(then: (Note?) -> Unit) {
        pending?.cancel()
        viewModelScope.launch {
            val id = saving.withLock { current.value.id }
            then(id?.let { store.delete(it) })
        }
    }

    private fun edit(change: (NoteState) -> NoteState) {
        current.update(change)
        pending?.cancel()
        pending =
            viewModelScope.launch {
                delay(SAVE_DELAY)
                save()
            }
    }

    private suspend fun save() =
        saving.withLock {
            val note = current.value
            when {
                note.loading -> Unit
                note.id != null -> store.update(note.id, note.title, note.body)
                note.title.isNotBlank() || note.body.isNotBlank() -> {
                    val id = store.create(note.title, note.body)
                    current.update { it.copy(id = id) }
                }
            }
        }

    private companion object {
        const val SAVE_DELAY = 400L
    }
}
