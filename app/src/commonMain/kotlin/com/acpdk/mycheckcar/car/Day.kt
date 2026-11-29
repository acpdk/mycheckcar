package com.acpdk.mycheckcar.car

import kotlin.jvm.JvmInline

@JvmInline
public value class Day(public val epochDay: Long) : Comparable<Day> {
    public val year: Int get() = civil().first

    public val month: Int get() = civil().second

    public val dayOfMonth: Int get() = civil().third

    public val monthIndex: Int get() = year * MONTHS + month - 1

    override fun compareTo(other: Day): Int = epochDay.compareTo(other.epochDay)

    public fun plusDays(days: Long): Day = Day(epochDay + days)

    public fun plusMonths(months: Int): Day {
        val (y, m, d) = civil()
        val index = y * MONTHS + (m - 1) + months
        val year = index.floorDiv(MONTHS)
        val month = index.mod(MONTHS) + 1
        return of(year, month, minOf(d, daysIn(year, month)))
    }

    public fun iso(): String {
        val (y, m, d) = civil()
        return "${y.toString().padStart(4, '0')}-${two(m)}-${two(d)}"
    }

    private fun civil(): Triple<Int, Int, Int> {
        val z = epochDay + SHIFT
        val era = z.floorDiv(DAYS_PER_ERA)
        val dayOfEra = z - era * DAYS_PER_ERA
        val yearOfEra = (dayOfEra - dayOfEra / 1460 + dayOfEra / 36524 - dayOfEra / 146096) / 365
        val dayOfYear = dayOfEra - (365 * yearOfEra + yearOfEra / 4 - yearOfEra / 100)
        val mp = (5 * dayOfYear + 2) / 153
        val day = (dayOfYear - (153 * mp + 2) / 5 + 1).toInt()
        val month = (if (mp < 10) mp + 3 else mp - 9).toInt()
        val year = (yearOfEra + era * 400 + if (month <= 2) 1 else 0).toInt()
        return Triple(year, month, day)
    }

    public companion object {
        private const val MONTHS = 12
        private const val SHIFT = 719_468L
        private const val DAYS_PER_ERA = 146_097L
        private val ISO = Regex("""(\d{4})-(\d{1,2})-(\d{1,2})""")

        public fun of(year: Int, month: Int, day: Int): Day {
            val y = (if (month <= 2) year - 1 else year).toLong()
            val era = y.floorDiv(400L)
            val yearOfEra = y - era * 400
            val mp = (month + 9) % MONTHS
            val dayOfYear = (153 * mp + 2) / 5 + day - 1
            val dayOfEra = yearOfEra * 365 + yearOfEra / 4 - yearOfEra / 100 + dayOfYear
            return Day(era * DAYS_PER_ERA + dayOfEra - SHIFT)
        }

        public fun parse(text: String): Day? {
            val match = ISO.matchEntire(text.trim()) ?: return null
            val (y, m, d) = match.destructured
            val year = y.toInt()
            val month = m.toInt()
            val day = d.toInt()
            return if (month in 1..MONTHS && day in 1..daysIn(year, month)) of(year, month, day) else null
        }

        public fun ofMonthIndex(index: Int): Day = of(index.floorDiv(MONTHS), index.mod(MONTHS) + 1, 1)

        public fun daysIn(year: Int, month: Int): Int =
            when (month) {
                2 -> if (leap(year)) 29 else 28
                4, 6, 9, 11 -> 30
                else -> 31
            }

        private fun leap(year: Int) = year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)

        private fun two(value: Int) = value.toString().padStart(2, '0')
    }
}
