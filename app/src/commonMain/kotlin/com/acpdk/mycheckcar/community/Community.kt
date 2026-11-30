package com.acpdk.mycheckcar.community

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOne
import com.acpdk.mycheckcar.AppDatabase
import com.acpdk.mycheckcar.car.Day
import com.acpdk.mycheckcar.garage.GarageStore
import dev.acpdk.core.storage.PreferenceKey
import dev.acpdk.core.storage.Preferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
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
    private val today: () -> Day = store.today,
    public val country: () -> String?,
    private val app: String? = null,
) {
    private val shared = database.sharedQueries
    private val cached = MutableStateFlow<Knowledge?>(null)

    public val enabled: Flow<Boolean> =
        combine(preferences.value(ENABLED), preferences.value(CONSENT)) { on, consent -> on && consent == CONSENT_VERSION }

    public val knowledge: StateFlow<Knowledge?> = cached.asStateFlow()

    public val pending: Flow<Long> = shared.countPending().asFlow().mapToOne(io)

    public val lastBatch: Flow<String> = preferences.value(LAST_BATCH)

    public suspend fun enable(on: Boolean) {
        preferences.set(ENABLED, on)
        if (on) {
            preferences.set(CONSENT, CONSENT_VERSION)
        } else {
            withContext(io) { shared.deletePending() }
        }
    }

    public suspend fun sync() {
        val day = today()
        if (enabled.first() && preferences.value(SENT).first() != day.epochDay) {
            val drafts = Reports.build(store.allVehicles.first(), store.allEntries.first(), day, country())
            withContext(io) { record(drafts, day) }
            if (send(day)) preferences.set(SENT, day.epochDay)
        }
        refresh(day)
    }

    public suspend fun deleteAll() {
        withContext(io) { shared.deleteAll() }
        listOf(ENABLED).forEach { preferences.set(it, false) }
        listOf(CONSENT, SENT, FETCHED).forEach { preferences.set(it, 0L) }
        listOf(BODY, ETAG, LAST_BATCH).forEach { preferences.set(it, "") }
        cached.value = null
    }

    @OptIn(ExperimentalUuidApi::class)
    private fun record(drafts: List<Draft>, day: Day) {
        val known = shared.all().executeAsList().associateBy { it.key }
        shared.transaction {
            drafts.forEach { draft ->
                val row = known[draft.key]
                when {
                    row == null -> shared.insert(draft.key, Uuid.random().toString(), draft.payload)
                    row.payload == draft.payload -> Unit
                    draft.open && row.sent == 1L && row.sent_month == day.monthIndex.toLong() -> Unit
                    else -> shared.change(draft.payload, draft.key)
                }
            }
        }
    }

    private suspend fun send(day: Day): Boolean {
        while (true) {
            val batch = withContext(io) { shared.pending(Reports.BATCH.toLong()).executeAsList() }
            if (batch.isEmpty()) return true
            val json = Reports.batch(batch.map { it.id to it.payload }, app, CONSENT_VERSION)
            if (api.report(json) != CommunityApi.ACCEPTED) return false
            preferences.set(LAST_BATCH, json)
            withContext(io) { shared.transaction { batch.forEach { shared.markSent(day.monthIndex.toLong(), it.key) } } }
        }
    }

    private suspend fun refresh(day: Day) {
        if (cached.value == null) cached.value = Knowledge.parse(preferences.value(BODY).first())
        if (preferences.value(FETCHED).first() == day.epochDay) return
        val fetched = api.knowledge(preferences.value(ETAG).first().ifEmpty { null })
        val fresh = fetched.body?.takeIf { fetched.status == CommunityApi.OK }?.let { body -> Knowledge.parse(body)?.let { body to it } }
        if (fresh != null) {
            cached.value = fresh.second
            preferences.set(BODY, fresh.first)
            preferences.set(ETAG, fetched.etag.orEmpty())
        }
        if (fresh != null || fetched.status == CommunityApi.NOT_MODIFIED || fetched.status == CommunityApi.NOTHING_YET) {
            preferences.set(FETCHED, day.epochDay)
        }
    }

    public companion object {
        /** Version of the sharing consent text. 2 adds statistics and anonymous datasets to the community figures. */
        public const val CONSENT_VERSION: Long = 2
        public const val KEEP_MONTHS: Int = 24
        public const val MIN_REPORTS: Int = 10
        private val ENABLED = PreferenceKey("community.share", false, { it.toString() }, { it.toBooleanStrictOrNull() })
        private val CONSENT = PreferenceKey("community.consent", 0L, { it.toString() }, { it.toLongOrNull() })
        private val SENT = PreferenceKey("community.sent", 0L, { it.toString() }, { it.toLongOrNull() })
        private val FETCHED = PreferenceKey("community.fetched", 0L, { it.toString() }, { it.toLongOrNull() })
        private val BODY = PreferenceKey("community.knowledge", "", { it }, { it })
        private val ETAG = PreferenceKey("community.etag", "", { it }, { it })
        private val LAST_BATCH = PreferenceKey("community.last", "", { it }, { it })
    }
}
