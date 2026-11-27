package dev.acpdk.core.shell

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import dev.acpdk.core.Legal

public val LocalLegal: ProvidableCompositionLocal<Legal> = staticCompositionLocalOf { error("LocalLegal is provided by AppShell") }
