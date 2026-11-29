package com.acpdk.mycheckcar.ui

import com.acpdk.mycheckcar.car.Consumption
import com.acpdk.mycheckcar.car.Day
import com.acpdk.mycheckcar.car.Fuel
import com.acpdk.mycheckcar.car.Numbers
import com.acpdk.mycheckcar.messages.ProductMessages

internal class Formats(private val m: ProductMessages) {
    fun money(cents: Long, currency: String): String = "${Numbers.fixed(cents, 2, m.decimal)} ${symbol(currency)}"

    fun moneyPerKm(value: Double, currency: String): String = "${Numbers.decimal(value / CENTS, 3, m.decimal)} ${symbol(currency)}/km"

    fun date(day: Day): String = "${day.dayOfMonth} ${m.months[day.month - 1]} ${day.year}"

    fun month(index: Int): String = m.months[Day.ofMonthIndex(index).month - 1]

    fun km(value: Long): String = "${Numbers.fixed(value, 0, m.decimal)} km"

    fun volume(value: Long, fuel: Fuel): String = "${Numbers.fixed(value / VOLUME_STEP, 2, m.decimal)} ${unit(fuel)}"

    fun consumption(value: Consumption, fuel: Fuel): String = "${Numbers.decimal(value.per100, 1, m.decimal)} ${unit(fuel)}/100 km"

    fun per100(value: Double, fuel: Fuel): String = "${Numbers.decimal(value, 1, m.decimal)} ${unit(fuel)}/100 km"

    fun perKm(value: Double, currency: String): String = "${Numbers.decimal(value, 3, m.decimal)} ${symbol(currency)}/km"

    fun perUnit(value: Double, currency: String, fuel: Fuel): String =
        "${Numbers.decimal(value, 3, m.decimal)} ${symbol(currency)}/${unit(fuel)}"

    fun unit(fuel: Fuel): String = if (fuel.electric) "kWh" else "l"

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
