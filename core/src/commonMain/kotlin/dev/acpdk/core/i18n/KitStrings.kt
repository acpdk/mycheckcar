package dev.acpdk.core.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import dev.acpdk.kit.DkStrings

@Composable
@ReadOnlyComposable
internal fun kitStrings(): DkStrings =
    when (LocalLanguage.current) {
        Language.En -> DkStrings.En
        Language.Es -> DkStrings.Es
    }
