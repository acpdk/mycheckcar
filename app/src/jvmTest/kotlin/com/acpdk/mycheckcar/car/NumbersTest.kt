package com.acpdk.mycheckcar.car

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NumbersTest {
    @Test
    fun parsesDecimalsWithCommaOrDot() {
        assertEquals(4530L, Numbers.parse("45,3", 2))
        assertEquals(4530L, Numbers.parse("45.30", 2))
        assertEquals(45_000L, Numbers.parse("45", 3))
        assertNull(Numbers.parse("4.555", 2))
        assertNull(Numbers.parse("abc", 2))
        assertEquals(123_456L, Numbers.whole("123.456"))
        assertNull(Numbers.whole("12a"))
    }

    @Test
    fun formatsWithTheLanguageSeparators() {
        assertEquals("12.345,67", Numbers.fixed(1_234_567, 2, ','))
        assertEquals("1234,56", Numbers.fixed(123_456, 2, ','))
        assertEquals("0.99", Numbers.fixed(99, 2, '.'))
        assertEquals("12,345", Numbers.fixed(12_345, 0, '.'))
        assertEquals("5,7", Numbers.decimal(5.678, 1, ','))
        assertEquals("45.30", Numbers.plain(4530, 2))
    }
}
