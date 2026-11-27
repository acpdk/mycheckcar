package dev.acpdk.core.shell

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.acpdk.core.AppInfo
import dev.acpdk.core.i18n.coreMessages
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.kit.DkApp
import dev.acpdk.kit.DkSpace
import dev.acpdk.kit.DkTheme
import dev.acpdk.kit.Group
import dev.acpdk.kit.Page
import dev.acpdk.kit.Seal
import dev.acpdk.kit.infoRow

@Composable
internal fun AboutScreen(brand: DkApp, info: AppInfo, navigator: Navigator) {
    val messages = coreMessages()
    val colors = DkTheme.colors
    Page(messages.about, navigator::back) {
        Column(Modifier.fillMaxWidth().padding(vertical = DkSpace.s6), Arrangement.spacedBy(DkSpace.s3), Alignment.CenterHorizontally) {
            Seal(brand.sello, color = brand.color, size = SEAL)
            Text(brand.producto, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall, color = colors.text)
            Text(
                messages.aboutPrivacyLocal,
                Modifier.widthIn(max = TEXT),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textMuted,
                textAlign = TextAlign.Center,
            )
        }
        Group(messages.aboutDetails) {
            infoRow(messages.aboutVersion) { Text(info.version, style = DkTheme.type.mono, color = colors.textMuted) }
            infoRow(messages.aboutIdentifier) { Text(info.id, style = DkTheme.type.mono, color = colors.textMuted) }
            infoRow(messages.aboutLicences, small = messages.aboutFonts)
        }
    }
}

private val SEAL = 40.dp
private val TEXT = 300.dp
