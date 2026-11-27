package dev.acpdk.core.i18n

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf

public val LocalLanguage: ProvidableCompositionLocal<Language> = staticCompositionLocalOf { Language.En }
