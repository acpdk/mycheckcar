package dev.acpdk.core.ui

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.ClipEntry

@OptIn(ExperimentalComposeUiApi::class)
public actual fun plainClip(text: String, sensitive: Boolean): ClipEntry = ClipEntry.withPlainText(text)
