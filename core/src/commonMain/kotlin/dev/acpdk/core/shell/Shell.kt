package dev.acpdk.core.shell

import androidx.compose.runtime.staticCompositionLocalOf
import dev.acpdk.core.Product
import dev.acpdk.core.navigation.Navigator

internal class Shell(val product: Product, val navigator: Navigator)

internal val LocalShell = staticCompositionLocalOf<Shell> { error("ViewFrame must be used inside AppShell") }
