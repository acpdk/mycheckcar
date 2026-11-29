package com.acpdk.mycheckcar.notes

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.acpdk.mycheckcar.data.NoteQueries
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

public class NotesStore(
    private val queries: NoteQueries,
    private val io: CoroutineContext,
    private val now: () -> Long,
) {
    public val notes: Flow<List<Note>> = queries.all(::note).asFlow().mapToList(io)

    public fun note(id: NoteId): Flow<Note?> = queries.byId(id.value, ::note).asFlow().mapToOneOrNull(io)

    public suspend fun create(title: String, body: String): NoteId =
        withContext(io) {
            queries.transactionWithResult {
                queries.insert(title, body, now())
                NoteId(queries.lastId().executeAsOne())
            }
        }

    public suspend fun update(id: NoteId, title: String, body: String): Unit =
        withContext(io) { queries.update(title, body, now(), id.value) }

    public suspend fun delete(id: NoteId): Note? =
        withContext(io) {
            queries.transactionWithResult {
                queries.byId(id.value, ::note).executeAsOneOrNull().also { queries.delete(id.value) }
            }
        }

    public suspend fun restore(note: Note): Unit =
        withContext(io) { queries.restore(note.id.value, note.title, note.body, note.updatedAt) }

    private fun note(id: Long, title: String, body: String, updatedAt: Long) = Note(NoteId(id), title, body, updatedAt)
}
