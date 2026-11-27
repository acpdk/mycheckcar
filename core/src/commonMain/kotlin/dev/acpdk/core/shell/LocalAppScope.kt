package dev.acpdk.core.shell

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.CoroutineScope

public val LocalAppScope: ProvidableCompositionLocal<CoroutineScope> =
    staticCompositionLocalOf { error("LocalAppScope is provided by AppShell") }
