package com.acpdk.mycheckcar.log

public object QuickAdd {
    internal const val PATH: String = "/log/new"
    private const val ORIGIN: String = "https://mycheckcar.app"

    public fun refuel(electric: Boolean): String = ORIGIN + PATH + "?kind=refuel" + if (electric) "&electric=true" else ""
}
