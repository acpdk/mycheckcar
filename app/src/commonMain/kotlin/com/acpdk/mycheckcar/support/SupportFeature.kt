package com.acpdk.mycheckcar.support

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalUriHandler
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.acpdk.mycheckcar.ProductConfig
import com.acpdk.mycheckcar.messages.productMessages
import dev.acpdk.core.Feature
import dev.acpdk.core.SettingsSlot
import dev.acpdk.core.View
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.core.navigation.Route
import dev.acpdk.kit.DkButton
import dev.acpdk.kit.DkIcons
import dev.acpdk.kit.DkTheme
import dev.acpdk.kit.Group
import dev.acpdk.kit.Page
import dev.acpdk.kit.infoRow
import dev.acpdk.kit.linkRow
import kotlinx.serialization.Serializable

@Serializable
internal data object SupportersRoute : Route

public class SupportFeature(
    private val sponsors: String = ProductConfig.SPONSORS,
    private val supporters: List<Supporter> = Supporters.names,
) : Feature {
    override val views: List<View> = emptyList()

    override fun NavGraphBuilder.destinations(navigator: Navigator) {
        composable<SupportersRoute> { SupportersScreen(sponsors, supporters, navigator) }
    }

    @Composable
    override fun Settings(slot: SettingsSlot, navigator: Navigator) {
        if (slot != SettingsSlot.Own) return
        val m = productMessages()
        val uri = LocalUriHandler.current
        Group(m.supportTitle) {
            val small = if (supporters.isEmpty()) m.supportersRow else m.supportersCount(supporters.size)
            linkRow(m.supporters, small = small, icon = DkIcons.Star) { navigator.open(SupportersRoute) }
            linkRow(m.supportWeb, small = m.supportWebRow) { runCatching { uri.openUri(WEB) } }
        }
    }
}

@Composable
private fun SupportersScreen(sponsors: String, supporters: List<Supporter>, navigator: Navigator) {
    val m = productMessages()
    val uri = LocalUriHandler.current
    Page(m.supporters, navigator::back) {
        Text(m.supportersTitle, style = MaterialTheme.typography.headlineSmall, color = DkTheme.colors.text)
        Text(m.supportersIntro, style = MaterialTheme.typography.bodyLarge, color = DkTheme.colors.textMuted)
        if (sponsors.isNotBlank()) {
            DkButton(m.supportSponsor, { runCatching { uri.openUri(sponsors) } }, icon = DkIcons.Star, block = true)
            Text(m.supportSponsorNote, style = MaterialTheme.typography.bodySmall, color = DkTheme.colors.textMuted)
        }
        if (supporters.isEmpty()) {
            Group(m.supportersNames, hint = m.supportersHint) { infoRow(m.supportersEmpty) }
        } else {
            val tiers = byTier(supporters)
            tiers.forEachIndexed { index, (tier, names) ->
                Group(m.tier(tier), hint = m.supportersHint.takeIf { index == tiers.lastIndex }) {
                    names.forEach { name -> infoRow(name) }
                }
            }
        }
    }
}

private const val WEB = "https://acpdk.com"
