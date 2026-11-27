package dev.acpdk.core.shell

import androidx.compose.ui.graphics.vector.ImageVector

public class PrimaryAction(
    public val label: String,
    public val icon: ImageVector,
    public val onClick: () -> Unit,
)
