package com.acpdk.mycheckcar.car

import com.acpdk.mycheckcar.testGraph
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class CsvImportTest {
    private val leon = Vehicle(VehicleId(1), "León", "Seat", "Leon", 2016, "1234ABC", Fuel.Diesel, "EUR", false)

    @Test
    fun anExportImportsBackIntoAnEmptyPhone() =
        runBlocking {
            val entries =
                listOf(
                    sample(1, 1000, 40_000).copy(note = "=cmd, \"x\"\nsecond line"),
                    sample(2, 1600, 38_500, full = false, missed = true),
                    sample(3, 2000, null, kind = EntryKind.Service, cents = 18_900, category = "oil_change"),
                )
            val csv = "﻿" + Csv.export(listOf(leon), entries)
            val graph = testGraph()
            assertEquals(3, graph.store.import(Csv.import(csv)))
            val vehicle = graph.store.allVehicles.first().single()
            assertEquals(leon.copy(id = vehicle.id), vehicle)
            val imported = graph.store.allEntries.first().sortedBy { it.odometer }
            assertEquals(entries.map { it.copy(id = EntryId(0), vehicle = vehicle.id) }, imported.map { it.copy(id = EntryId(0)) })
        }

    @Test
    fun importingTwiceAddsNothing() =
        runBlocking {
            val csv = Csv.export(listOf(leon), listOf(sample(1, 1000, 40_000)))
            val graph = testGraph()
            assertEquals(1, graph.store.import(Csv.import(csv)))
            assertEquals(0, graph.store.import(Csv.import(csv)))
            assertEquals(1, graph.store.allVehicles.first().size)
        }

    @Test
    fun entriesThatLookAlikeAreAllRestored() =
        runBlocking {
            val toll = sample(1, 1000, null, kind = EntryKind.Expense, cents = 200, category = "tolls")
            val entries = listOf(toll, toll.copy(id = EntryId(2)), toll.copy(id = EntryId(3), category = "parking", note = "centre"))
            val rows = Csv.import(Csv.export(listOf(leon), entries))
            val graph = testGraph()
            assertEquals(3, graph.store.import(rows))
            assertEquals(listOf("parking", "tolls", "tolls"), graph.store.allEntries.first().mapNotNull { it.category }.sorted())
            assertEquals(0, graph.store.import(rows))
        }

    @Test
    fun onlyTheEntryMissingFromThePhoneIsAdded() =
        runBlocking {
            val toll = sample(1, 1000, null, kind = EntryKind.Expense, cents = 200, category = "tolls")
            val parking = toll.copy(id = EntryId(2), category = "parking")
            val graph = testGraph()
            graph.store.import(Csv.import(Csv.export(listOf(leon), listOf(toll))))
            val both = Csv.export(listOf(leon), listOf(parking.copy(id = EntryId(1)), toll.copy(id = EntryId(2))))
            assertEquals(1, graph.store.import(Csv.import(both)))
            assertEquals(listOf("parking", "tolls"), graph.store.allEntries.first().mapNotNull { it.category }.sorted())
        }

    @Test
    fun anEntryEditedOnThePhoneIsNotDuplicated() =
        runBlocking {
            val rows = Csv.import(Csv.export(listOf(leon), listOf(sample(1, 1000, 40_000))))
            val graph = testGraph()
            graph.store.import(rows)
            graph.store.save(graph.store.allEntries.first().single().copy(note = "motorway"))
            assertEquals(0, graph.store.import(rows))
        }

    @Test
    fun aFileCutShortIsRejected() {
        val csv = Csv.export(listOf(leon), listOf(sample(1, 1000, 40_000), sample(2, 1600, 38_500).copy(note = "a, b")))
        val lastRow = csv.trimEnd().lastIndexOf("\r\n") + 2
        val note = csv.lastIndexOf("\"a, b\"")
        (lastRow + 1..note + "\"a, b\"".length).forEach { end ->
            assertEquals(3, assertFailsWith<Csv.Invalid>("cut at $end") { Csv.import(csv.take(end)) }.line)
        }
        assertEquals(2, Csv.import(csv.trimEnd()).size)
    }

    @Test
    fun anUnclosedQuoteIsRejectedInsteadOfSwallowingTheRest() {
        val csv = "vehicle,date,kind,amount,note\nLeón,2026-01-02,expense,1,\"5\nLeón,2026-01-03,expense,2,\n"
        assertEquals(2, assertFailsWith<Csv.Invalid> { Csv.import(csv) }.line)
    }

    @Test
    fun quotesInsideAHandWrittenNoteKeepEveryRow() {
        val rows = "vehicle,date,kind,amount,note\nLeón,2026-01-02,expense,1,17\" tyre\nLeón,2026-01-03,expense,2,18\" tyre\n  "
        assertEquals(listOf("17\" tyre", "18\" tyre"), Csv.import(rows).map { it.entry.note })
        val broken = "vehicle,date,kind,amount,note\nLeón,2026-01-02,expense,1,\"5 a\nLeón,2026-01-03,expense,2,\"6 b\n"
        assertEquals(2, assertFailsWith<Csv.Invalid> { Csv.import(broken) }.line)
    }

    @Test
    fun flagsAreReadInAnyCaseAndACutOneIsRejected() {
        val csv = Csv.export(listOf(leon), listOf(sample(1, 1000, 40_000, full = false).copy(electric = true)))
        val shouted = Csv.import(csv.replace("true", "TRUE").replace("false", "FALSE")).single().entry
        assertEquals(listOf(false, false, true), listOf(shouted.fullTank, shouted.missedPrevious, shouted.electric))
        assertEquals(2, assertFailsWith<Csv.Invalid> { Csv.import(csv.trimEnd().dropLast(1)) }.line)
    }

    @Test
    fun entriesThatDifferOnlyInTheFullTankMatchTheirOwnRow() =
        runBlocking {
            val full = sample(1, 1000, 40_000)
            val graph = testGraph()
            graph.store.import(Csv.import(Csv.export(listOf(leon), listOf(full))))
            val both = Csv.export(listOf(leon), listOf(full.copy(fullTank = false), full.copy(id = EntryId(2))))
            assertEquals(1, graph.store.import(Csv.import(both)))
            assertEquals(listOf(false, true), graph.store.allEntries.first().map { it.fullTank }.sorted())
        }

    @Test
    fun aBrokenRowNamesItsLine() {
        val csv = Csv.HEADER.joinToString(",") + "\r\nLeón,,,,2026-13-40,refuel,,,1,EUR,,,,,,\r\n"
        assertEquals(2, assertFailsWith<Csv.Invalid> { Csv.import(csv) }.line)
        assertFailsWith<Csv.Invalid> { Csv.import("name,price\r\nx,1\r\n") }
    }

    @Test
    fun deletingEverythingEmptiesTheStore() =
        runBlocking {
            val graph = testGraph()
            graph.store.import(Csv.import(Csv.export(listOf(leon), listOf(sample(1, 1000, 40_000)))))
            graph.deleteAll()
            assertEquals(emptyList(), graph.store.allVehicles.first())
            assertEquals(emptyList(), graph.store.allEntries.first())
        }
}
