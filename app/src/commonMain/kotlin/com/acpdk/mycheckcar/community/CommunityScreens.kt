package com.acpdk.mycheckcar.community

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.acpdk.mycheckcar.garage.GarageStore
import com.acpdk.mycheckcar.messages.productMessages
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.kit.Banner
import dev.acpdk.kit.BtnKind
import dev.acpdk.kit.BtnSize
import dev.acpdk.kit.DkButton
import dev.acpdk.kit.DkIcons
import dev.acpdk.kit.DkSpace
import dev.acpdk.kit.DkTheme
import dev.acpdk.kit.Group
import dev.acpdk.kit.Page
import dev.acpdk.kit.Panel
import dev.acpdk.kit.Tone
import dev.acpdk.kit.infoRow
import dev.acpdk.kit.linkRow
import dev.acpdk.kit.switchRow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
internal fun ConsentScreen(community: Community, store: GarageStore, navigator: Navigator) {
    val m = productMessages()
    val scope = rememberCoroutineScope()
    val preview by produceState<String?>(null) {
        value = Reports.build(store.allVehicles.first(), store.allEntries.first(), store.today(), community.country()).lastOrNull()?.payload
    }
    Page(m.communityShare, navigator::back) {
        Text(m.shareTitle, style = MaterialTheme.typography.headlineSmall, color = DkTheme.colors.text)
        Text(m.shareReason, style = MaterialTheme.typography.bodyLarge, color = DkTheme.colors.textMuted)
        Benefit(DkIcons.Check, m.shareBenefitYours)
        Benefit(DkIcons.Star, m.shareBenefitOthers)
        Benefit(DkIcons.Shield, m.shareBenefitPrivate)
        Panel {
            Column(Modifier.padding(DkSpace.s4), Arrangement.spacedBy(DkSpace.s1)) {
                Text(m.sharePreview, style = MaterialTheme.typography.titleSmall, color = DkTheme.colors.textMuted)
                val style = if (preview == null) MaterialTheme.typography.bodyMedium else DkTheme.type.mono
                Text(preview ?: m.sentVehicle, style = style, color = DkTheme.colors.text)
            }
        }
        Text(m.sharePurposes, style = MaterialTheme.typography.bodySmall, color = DkTheme.colors.textMuted)
        Text(m.shareWithdraw, style = MaterialTheme.typography.bodySmall, color = DkTheme.colors.textMuted)
        DkButton(m.shareDetails, { navigator.open(SharedDataRoute) }, kind = BtnKind.Ghost, size = BtnSize.Sm)
        DkButton(
            m.shareAccept,
            {
                scope.launch {
                    community.enable(true)
                    navigator.back()
                }
            },
            block = true,
        )
        DkButton(m.notNow, navigator::back, kind = BtnKind.Secondary, block = true)
    }
}

@Composable
private fun Benefit(icon: ImageVector, text: String) =
    Row(horizontalArrangement = Arrangement.spacedBy(DkSpace.s3), verticalAlignment = Alignment.Top) {
        Icon(icon, null, Modifier.padding(top = 2.dp).size(18.dp), tint = DkTheme.colors.accent)
        Text(text, style = MaterialTheme.typography.bodyMedium, color = DkTheme.colors.text)
    }

@Composable
internal fun SharedDataScreen(community: Community, privacy: String, contact: String, navigator: Navigator) {
    val m = productMessages()
    val uri = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    val enabled by community.enabled.collectAsState(false)
    val pending by community.pending.collectAsState(0L)
    val last by community.lastBatch.collectAsState("")
    Page(m.sharedData, navigator::back) {
        Banner(if (enabled) m.sharingOn else m.sharingOff, tone = if (enabled) Tone.Ok else Tone.Plain)
        Group(m.communityTitle) {
            switchRow(
                m.communityShare,
                enabled,
                { on -> if (on) navigator.open(ConsentRoute) else scope.launch { community.enable(false) } },
                m.shareWithdraw,
            )
        }
        Group(m.whatIsSent, hint = m.neverSent) {
            listOf(m.sentVehicle, m.sentFuel, m.sentServices, m.sentCosts, m.sentPlace).forEach { infoRow(it) }
            infoRow(m.waitingToSend) { Text(pending.toString(), style = DkTheme.type.mono, color = DkTheme.colors.textMuted) }
        }
        Group(m.whyTitle) { infoRow(m.whyText) }
        Group(m.detailsTitle) {
            infoRow(m.legalBasis, small = m.legalBasisText)
            if (contact.isNotBlank()) infoRow(m.responsible, small = contact)
            infoRow(m.whereItGoes, small = m.whereItGoesText)
            infoRow(m.howItIsUsed, small = m.howItIsUsedText)
            infoRow(m.howLong, small = m.howLongText)
            infoRow(m.deleting, small = m.deletingText)
            infoRow(m.answersDownload, small = m.answersDownloadText)
            if (privacy.isNotBlank()) linkRow(m.privacyPolicy) { runCatching { uri.openUri(privacy) } }
        }
        Group(m.lastSent) {
            infoRow(last.ifEmpty { m.nothingSent }, mono = last.isNotEmpty())
        }
    }
}
