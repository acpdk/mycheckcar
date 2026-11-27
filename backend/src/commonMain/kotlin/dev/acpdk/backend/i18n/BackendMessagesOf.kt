package dev.acpdk.backend.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import dev.acpdk.core.i18n.Language
import dev.acpdk.core.i18n.LocalLanguage

@Composable
@ReadOnlyComposable
internal fun backendMessages(): BackendMessages =
    when (LocalLanguage.current) {
        Language.En -> BackendEn
        Language.Es -> BackendEs
    }
