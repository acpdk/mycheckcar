package dev.acpdk.core.shell

import androidx.compose.runtime.Composable
import dev.acpdk.core.Product
import dev.acpdk.core.SettingsSlot
import dev.acpdk.core.i18n.Language
import dev.acpdk.core.i18n.LanguageChoice
import dev.acpdk.core.i18n.coreMessages
import dev.acpdk.core.navigation.AboutRoute
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.kit.DkTheme
import dev.acpdk.kit.Group
import dev.acpdk.kit.Page
import dev.acpdk.kit.Tema
import dev.acpdk.kit.linkRow
import dev.acpdk.kit.segRow
import dev.acpdk.kit.selectRow

@Composable
internal fun SettingsScreen(
    product: Product,
    navigator: Navigator,
    theme: Tema,
    language: LanguageChoice,
    onTheme: (Tema) -> Unit,
    onLanguage: (LanguageChoice) -> Unit,
) {
    val messages = coreMessages()
    val about = DkTheme.strings.about
    Page(messages.settings, navigator::back) {
        product.features.forEach { it.Settings(SettingsSlot.Own, navigator) }
        Group(messages.appearance) {
            segRow(
                messages.theme,
                listOf(Tema.Claro to messages.themeLight, Tema.Sistema to messages.themeSystem, Tema.Oscuro to messages.themeDark),
                theme,
                onTheme,
            )
            selectRow(
                messages.language,
                listOf(
                    LanguageChoice.System to messages.languageSystem,
                    LanguageChoice.English to Language.En.nativeName,
                    LanguageChoice.Spanish to Language.Es.nativeName,
                ),
                language,
                onLanguage,
            )
        }
        listOf(SettingsSlot.Security, SettingsSlot.Devices, SettingsSlot.Data).forEach { slot ->
            product.features.forEach { it.Settings(slot, navigator) }
        }
        Group {
            linkRow(about) { navigator.open(AboutRoute) }
        }
    }
}
