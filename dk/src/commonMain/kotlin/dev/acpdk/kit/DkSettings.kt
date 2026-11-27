package dev.acpdk.kit

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em

/* ───────── Ajustes · equivalentes de web/kit/js/settings.js: filas y páginas estándar ───────── */

private val Ctl = RoundedCornerShape(DkRadius.control)

/** Frases de privacidad estándar (Acerca de): con bóveda o solo datos locales. */
object DkPrivacy {
    const val VAULT = "Tus datos se cifran en este dispositivo. No salen de aquí."
    const val LOCAL = "Tus datos se quedan en tus dispositivos. Sin cuentas, sin nube y sin telemetría."
}

/** Etiqueta + nota en columna, o en fila con el control, según el ancho (en estrecho se apila, como `.setting` en < 600 px). */
@Composable
private fun RowStacked(label: String, small: String?, control: @Composable () -> Unit) = BoxWithConstraints(Modifier.fillMaxWidth()) {
    val estrecho = maxWidth < 600.dp
    val texto: @Composable (Modifier) -> Unit = { m ->
        Column(m, Arrangement.spacedBy(2.dp)) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = DkTheme.colors.text)
            if (small != null) Text(small, style = MaterialTheme.typography.bodySmall, color = DkTheme.colors.textMuted)
        }
    }
    if (estrecho) Column(Modifier.fillMaxWidth().padding(horizontal = DkSpace.s4, vertical = DkSpace.s3), Arrangement.spacedBy(DkSpace.s3)) {
        texto(Modifier); control()
    } else Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = DkSpace.s4, vertical = DkSpace.s3),
        Arrangement.spacedBy(DkSpace.s4), Alignment.CenterVertically,
    ) { texto(Modifier.weight(1f)); Box(Modifier.widthIn(max = 260.dp)) { control() } }
}

/** `inputRow`: campo que se aplica al salir o con Intro. `onCommit` devuelve un error (y vuelve al valor anterior) o `null`. */
fun RowsScope.inputRow(
    label: String, value: String, onCommit: (String) -> String?, small: String? = null,
    placeholder: String = "", mono: Boolean = false, done: String? = null, toast: ToastState? = null,
) = row {
    val c = DkTheme.colors
    var guardado by remember(value) { mutableStateOf(value) }
    var texto by remember(value) { mutableStateOf(value) }
    var error by remember { mutableStateOf<String?>(null) }
    val foco = LocalFocusManager.current
    val i = remember { MutableInteractionSource() }
    val enfocado by i.collectIsFocusedAsState()
    fun aplicar() {
        val nuevo = texto.trim()
        if (nuevo == guardado) return
        val e = onCommit(nuevo)
        if (e == null) { guardado = nuevo; texto = nuevo; error = null; if (done != null) toast?.show(done) }
        else { error = e; texto = guardado; toast?.show(e, error = true) }
    }
    RowStacked(label, error ?: small) {
        val estilo = (if (mono) DkTheme.type.mono else MaterialTheme.typography.bodyMedium).copy(color = c.text)
        BasicTextField(
            texto, { texto = it },
            Modifier.fillMaxWidth().onFocusChanged { if (!it.isFocused) aplicar() }
                .semantics { contentDescription = label; if (error != null) error(error!!) },
            textStyle = estilo, singleLine = true, cursorBrush = SolidColor(c.accent), interactionSource = i,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { aplicar(); foco.clearFocus() }),
            decorationBox = { inner ->
                Box(
                    Modifier.fillMaxWidth().heightIn(min = if (DkTheme.touch) 44.dp else DkControl.sm)
                        .focusRing(enfocado, c.accent, DkRadius.control).clip(Ctl).background(c.surfaceSunk)
                        .border(1.dp, if (error != null) c.danger else Color.Transparent, Ctl).padding(horizontal = DkSpace.s3),
                    Alignment.CenterStart,
                ) {
                    if (texto.isEmpty()) Text(placeholder, style = estilo, color = c.textFaint)
                    inner()
                }
            },
        )
    }
}

/** `selectRow`: en táctil, el «select» abre un Selector (`ChooseSheet`). Muestra el valor actual con ▾. */
fun <T> RowsScope.selectRow(label: String, options: List<Pair<T, String>>, value: T, onChange: (T) -> Unit, small: String? = null) = row {
    val c = DkTheme.colors
    var abierto by remember { mutableStateOf(false) }
    SettingRow(label, Modifier.clickable(role = Role.DropdownList) { abierto = true }, small) {
        Row(
            Modifier.heightIn(min = DkControl.sm).clip(Ctl).background(c.surfaceSunk).padding(start = DkSpace.s3, end = DkSpace.s2),
            Arrangement.spacedBy(DkSpace.s1), Alignment.CenterVertically,
        ) {
            Text(options.firstOrNull { it.first == value }?.second ?: "", style = MaterialTheme.typography.bodyMedium, color = c.text)
            Icon(DkIcons.Down, null, Modifier.size(16.dp), tint = c.textMuted)
        }
    }
    if (abierto) ChooseSheet(label, options, value, onChange) { abierto = false }
}

/** `rangeRow`: etiqueta y rango (en estrecho, el rango ocupa todo el ancho debajo). */
fun RowsScope.rangeRow(
    label: String, value: Float, onChange: (Float) -> Unit, min: Float, max: Float, step: Float = 1f,
    format: (Float) -> String = { it.toInt().toString() }, small: String? = null,
) = row { RowStacked(label, small) { DkRange(value, onChange, label, min = min, max = max, step = step, format = format) } }

/** `swatchRow`: etiqueta y muestras de color. */
fun <T> RowsScope.swatchRow(label: String, options: List<SwatchOption<T>>, value: T, onChange: (T) -> Unit, small: String? = null) =
    row { RowStacked(label, small) { Swatches(options, value, onChange) } }

/* ───────── Páginas estándar ───────── */

/** `aboutPage`: sello, «DK Producto», frase de privacidad y detalles (versión, identificador, licencias). */
@Composable
fun AboutPage(app: DkApp, id: String, version: String, onBack: () -> Unit, privacy: String = DkPrivacy.VAULT, extra: RowsScope.() -> Unit = {}) =
    Page("Acerca de", onBack) {
        val c = DkTheme.colors
        Column(Modifier.fillMaxWidth().padding(vertical = DkSpace.s6), Arrangement.spacedBy(DkSpace.s3), Alignment.CenterHorizontally) {
            Seal(app.sello, color = app.color, size = 40.dp)
            Text(
                buildAnnotatedString { append("DK "); withStyle(SpanStyle(fontWeight = Strong)) { append(app.producto) } },
                Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Normal),
                color = c.text,
            )
            Text(privacy, Modifier.widthIn(max = 300.dp), style = MaterialTheme.typography.bodyMedium, color = c.textMuted, textAlign = TextAlign.Center)
        }
        Group("Detalles") {
            infoRow("Versión") { Text(version, style = DkTheme.type.mono, color = c.textMuted) }
            infoRow("Identificador") { Text("dev.acpdk.$id", style = DkTheme.type.mono.copy(letterSpacing = 0.02.em), color = c.textMuted) }
            infoRow("Licencias", small = "Hanken Grotesk e IBM Plex Mono, SIL OFL 1.1.")
            extra()
        }
    }

data class Peer(val name: String, val last: String)

/** Estado de `DevicesPage` (como `state` de `devicesPage` en el kit web). */
class DevicesState(
    val enabled: Boolean, val peers: List<Peer>, val device: String? = null,
    val pair: () -> Unit = {}, val code: () -> Unit = {}, val syncNow: () -> Unit = {}, val leave: () -> Unit = {},
)

/** `devicesPage`: sin sincronizar, invita a vincular; sincronizando, este dispositivo, los vinculados y las acciones. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DevicesPage(state: DevicesState, onBack: () -> Unit, extra: RowsScope.() -> Unit = {}) {
    var dejar by remember { mutableStateOf(false) }
    Page("Sincronización", onBack) {
        val c = DkTheme.colors
        if (!state.enabled) {
            Column(Modifier.fillMaxWidth().padding(vertical = DkSpace.s8), Arrangement.spacedBy(DkSpace.s3), Alignment.CenterHorizontally) {
                Icon(DkIcons.Devices, null, Modifier.size(32.dp), tint = c.textMuted)
                Text("Sincroniza por Wi-Fi, sin nube", Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall, color = c.text, textAlign = TextAlign.Center)
                Text("Vincula tus dispositivos con un código QR. Los datos viajan cifrados por tu red local y no pasan por ningún servidor.",
                    Modifier.widthIn(max = 320.dp), style = MaterialTheme.typography.bodyMedium, color = c.textMuted, textAlign = TextAlign.Center)
                FlowRow(Modifier.padding(top = DkSpace.s2), Arrangement.spacedBy(DkSpace.s2, Alignment.CenterHorizontally), Arrangement.spacedBy(DkSpace.s2)) {
                    DkButton("Vincular un dispositivo", state.pair)
                    DkButton("Tengo un código", state.code, kind = BtnKind.Secondary)
                }
            }
        } else {
            if (state.device != null) Group("Este dispositivo") {
                infoRow(state.device, small = "Así lo ven tus otros dispositivos.", icon = DkIcons.Devices)
                extra()
            }
            Group("Dispositivos vinculados") {
                if (state.peers.isEmpty()) infoRow("Aún no hay otros dispositivos", small = "Vincula uno para empezar.")
                else state.peers.forEach { infoRow(it.name, small = it.last, icon = DkIcons.Devices) }
            }
            Group("Acciones") {
                actionRow("Sincronizar ahora", icon = DkIcons.Sync, onClick = state.syncNow)
                actionRow("Vincular otro dispositivo", icon = DkIcons.Qr, onClick = state.pair)
                actionRow("Tengo un código", icon = DkIcons.Key, onClick = state.code)
                actionRow("Dejar de sincronizar", danger = true) { dejar = true }
            }
        }
    }
    if (dejar) ConfirmSheet(
        "¿Dejar de sincronizar?", "Este dispositivo deja de recibir cambios. Tus datos se quedan aquí.",
        "Dejar de sincronizar", state.leave, { dejar = false }, danger = true,
    )
}
