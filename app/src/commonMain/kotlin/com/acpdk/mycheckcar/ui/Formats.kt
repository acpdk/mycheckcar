package com.acpdk.mycheckcar.ui

import com.acpdk.mycheckcar.car.Consumption
import com.acpdk.mycheckcar.car.Day
import com.acpdk.mycheckcar.car.Numbers
import com.acpdk.mycheckcar.messages.ProductMessages

internal class Formats(private val m: ProductMessages) {
    fun money(cents: Long, currency: String): String = "${Numbers.fixed(cents, 2, m.decimal)} ${symbol(currency)}"

    fun moneyPerKm(value: Double, currency: String): String = "${Numbers.decimal(value / CENTS, 3, m.decimal)} ${symbol(currency)}/km"

    fun date(day: Day): String = "${day.dayOfMonth} ${m.months[day.month - 1]} ${day.year}"

    fun month(index: Int): String = m.months[Day.ofMonthIndex(index).month - 1]

    fun km(value: Long): String = "${Numbers.fixed(value, 0, m.decimal)} km"

    fun volume(value: Long, electric: Boolean): String = "${Numbers.fixed(value / VOLUME_STEP, 2, m.decimal)} ${unit(electric)}"

    fun consumption(value: Consumption, electric: Boolean): String = per100(value.per100, electric)

    fun per100(value: Double, electric: Boolean): String = "${Numbers.decimal(value, 1, m.decimal)} ${unit(electric)}/100 km"

    fun perKm(value: Double, currency: String): String = "${Numbers.decimal(value, 3, m.decimal)} ${symbol(currency)}/km"

    fun perUnit(value: Double, currency: String, electric: Boolean): String =
        "${Numbers.decimal(value, 3, m.decimal)} ${symbol(currency)}/${unit(electric)}"

    fun unit(electric: Boolean): String = if (electric) "kWh" else "l"

    private companion object {
        const val CENTS = 100.0
        const val VOLUME_STEP = 10L

        fun symbol(currency: String) =
            when (currency) {
                "EUR" -> "€"
                "USD" -> "$"
                "GBP" -> "£"
                else -> currency
            }
    }
}
