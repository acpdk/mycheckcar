package com.acpdk.mycheckcar.messages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import dev.acpdk.core.i18n.Language
import dev.acpdk.core.i18n.LocalLanguage

@Composable
@ReadOnlyComposable
internal fun productMessages(): ProductMessages =
    when (LocalLanguage.current) {
        Language.En -> ProductEn
        Language.Es -> ProductEs
    }
