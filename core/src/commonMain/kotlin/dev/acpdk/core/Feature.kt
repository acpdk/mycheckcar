package dev.acpdk.core

import androidx.compose.runtime.Composable
import androidx.navigation.NavGraphBuilder
import dev.acpdk.core.links.Link
import dev.acpdk.core.navigation.Navigator

public interface Feature {
    public val views: List<View>

    public val gate: Gate? get() = null

    public suspend fun start(): Unit = Unit

    public fun handle(link: Link): Boolean = false

    @Composable
    public fun Overlay(): Unit = Unit

    public fun NavGraphBuilder.destinations(navigator: Navigator)

    @Composable
    public fun Settings(slot: SettingsSlot, navigator: Navigator): Unit = Unit
}
