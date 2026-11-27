package dev.acpdk.core.shell

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalUriHandler
import dev.acpdk.core.Licence
import dev.acpdk.core.i18n.coreMessages
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.kit.DkList
import dev.acpdk.kit.Page
import dev.acpdk.kit.RowItem

@Composable
internal fun LicencesScreen(licences: List<Licence>, navigator: Navigator) {
    val uri = LocalUriHandler.current
    Page(coreMessages().openSourceLicences, navigator::back) {
        DkList {
            licences.forEach { licence ->
                row {
                    val open: () -> Unit = { runCatching { uri.openUri(licence.url) } }
                    val sub = "${licence.version} · ${licence.name}"
                    RowItem(licence.component, sub = sub, onClick = open.takeIf { licence.url.isNotBlank() })
                }
            }
        }
    }
}
