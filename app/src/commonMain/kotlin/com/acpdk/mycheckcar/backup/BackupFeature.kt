package com.acpdk.mycheckcar.backup

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.navigation.NavGraphBuilder
import com.acpdk.mycheckcar.car.Csv
import com.acpdk.mycheckcar.garage.GarageStore
import com.acpdk.mycheckcar.messages.productMessages
import dev.acpdk.core.Feature
import dev.acpdk.core.SettingsSlot
import dev.acpdk.core.View
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.core.platform.Sharing
import dev.acpdk.core.shell.LocalToast
import dev.acpdk.kit.ConfirmSheet
import dev.acpdk.kit.DkIcons
import dev.acpdk.kit.Group
import dev.acpdk.kit.actionRow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

public class BackupFeature(
    private val store: GarageStore,
    private val sharing: Sharing,
    private val files: FilePicker,
    private val wipe: suspend () -> Unit,
) : Feature {
    override val views: List<View> = emptyList()

    override fun NavGraphBuilder.destinations(navigator: Navigator): Unit = Unit

    @Composable
    override fun Settings(slot: SettingsSlot, navigator: Navigator) {
        if (slot != SettingsSlot.Data) return
        val m = productMessages()
        val toast = LocalToast.current
        val scope = rememberCoroutineScope()
        var busy by remember { mutableStateOf(false) }
        var deleting by remember { mutableStateOf(false) }
        fun run(failed: (Throwable) -> String, block: suspend () -> String?) {
            busy = true
            scope.launch {
                val result = runCatching { block() }
                busy = false
                result.exceptionOrNull()?.let { problem ->
                    if (problem is CancellationException) throw problem
                    toast.show(failed(problem), error = true)
                }
                result.getOrNull()?.let { toast.show(it) }
            }
        }
        Group(m.dataTitle, hint = m.dataHint) {
            actionRow(m.dataExport, enabled = !busy, small = m.dataExportHint, icon = DkIcons.Download) {
                run({ m.dataExportFailed }) {
                    export()
                    null
                }
            }
            actionRow(m.dataImport, enabled = !busy, small = m.dataImportHint, icon = DkIcons.Upload) {
                run({ problem -> if (problem is Csv.Invalid) m.dataImportLine(problem.line) else m.dataImportFailed }) {
                    files.open(CSV)?.let { bytes -> m.dataImported(store.import(Csv.import(bytes.decodeToString()))) }
                }
            }
            actionRow(m.dataDelete, danger = true, enabled = !busy, icon = DkIcons.Trash) { deleting = true }
        }
        if (deleting) {
            ConfirmSheet(
                m.dataDeleteTitle,
                m.dataDeleteText,
                m.dataDeleteAction,
                {
                    run({ m.dataExportFailed }) {
                        wipe()
                        m.dataDeleted
                    }
                },
                { deleting = false },
                danger = true,
            )
        }
    }

    private suspend fun export() {
        val csv = Csv.export(store.allVehicles.first(), store.allEntries.first(), store.categories.first())
        val name = "mycheckcar-${store.today().iso()}.csv"
        sharing.share(name, "text/csv", BOM + csv.encodeToByteArray())
    }

    private companion object {
        val BOM = byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte())
        val CSV = listOf("text/csv", "text/comma-separated-values", "text/plain", "application/octet-stream")
    }
}
