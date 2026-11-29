package com.acpdk.mycheckcar.community

import com.acpdk.mycheckcar.car.Day
import com.acpdk.mycheckcar.car.Fuel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class KnowledgeTest {
    private val knowledge = Knowledge.parse(KNOWLEDGE)!!
    private val today = Day.of(2026, 11, 29)

    @Test
    fun theMostSpecificYearlyGroupWins() {
        val peers = knowledge.peers(leon.copy(model = "  LEON "), today, "ES")
        assertEquals("model", peers.consumption?.level)
        assertEquals(5.4, peers.consumption?.spread?.middle)
        assertEquals("make", knowledge.peers(leon.copy(model = "Ibiza"), today, "ES").consumption?.level)
        assertEquals("fuel", knowledge.peers(leon.copy(make = ""), today, "ES").consumption?.level)
    }

    @Test
    fun costPerKmUsesTheAgeBucketThenAll() {
        assertEquals(0.19, knowledge.peers(leon, today, "ES").costPerKm?.middle)
        assertEquals(0.17, knowledge.peers(leon.copy(year = 2024), today, "ES").costPerKm?.middle)
        assertNull(knowledge.peers(leon.copy(currency = "GBP"), today, "ES").costPerKm)
    }

    @Test
    fun fuelPriceIsTheLatestMonthOfTheCountry() {
        assertEquals(1.459, knowledge.peers(leon, today, "ES").fuelPrice?.perUnit)
        assertNull(knowledge.peers(leon, today, "FR").fuelPrice)
    }

    @Test
    fun anotherFuelOrSchemaFindsNothing() {
        assertTrue(knowledge.peers(leon.copy(fuel = Fuel.Electric, currency = "USD"), today, "US").empty)
        assertNull(Knowledge.parse("""{"schema":2}"""))
        assertNull(Knowledge.parse("not json"))
    }
}
