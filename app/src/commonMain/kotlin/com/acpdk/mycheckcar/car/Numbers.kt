package com.acpdk.mycheckcar.car

import kotlin.math.abs
import kotlin.math.roundToLong

public object Numbers {
    private val DECIMAL = Regex("""\d{1,9}([.,]\d{0,3})?""")

    public fun parse(text: String, places: Int): Long? {
        val clean = text.trim().replace(" ", "")
        if (!DECIMAL.matches(clean)) return null
        val parts = clean.replace(',', '.').split('.')
        val whole = parts[0].toLong()
        val fraction = parts.getOrNull(1).orEmpty()
        if (fraction.length > places) return null
        return whole * scale(places) + fraction.padEnd(places, '0').ifEmpty { "0" }.toLong()
    }

    public fun whole(text: String): Long? {
        val digits = text.trim().replace(" ", "").replace(".", "")
        return if (digits.isNotEmpty() && digits.length <= MAX_DIGITS && digits.all(Char::isDigit)) digits.toLong() else null
    }

    public fun fixed(value: Long, places: Int, separator: Char): String {
        val sign = if (value < 0) "-" else ""
        val absolute = abs(value)
        val scale = scale(places)
        val whole = grouped(absolute / scale, separator)
        if (places == 0) return sign + whole
        val fraction = (absolute % scale).toString().padStart(places, '0')
        return "$sign$whole$separator$fraction"
    }

    public fun decimal(value: Double, places: Int, separator: Char): String =
        fixed((value * scale(places)).roundToLong(), places, separator)

    public fun plain(value: Long, places: Int): String {
        val scale = scale(places)
        if (places == 0) return value.toString()
        val sign = if (value < 0) "-" else ""
        val absolute = abs(value)
        return "$sign${absolute / scale}.${(absolute % scale).toString().padStart(places, '0')}"
    }

    private fun grouped(value: Long, separator: Char): String {
        val digits = value.toString()
        if (digits.length <= GROUP_FROM) return digits
        val mark = if (separator == ',') '.' else ','
        return digits.reversed().chunked(GROUP).joinToString(mark.toString()).reversed()
    }

    private fun scale(places: Int): Long {
        var result = 1L
        repeat(places) { result *= TEN }
        return result
    }

    private const val MAX_DIGITS = 12
    private const val TEN = 10L
    private const val GROUP = 3
    private const val GROUP_FROM = 4
}
