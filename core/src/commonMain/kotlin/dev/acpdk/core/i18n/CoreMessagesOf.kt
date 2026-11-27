package dev.acpdk.core.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable

@Composable
@ReadOnlyComposable
public fun coreMessages(): CoreMessages =
    when (LocalLanguage.current) {
        Language.En -> CoreEn
        Language.Es -> CoreEs
    }
