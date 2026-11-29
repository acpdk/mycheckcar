package com.acpdk.mycheckcar.community

import com.acpdk.mycheckcar.AppDatabase
import com.acpdk.mycheckcar.car.Day
import com.acpdk.mycheckcar.garage.GarageStore
import dev.acpdk.core.storage.PreferenceKey
import dev.acpdk.core.storage.Preferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

public class Community(
    database: AppDatabase,
    private val store: GarageStore,
    private val preferences: Preferences,
    private val api: CommunityApi,
    private val io: CoroutineContext,
    public val country: () -> String?,
) {
    private val shared = database.sharedQueries
    private val cached = MutableStateFlow<Knowledge?>(null)

    public val enabled: Flow<Boolean> = preferences.value(ENABLED)

    public val knowledge: StateFlow<Knowledge?> = cached.asStateFlow()

    public suspend fun enable(on: Boolean): Unit = preferences.set(ENABLED, on)

    public suspend fun sync() {
        if (cached.value == null) cached.value = Knowledge.parse(preferences.value(BODY).first())
        val today = store.today()
        val drafts = Reports.build(store.allVehicles.first(), store.allEntries.first(), today, country())
        withContext(io) { record(drafts, today) }
        send(today)
        refresh(today)
    }

    @OptIn(ExperimentalUuidApi::class)
    private fun record(drafts: List<Draft>, today: Day) {
        val known = shared.all().executeAsList().associateBy { it.key }
        shared.transaction {
            drafts.forEach { draft ->
                val row = known[draft.key]
                when {
                    row == null -> shared.insert(draft.key, Uuid.random().toString(), draft.payload)
                    row.payload == draft.payload -> Unit
                    draft.open && row.sent == 1L && row.sent_month == today.monthIndex.toLong() -> Unit
                    else -> shared.change(draft.payload, draft.key)
                }
            }
        }
    }

    private suspend fun send(today: Day) {
        while (true) {
            val batch = withContext(io) { shared.pending(Reports.BATCH.toLong()).executeAsList() }
            if (batch.isEmpty()) return
            if (api.report(Reports.batch(batch.map { it.id to it.payload })) != CommunityApi.ACCEPTED) return
            withContext(io) { shared.transaction { batch.forEach { shared.markSent(today.monthIndex.toLong(), it.key) } } }
        }
    }

    private suspend fun refresh(today: Day) {
        if (cached.value != null && preferences.value(FETCHED).first() == today.epochDay) return
        val fetched = api.knowledge(preferences.value(ETAG).first().ifEmpty { null })
        val fresh = fetched.body?.takeIf { fetched.status == CommunityApi.OK }?.let { body -> Knowledge.parse(body)?.let { body to it } }
        if (fresh != null) {
            cached.value = fresh.second
            preferences.set(BODY, fresh.first)
            preferences.set(ETAG, fetched.etag.orEmpty())
        }
        if (fresh != null || fetched.status == CommunityApi.NOT_MODIFIED || fetched.status == CommunityApi.NOTHING_YET) {
            preferences.set(FETCHED, today.epochDay)
        }
    }

    private companion object {
        val ENABLED = PreferenceKey("community.share", false, { it.toString() }, { it.toBooleanStrictOrNull() })
        val BODY = PreferenceKey("community.knowledge", "", { it }, { it })
        val ETAG = PreferenceKey("community.etag", "", { it }, { it })
        val FETCHED = PreferenceKey("community.fetched", 0L, { it.toString() }, { it.toLongOrNull() })
    }
}
