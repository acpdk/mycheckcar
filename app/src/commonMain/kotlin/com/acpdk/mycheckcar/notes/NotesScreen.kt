package com.acpdk.mycheckcar.notes

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.acpdk.mycheckcar.messages.productMessages
import dev.acpdk.core.Load
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.core.shell.LocalBrand
import dev.acpdk.core.shell.PrimaryAction
import dev.acpdk.core.shell.ViewFrame
import dev.acpdk.kit.DkIcons
import dev.acpdk.kit.DkSpace
import dev.acpdk.kit.Empty
import dev.acpdk.kit.Loading
import dev.acpdk.kit.Panel
import dev.acpdk.kit.RowItem

@Composable
internal fun NotesScreen(model: NotesModel, navigator: Navigator) {
    val messages = productMessages()
    val state by model.state.collectAsState()
    ViewFrame(NotesRoute, primary = PrimaryAction(messages.noteNew, DkIcons.Plus) { navigator.open(NoteRoute()) }) {
        when (val notes = state) {
            Load.Loading -> Loading(modifier = Modifier.padding(DkSpace.s5))
            is Load.Failed -> throw notes.error
            is Load.Ready ->
                if (notes.value.isEmpty()) {
                    Empty(messages.notesEmptyTitle, messages.notesEmptyText, brand = LocalBrand.current)
                } else {
                    NoteList(notes.value, messages.noteUntitled) { navigator.open(NoteRoute(it.value)) }
                }
        }
    }
}

@Composable
private fun NoteList(notes: List<Note>, untitled: String, onOpen: (NoteId) -> Unit) =
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(DkSpace.s4, DkSpace.s4, DkSpace.s4, LIST_BOTTOM)) {
        items(notes, key = { it.id.value }) { note ->
            Panel(Modifier.padding(bottom = DkSpace.s2)) {
                RowItem(
                    note.title.ifBlank { untitled },
                    sub = note.body.lineSequence().firstOrNull { it.isNotBlank() },
                    onClick = { onOpen(note.id) },
                )
            }
        }
    }

private val LIST_BOTTOM = 96.dp
