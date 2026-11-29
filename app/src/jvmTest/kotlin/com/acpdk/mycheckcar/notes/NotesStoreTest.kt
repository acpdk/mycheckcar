package com.acpdk.mycheckcar.notes

import com.acpdk.mycheckcar.AppDatabase
import com.acpdk.mycheckcar.memoryDriver
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NotesStoreTest {
    private var clock = 0L
    private val dispatcher = StandardTestDispatcher()
    private val store = NotesStore(AppDatabase(memoryDriver()).noteQueries, dispatcher) { ++clock }

    @Test
    fun listsNotesMostRecentlyEditedFirst() =
        runTest(dispatcher) {
            val first = store.create("First", "")
            store.create("Second", "")
            store.update(first, "First, edited", "")
            assertEquals(listOf("First, edited", "Second"), store.notes.first().map { it.title })
        }

    @Test
    fun deleteReturnsTheNoteAndRestorePutsItBack() =
        runTest(dispatcher) {
            val id = store.create("Groceries", "Milk")
            val deleted = store.delete(id)
            assertNull(store.note(id).first())
            store.restore(requireNotNull(deleted))
            assertEquals(deleted, store.note(id).first())
        }

    @Test
    fun deletingAMissingNoteReturnsNothing() =
        runTest(dispatcher) {
            assertNull(store.delete(NoteId(42)))
        }
}
