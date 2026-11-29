package com.acpdk.mycheckcar.support

public data class Supporter(val name: String, val tier: Int)

public object Supporters {
    public const val PATREON: String = ""

    public val names: List<Supporter> = emptyList()
}
