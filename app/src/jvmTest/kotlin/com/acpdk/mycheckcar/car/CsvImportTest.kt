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
