package dev.acpdk.backend.account

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.acpdk.backend.api.Device
import dev.acpdk.backend.i18n.backendMessages
import dev.acpdk.backend.i18n.describe
import dev.acpdk.core.Load
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.kit.Banner
import dev.acpdk.kit.ConfirmSheet
import dev.acpdk.kit.DkIcons
import dev.acpdk.kit.Group
import dev.acpdk.kit.IconBtn
import dev.acpdk.kit.Loading
import dev.acpdk.kit.Page
import dev.acpdk.kit.RowItem
import dev.acpdk.kit.Tone
import dev.acpdk.kit.actionRow
import dev.acpdk.kit.infoRow

@Composable
internal fun DevicesScreen(model: DevicesModel, navigator: Navigator) {
    val messages = backendMessages()
    val state by model.state.collectAsState()
    var confirming by remember { mutableStateOf(false) }
    Page(messages.devices, navigator::back) {
        when (val devices = state) {
            Load.Loading -> Loading()
            is Load.Failed ->
                Banner(
                    messages.describe(devices.error, messages.failed(null)),
                    tone = Tone.Danger,
                    action = messages.retry,
                    onAction = model::load,
                )
            is Load.Ready -> {
                val (current, others) = devices.value.partition { it.current }
                val lastActive = messages::lastActive
                val signOutDevice = messages.signOutDevice
                Group(messages.thisDevice) { current.forEach { row { DeviceRow(it, lastActive) } } }
                Group(messages.otherDevices) {
                    if (others.isEmpty()) infoRow(messages.noOtherDevices)
                    others.forEach { device ->
                        row {
                            DeviceRow(device, lastActive) { IconBtn(DkIcons.X, signOutDevice, { model.revoke(device.id) }) }
                        }
                    }
                }
                if (others.isNotEmpty()) Group { actionRow(messages.signOutOthers, danger = true) { confirming = true } }
            }
        }
    }
    if (confirming) {
        ConfirmSheet(
            messages.signOutOthersTitle,
            messages.signOutOthersBody,
            messages.signOutOthers,
            model::revokeOthers,
            { confirming = false },
            danger = true,
        )
    }
}

@Composable
private fun DeviceRow(device: Device, lastActive: (String) -> String, action: (@Composable () -> Unit)? = null) =
    RowItem(
        device.userAgent.ifBlank { device.ipPrefix },
        sub = lastActive(device.lastSeenAt.take(DATE)),
        meta = device.ipPrefix,
        trailing = action?.let { { it() } },
    )

private const val DATE = 10
