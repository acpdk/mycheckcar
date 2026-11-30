package com.acpdk.mycheckcar.maker

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalUriHandler
import com.acpdk.mycheckcar.messages.productMessages
import dev.acpdk.core.Feature
import dev.acpdk.core.SettingsSlot
import dev.acpdk.core.View
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.kit.Group
import dev.acpdk.kit.linkRow

public class MakerFeature : Feature {
    override val views: List<View> = emptyList()

    @Composable
    override fun Settings(slot: SettingsSlot, navigator: Navigator) {
        if (slot != SettingsSlot.Own) return
        val m = productMessages()
        val uri = LocalUriHandler.current
        Group(m.makerTitle) {
            linkRow(m.makerWeb, small = m.makerWebRow) { runCatching { uri.openUri(WEB) } }
        }
    }
}

private const val WEB = "https://acpdk.com"
