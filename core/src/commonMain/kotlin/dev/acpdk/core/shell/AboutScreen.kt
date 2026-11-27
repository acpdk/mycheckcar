package dev.acpdk.core.shell

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalUriHandler
import dev.acpdk.core.AppInfo
import dev.acpdk.core.Product
import dev.acpdk.core.i18n.coreMessages
import dev.acpdk.core.navigation.LicencesRoute
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.kit.AboutPage
import dev.acpdk.kit.DkTheme
import dev.acpdk.kit.linkRow

@Composable
internal fun AboutScreen(product: Product, info: AppInfo, navigator: Navigator) {
    val messages = coreMessages()
    val uri = LocalUriHandler.current
    val accounts = product.features.any { it.gate != null }
    val privacy = if (accounts) messages.privacyAccount else DkTheme.strings.privacyLocal
    AboutPage(product.brand, info.id, info.version, navigator::back, privacy = privacy) {
        linkRow(messages.privacyPolicy) { runCatching { uri.openUri(product.legal.privacyPolicy) } }
        linkRow(messages.terms) { runCatching { uri.openUri(product.legal.terms) } }
        if (product.licences.isNotEmpty()) linkRow(messages.openSourceLicences) { navigator.open(LicencesRoute) }
    }
}
