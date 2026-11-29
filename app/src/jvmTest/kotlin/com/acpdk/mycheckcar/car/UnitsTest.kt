package com.acpdk.mycheckcar.car

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class UnitsTest {
    private val us = Regions.units("US")
    private val uk = Regions.units("GB")

    private fun close(expected: Double, actual: Double) = assertTrue(abs(expected - actual) < 0.01, "$expected != $actual")

    @Test
    fun distancesAndVolumesRoundTripThroughTheStoredUnits() {
        assertEquals(19_867L, us.toKm(12_345.0))
        assertEquals(12_345L, kotlin.math.round(us.distance(19_867)).toLong())
        assertEquals(37_854L, us.toStored(10_000, electric = false))
        close(10.0, us.volume(37_854, electric = false))
        assertEquals(45_461L, Units(volume = VolumeUnit.ImperialGallon).toStored(10_000, electric = false))
        assertEquals(42_500L, us.toStored(42_500, electric = true))
    }

    @Test
    fun economyIsShownTheWayEachCountryReadsIt() {
        close(5.0, Units.Metric.economy(5.0, false))
        close(20.0, Regions.units("MX").economy(5.0, false))
        close(47.04, us.economy(5.0, false))
        close(56.50, uk.economy(5.0, false))
        close(3.45, us.economy(18.0, true))
        assertEquals("mpg", us.economyLabel(false))
        assertEquals("km/kWh", Regions.units("CO").economyLabel(true))
    }

    @Test
    fun moneyPerDistanceAndPerVolumeFollowTheUnits() {
        close(0.2414, us.perDistance(0.15))
        close(5.678, us.perVolume(1.5, electric = false))
        close(1.5, uk.perVolume(1.5, electric = false))
    }

    @Test
    fun regionsPickCurrencyAndDecimalMark() {
        assertEquals("EUR", Regions.currency("es"))
        assertEquals("MXN", Regions.currency("MX"))
        assertEquals("EUR", Regions.currency(null))
        assertEquals('.', Regions.decimal("MX", ','))
        assertEquals(',', Regions.decimal("ES", ','))
        assertEquals(',', Regions.decimal("ZA", '.'))
        assertEquals('.', Regions.decimal("IE", '.'))
        assertTrue(Currencies.all.size > 150 && "VES" in Currencies.all && Regions.currency("JP") in Currencies.all)
    }
}
