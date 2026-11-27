package dev.acpdk.core.shell

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import dev.acpdk.kit.DkBrand

public val LocalBrand: ProvidableCompositionLocal<DkBrand> = staticCompositionLocalOf { error("LocalBrand is provided by AppShell") }
