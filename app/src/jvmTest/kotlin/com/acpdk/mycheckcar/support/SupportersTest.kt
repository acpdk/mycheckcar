package com.acpdk.mycheckcar.support

import kotlin.test.Test
import kotlin.test.assertEquals

class SupportersTest {
    @Test
    fun highestTierComesFirstWithNamesInAlphabeticalOrder() {
        val supporters = listOf(Supporter("marta", 1), Supporter("Luis", 3), Supporter("Ana", 1), Supporter("Bea", 3))
        assertEquals(listOf(3 to listOf("Bea", "Luis"), 1 to listOf("Ana", "marta")), byTier(supporters))
    }

    @Test
    fun noSupportersMeansNoTiers() {
        assertEquals(emptyList(), byTier(emptyList()))
    }
}
