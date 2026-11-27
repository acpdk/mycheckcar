package dev.acpdk.core.ui

import androidx.compose.ui.platform.ClipEntry

public expect fun plainClip(text: String, sensitive: Boolean): ClipEntry
