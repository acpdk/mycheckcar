package com.acpdk.mycheckcar.car

import kotlin.test.Test
import kotlin.test.assertEquals

class CsvTest {
    @Test
    fun exportsOneRowPerEntryAndNeutralisesFormulas() {
        val vehicle = Vehicle(VehicleId(1), "León", "Seat", "Leon", 2016, "1234ABC", Fuel.Diesel, "EUR", false)
        val csv = Csv.export(listOf(vehicle), listOf(sample(1, 1000, 40_000).copy(note = "=cmd, \"x\"")))
        val lines = csv.split("\r\n")
        assertEquals(Csv.HEADER.joinToString(","), lines[0])
        val note = "\"'=cmd, \"\"x\"\"\""
        assertEquals("León,Seat,Leon,1234ABC,2026-11-01,refuel,,1000,50.00,EUR,40.000,true,false,$note,2016,diesel,false", lines[1])
    }
}
