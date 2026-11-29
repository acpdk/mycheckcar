package com.acpdk.mycheckcar.ui

import androidx.compose.ui.text.intl.Locale
import com.acpdk.mycheckcar.car.Consumption
import com.acpdk.mycheckcar.car.Day
import com.acpdk.mycheckcar.car.Numbers
import com.acpdk.mycheckcar.car.Regions
import com.acpdk.mycheckcar.car.Units
import com.acpdk.mycheckcar.messages.ProductMessages
import kotlin.math.roundToLong

@Suppress("TooManyFunctions")
internal class Formats(private val m: ProductMessages, private val units: Units = Units.Metric) {
    val decimal: Char = decimalFor(m)

    fun with(units: Units): Formats = Formats(m, units)

    fun money(cents: Long, currency: String): String = "${Numbers.fixed(cents, 2, decimal)} ${symbol(currency)}"

    fun moneyPerKm(centsPerKm: Double, currency: String): String = perKm(centsPerKm / CENTS, currency)

    fun perKm(value: Double, currency: String): String =
        "${Numbers.decimal(units.perDistance(value), 3, decimal)} ${symbol(currency)}/${units.distance.label}"

    fun date(day: Day): String = "${day.dayOfMonth} ${m.months[day.month - 1]} ${day.year}"

    fun month(index: Int): String = m.months[Day.ofMonthIndex(index).month - 1]

    fun km(value: Long): String = "${Numbers.fixed(units.distance(value).roundToLong(), 0, decimal)} ${units.distance.label}"

    fun volume(value: Long, electric: Boolean): String =
        "${Numbers.decimal(units.volume(value, electric), 2, decimal)} ${units.volumeLabel(electric)}"

    fun consumption(value: Consumption, electric: Boolean): String = per100(value.per100, electric)

    fun per100(value: Double, electric: Boolean): String =
        "${Numbers.decimal(units.economy(value, electric), 1, decimal)} ${units.economyLabel(electric)}"

    fun perUnit(value: Double, currency: String, electric: Boolean): String =
        "${Numbers.decimal(units.perVolume(value, electric), 3, decimal)} ${symbol(currency)}/${unit(electric)}"

    fun unit(electric: Boolean): String = units.volumeLabel(electric)

    fun distanceUnit(): String = units.distance.label

    private companion object {
        const val CENTS = 100.0
        val SYMBOLS =
            mapOf(
                "EUR" to "€", "USD" to "$", "GBP" to "£", "JPY" to "¥", "CNY" to "¥", "INR" to "₹", "KRW" to "₩", "BRL" to "R$",
                "MXN" to "$", "ARS" to "$", "COP" to "$", "CLP" to "$", "CAD" to "$", "AUD" to "$", "NZD" to "$", "PEN" to "S/",
                "TRY" to "₺", "PLN" to "zł", "UAH" to "₴", "ILS" to "₪", "PHP" to "₱", "THB" to "฿", "VND" to "₫", "NGN" to "₦",
                "ZAR" to "R", "CHF" to "CHF",
            )

        fun symbol(currency: String) = SYMBOLS[currency] ?: currency
    }
}

internal fun decimalFor(m: ProductMessages): Char = Regions.decimal(Locale.current.region, m.decimal)
