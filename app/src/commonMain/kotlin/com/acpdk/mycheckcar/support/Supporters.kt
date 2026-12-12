package com.acpdk.mycheckcar.support

public data class Supporter(val name: String, val tier: Int)

public object Supporters {
    public val names: List<Supporter> = emptyList()
}

internal fun byTier(supporters: List<Supporter>): List<Pair<Int, List<String>>> =
    supporters
        .groupBy { it.tier }
        .entries
        .sortedByDescending { it.key }
        .map { (tier, list) -> tier to list.map { it.name }.sortedBy { it.lowercase() } }
