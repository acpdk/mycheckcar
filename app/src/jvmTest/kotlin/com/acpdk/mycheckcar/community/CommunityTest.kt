package com.acpdk.mycheckcar.community

import com.acpdk.mycheckcar.AppDatabase
import com.acpdk.mycheckcar.TODAY
import com.acpdk.mycheckcar.car.Day
import com.acpdk.mycheckcar.car.EntryId
import com.acpdk.mycheckcar.car.VehicleId
import com.acpdk.mycheckcar.garage.GarageStore
import com.acpdk.mycheckcar.memoryDriver
import com.acpdk.mycheckcar.testGraph
import dev.acpdk.core.storage.PreferenceKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CommunityTest {
    private var day = Day(TODAY)
    private val server = FakeServer()
    private val driver = memoryDriver()
    private val graph = testGraph(driver = driver)
    private val community =
        Community(AppDatabase(driver), graph.store, graph.preferences, server, Dispatchers.IO, today = { day }, country = { "ES" })

    private suspend fun seed(): VehicleId {
        val store = graph.store
        val car = store.save(leon.copy(id = VehicleId(GarageStore.NEW)))
        store.save(fill(0, Day.of(2026, 10, 1), 10_000, 40, 6000).copy(id = EntryId(GarageStore.NEW), vehicle = car))
        store.save(fill(0, Day.of(2026, 10, 20), 10_800, 44, 6600).copy(id = EntryId(GarageStore.NEW), vehicle = car))
        store.save(service(0, Day.of(2026, 6, 1), 9_000, 12_000).copy(id = EntryId(GarageStore.NEW), vehicle = car))
        return car
    }

    @Test
    fun nothingIsSentWithoutConsent() =
        runBlocking {
            seed()
            community.sync()
            assertTrue(server.batches.isEmpty())
            assertEquals(0L, community.pending.first())
        }

    @Test
    fun reportsGoOutOnceADayWithStableIds() =
        runBlocking {
            val car = seed()
            community.enable(true)
            community.sync()
            val first = server.reports()
            assertEquals(setOf("fuel", "service", "interval"), first.map { it.string("kind") }.toSet())
            assertTrue(first.all { it.string("id")!!.matches(Regex("[0-9a-f-]{36}")) })
            assertEquals(server.batches.last(), community.lastBatch.first())
            assertEquals(Community.CONSENT_VERSION, (Json.parse(server.batches.last()) as Json.Obj).obj("client")?.long("consent"))

            graph.store.save(fill(0, Day.of(2026, 10, 30), 11_300, 30, 4500).copy(id = EntryId(GarageStore.NEW), vehicle = car))
            community.sync()
            assertEquals(first.size, server.reports().size)

            day = day.plusDays(1)
            community.sync()
            val resent = server.reports().drop(first.size)
            val fuelId = first.first { it.string("kind") == "fuel" }.string("id")
            assertEquals(listOf(fuelId), resent.map { it.string("id") })
        }

    @Test
    fun anOlderConsentStopsSharingUntilAcceptedAgain() =
        runBlocking {
            seed()
            community.enable(true)
            graph.preferences.set(PreferenceKey("community.consent", 0L, { it.toString() }, { it.toLongOrNull() }), 1L)
            community.sync()
            assertFalse(community.enabled.first())
            assertTrue(server.batches.isEmpty())
            community.enable(true)
            community.sync()
            assertTrue(server.batches.isNotEmpty())
        }

    @Test
    fun turningSharingOffDeletesWhatIsWaiting() =
        runBlocking {
            seed()
            server.status = 500
            community.enable(true)
            community.sync()
            assertEquals(4L, community.pending.first())
            community.enable(false)
            assertEquals(0L, community.pending.first())
            assertFalse(community.enabled.first())
        }

    @Test
    fun aRefusedBatchIsRetriedLater() =
        runBlocking {
            seed()
            server.status = 500
            community.enable(true)
            community.sync()
            server.status = CommunityApi.ACCEPTED
            community.sync()
            assertEquals(2, server.batches.size)
            assertEquals(server.reports().take(4).map { it.string("id") }, server.reports().drop(4).map { it.string("id") })
        }

    @Test
    fun knowledgeIsDownloadedOnceADayEvenWithoutSharing() =
        runBlocking {
            server.knowledge = KNOWLEDGE
            community.sync()
            community.sync()
            assertEquals(1, server.fetches)
            assertTrue(server.batches.isEmpty())
            assertEquals(5.4, community.knowledge.value?.peers(leon, day, "ES")?.consumption?.spread?.middle)
            day = day.plusDays(1)
            community.sync()
            assertEquals("v1", server.lastEtag)
        }

    @Test
    fun deletingEverythingForgetsConsentAndReports() =
        runBlocking {
            seed()
            server.knowledge = KNOWLEDGE
            community.enable(true)
            community.sync()
            community.deleteAll()
            assertFalse(community.enabled.first())
            assertEquals("", community.lastBatch.first())
            assertEquals(null, community.knowledge.value)
        }
}
