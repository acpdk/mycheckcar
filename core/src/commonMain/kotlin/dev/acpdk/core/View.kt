package dev.acpdk.core

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import dev.acpdk.core.navigation.Route

public class View(
    public val route: Route,
    public val icon: ImageVector,
    public val label: @Composable () -> String,
)
