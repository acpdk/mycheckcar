package com.acpdk.mycheckcar.community

import com.acpdk.mycheckcar.TODAY
import com.acpdk.mycheckcar.car.Day
import com.acpdk.mycheckcar.car.EntryId
import com.acpdk.mycheckcar.car.VehicleId
import com.acpdk.mycheckcar.garage.GarageStore
import com.acpdk.mycheckcar.testGraph
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class CommunityTest {
    private val today = Day(TODAY)

    private suspend fun GarageStore.seed(): VehicleId {
        val car = save(leon.copy(id = VehicleId(GarageStore.NEW)))
        save(fill(0, Day.of(2026, 10, 1), 10_000, 40, 6000).copy(id = EntryId(GarageStore.NEW), vehicle = car))
        save(fill(0, Day.of(2026, 10, 20), 10_800, 44, 6600).copy(id = EntryId(GarageStore.NEW), vehicle = car))
        save(service(0, Day.of(2026, 6, 1), 9_000, 12_000).copy(id = EntryId(GarageStore.NEW), vehicle = car))
        return car
    }

    @Test
    fun eachReportIsSentOnceWithAStableIdAndResentWhenItChanges() =
        runBlocking {
            val server = FakeServer()
            val graph = testGraph(community = server)
            val community = assertNotNull(graph.community)
            val car = graph.store.seed()
            community.sync()
            val first = server.reports()
            assertEquals(setOf("fuel", "service", "interval"), first.map { it.string("kind") }.toSet())
            assertEquals(3, first.size)
            assertTrue(first.all { it.string("id")!!.matches(Regex("[0-9a-f-]{36}")) })

            community.sync()
            assertEquals(first.size, server.reports().size)

            graph.store.save(fill(0, Day.of(2026, 10, 30), 11_300, 30, 4500).copy(id = EntryId(GarageStore.NEW), vehicle = car))
            community.sync()
            val resent = server.reports().drop(first.size)
            val fuelId = first.first { it.string("kind") == "fuel" }.string("id")
            assertEquals(listOf(fuelId), resent.filter { it.string("kind") == "fuel" }.map { it.string("id") })
            assertTrue(resent.none { it.string("kind") == "service" })
            assertTrue(resent.none { it.string("kind") == "interval" })
        }

    @Test
    fun aRefusedBatchIsRetriedOnTheNextSync() =
        runBlocking {
            val server = FakeServer().apply { status = 500 }
            val graph = testGraph(community = server)
            val community = assertNotNull(graph.community)
            graph.store.seed()
            community.sync()
            server.status = CommunityApi.ACCEPTED
            community.sync()
            assertEquals(2, server.batches.size)
            assertEquals(server.reports().take(3).map { it.string("id") }, server.reports().drop(3).map { it.string("id") })
        }

    @Test
    fun knowledgeIsFetchedOnceADayAndKeptWhenUnchanged() =
        runBlocking {
            val server = FakeServer(KNOWLEDGE)
            val graph = testGraph(community = server)
            val community = graph.community!!
            community.sync()
            community.sync()
            assertEquals(1, server.fetches)
            assertEquals(5.4, community.knowledge.value?.peers(leon, today, "ES")?.consumption?.spread?.middle)
        }
}
