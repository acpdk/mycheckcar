package dev.acpdk.backend.account

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import dev.acpdk.backend.i18n.backendMessages
import dev.acpdk.backend.i18n.describe
import dev.acpdk.core.Load
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.core.shell.LocalToast
import dev.acpdk.kit.Banner
import dev.acpdk.kit.DkButton
import dev.acpdk.kit.DkIcons
import dev.acpdk.kit.Group
import dev.acpdk.kit.IconBtn
import dev.acpdk.kit.Loading
import dev.acpdk.kit.Page
import dev.acpdk.kit.RowItem
import dev.acpdk.kit.Tone
import dev.acpdk.kit.infoRow

@Composable
internal fun PasskeysScreen(model: PasskeysModel, canAdd: Boolean, navigator: Navigator) {
    val messages = backendMessages()
    val toast = LocalToast.current
    val state by model.state.collectAsState()
    Page(messages.passkeys, navigator::back) {
        when (val passkeys = state) {
            Load.Loading -> Loading()
            is Load.Failed ->
                Banner(
                    messages.describe(passkeys.error, messages.failed(null)),
                    tone = Tone.Danger,
                    action = messages.retry,
                    onAction = model::load,
                )
            is Load.Ready -> {
                val remove = messages.removePasskey
                Group {
                    if (passkeys.value.isEmpty()) infoRow(messages.noPasskeys)
                    passkeys.value.forEach { passkey ->
                        row {
                            RowItem(
                                passkey.name,
                                sub = passkey.createdAt.take(DATE),
                                trailing = { IconBtn(DkIcons.X, remove, { model.remove(passkey.id) }) },
                            )
                        }
                    }
                }
            }
        }
        if (canAdd) {
            val added = messages.passkeyAdded
            DkButton(messages.addPasskey, { model.add(messages.passkeyName) { toast.show(added) } }, block = true)
        }
    }
}

private const val DATE = 10
