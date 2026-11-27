package dev.acpdk.core.ui

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.ClipEntry
import java.awt.datatransfer.StringSelection

@OptIn(ExperimentalComposeUiApi::class)
public actual fun plainClip(text: String, sensitive: Boolean): ClipEntry = ClipEntry(StringSelection(text))
