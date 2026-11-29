package com.acpdk.mycheckcar.notes

import com.acpdk.mycheckcar.AppDatabase
import com.acpdk.mycheckcar.memoryDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class NoteModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val store = NotesStore(AppDatabase(memoryDriver()).noteQueries, dispatcher) { 1L }

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun model(id: NoteId? = null) = NoteModel(store, id)

    @Test
    fun editsAreSavedAfterAPause() =
        runTest(dispatcher) {
            val model = model()
            model.title("Groceries")
            advanceTimeBy(100)
            assertTrue(store.notes.first().isEmpty())
            advanceTimeBy(500)
            assertEquals(listOf("Groceries"), store.notes.first().map { it.title })
        }

    @Test
    fun closingSavesAtOnceAndOnlyOnce() =
        runTest(dispatcher) {
            val model = model()
            model.title("Groceries")
            var closed = false
            model.close { closed = true }
            advanceUntilIdle()
            assertTrue(closed)
            assertEquals(1, store.notes.first().size)
        }

    @Test
    fun anEmptyDraftIsNotStored() =
        runTest(dispatcher) {
            model().close {}
            advanceUntilIdle()
            assertTrue(store.notes.first().isEmpty())
        }

    @Test
    fun deletingRemovesTheNoteAndReturnsItForUndo() =
        runTest(dispatcher) {
            val id = store.create("Groceries", "Milk")
            val model = model(id)
            advanceUntilIdle()
            var deleted: Note? = null
            model.delete { deleted = it }
            advanceUntilIdle()
            assertTrue(store.notes.first().isEmpty())
            assertEquals("Groceries", deleted?.title)
        }
}
