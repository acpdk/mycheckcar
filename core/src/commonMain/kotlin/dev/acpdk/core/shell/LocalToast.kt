package dev.acpdk.core.shell

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import dev.acpdk.kit.ToastState

public val LocalToast: ProvidableCompositionLocal<ToastState> =
    staticCompositionLocalOf { error("LocalToast is provided by AppShell") }
