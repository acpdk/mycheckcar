package dev.acpdk.kit

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max

/* ───────── Kit DK · equivalentes de web/kit/js/components.js (mismos nombres y anatomía que kit.css) ───────── */

private val Ctl = RoundedCornerShape(DkRadius.control)
private val Pnl = RoundedCornerShape(DkRadius.panel)

@Composable
private fun Tone?.fill(): Color = when (this) {
    Tone.Warn -> DkTheme.colors.warn
    Tone.Danger -> DkTheme.colors.danger
    else -> DkTheme.colors.accent
}

/* ───────── Progreso y carga ───────── */

enum class ProgressSize(val h: Dp) { Sm(3.dp), Md(4.dp), Lg(8.dp) }

/** `progress`: barra en pastilla sobre pista hundida. `value = null` la vuelve indeterminada. */
@Composable
fun DkProgress(value: Float?, label: String, modifier: Modifier = Modifier, tone: Tone? = null, size: ProgressSize = ProgressSize.Md, rounded: Boolean = true) {
    val c = DkTheme.colors
    val forma = if (rounded) CircleShape else RoundedCornerShape(0.dp)
    val ancho by animateFloatAsState((value ?: 0f).coerceIn(0f, 1f), tween(dur(DkMotion.SLOW), easing = DkMotion.easeOut))
    BoxWithConstraints(
        modifier.fillMaxWidth().height(size.h).clip(forma).background(c.surfaceSunk).semantics {
            contentDescription = label
            if (value != null) progressBarRangeInfo = ProgressBarRangeInfo(value.coerceIn(0f, 1f), 0f..1f)
            else progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
        },
    ) {
        if (value != null) Box(Modifier.fillMaxWidth(ancho).fillMaxHeight().clip(forma).background(tone.fill()))
        else {
            val x by rememberInfiniteTransition().animateFloat(-0.4f, 1f, infiniteRepeatable(tween(1400, easing = DkMotion.ease)))
            Box(Modifier.offset(x = maxWidth * x).width(maxWidth * 0.4f).fillMaxHeight().clip(forma).background(tone.fill()))
        }
    }
}

/** `progressField`: etiqueta y detalle (cifras tabulares) encima de la barra. */
@Composable
fun ProgressField(label: String, value: Float?, modifier: Modifier = Modifier, detail: String = "", tone: Tone? = null) =
    Column(modifier.fillMaxWidth(), Arrangement.spacedBy(DkSpace.s1)) {
        Row(Modifier.fillMaxWidth().clearAndSetSemantics {}, Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = DkTheme.colors.textMuted)
            Text(detail, style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"), color = DkTheme.colors.textMuted)
        }
        DkProgress(value, if (detail.isBlank()) label else "$label, $detail", tone = tone)
    }

/** `ring`: anillo de progreso (20 o 40). Se lee como «Etiqueta: 72 %». */
@Composable
fun Ring(value: Float, label: String? = null, modifier: Modifier = Modifier, large: Boolean = false, tone: Tone? = null) {
    val s = if (large) 40.dp else 20.dp
    val fondo = DkTheme.colors.line
    val color = tone.fill()
    val v = value.coerceIn(0f, 1f)
    Canvas(modifier.size(s).semantics { contentDescription = "${label?.let { "$it: " } ?: ""}${(v * 100).toInt()} %" }) {
        val grosor = size.minDimension * 0.18f
        val inset = grosor / 2
        val area = Size(size.width - grosor, size.height - grosor)
        drawArc(fondo, 0f, 360f, false, Offset(inset, inset), area, style = Stroke(grosor))
        drawArc(color, -90f, 360f * v, false, Offset(inset, inset), area, style = Stroke(grosor))
    }
}

/** `spinner`: 18 (o 28) con borde `line` y arco de acento girando. */
@Composable
fun Spinner(modifier: Modifier = Modifier, large: Boolean = false, label: String = DkTheme.strings.loading) {
    val c = DkTheme.colors
    val giro by rememberInfiniteTransition().animateFloat(0f, 360f, infiniteRepeatable(tween(800, easing = LinearEasing)))
    Canvas(modifier.size(if (large) 28.dp else 18.dp).semantics { contentDescription = label }) {
        val w = 2.dp.toPx()
        val area = Size(size.width - w, size.height - w)
        drawArc(c.line, 0f, 360f, false, Offset(w / 2, w / 2), area, style = Stroke(w))
        drawArc(c.accent, giro - 45f, 90f, false, Offset(w / 2, w / 2), area, style = Stroke(w))
    }
}

/** `loading`: spinner + texto, centrado. Nunca más de 300 ms sin texto. */
@Composable
fun Loading(text: String = DkTheme.strings.loadingText, modifier: Modifier = Modifier) = Row(
    modifier.fillMaxWidth().padding(horizontal = DkSpace.s4, vertical = DkSpace.s6).semantics(mergeDescendants = true) {},
    Arrangement.spacedBy(DkSpace.s2, Alignment.CenterHorizontally), Alignment.CenterVertically,
) {
    Spinner(label = text)
    Text(text, style = MaterialTheme.typography.bodyMedium, color = DkTheme.colors.textMuted)
}

/* ───────── Chips ───────── */

/** `chip`: pastilla de 28. Con `pressed` conmuta (acento suave); con `color`, punto de 8; con `onRemove`, botón ✕. */
@Composable
fun Chip(
    label: String, modifier: Modifier = Modifier, pressed: Boolean? = null, color: Color? = null, icon: ImageVector? = null,
    onClick: (() -> Unit)? = null, onRemove: (() -> Unit)? = null, removeLabel: String = DkTheme.strings.remove(label),
) {
    val c = DkTheme.colors
    val on = pressed == true
    val i = remember { MutableInteractionSource() }
    val tinta = if (on) c.accent else c.text
    Row(
        modifier
            .then(if (onClick != null || pressed != null) Modifier.minimumInteractiveComponentSize() else Modifier)
            .press(i).height(28.dp).clip(CircleShape).background(if (on) c.accentSoft else c.surface)
            .border(1.dp, if (on) c.accent else c.line, CircleShape)
            .then(
                when {
                    pressed != null -> Modifier.toggleable(on, i, null, role = Role.Button) { onClick?.invoke() }
                    onClick != null -> Modifier.clickable(i, null, role = Role.Button, onClick = onClick)
                    else -> Modifier
                }
            )
            .padding(start = DkSpace.s3, end = if (onRemove != null) 4.dp else DkSpace.s3),
        Arrangement.spacedBy(6.dp), Alignment.CenterVertically,
    ) {
        if (color != null) Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        if (icon != null) Icon(icon, null, Modifier.size(14.dp), tint = tinta)
        Text(label, style = MaterialTheme.typography.bodyMedium, color = tinta, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (onRemove != null) Box(
            Modifier.size(20.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onRemove).semantics { contentDescription = removeLabel },
            Alignment.Center,
        ) { Icon(DkIcons.X, null, Modifier.size(12.dp), tint = c.textMuted) }
    }
}

data class ChipOption<T>(val value: T, val label: String, val color: Color? = null, val icon: ImageVector? = null)

/** `chipGroup`: filtros. `multiple` para combinar; con `scroll`, una sola fila desplazable. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> ChipGroup(
    options: List<ChipOption<T>>, selected: Set<T>, onChange: (Set<T>) -> Unit, modifier: Modifier = Modifier,
    multiple: Boolean = false, scroll: Boolean = false, label: String? = null,
) {
    val chip: @Composable (ChipOption<T>) -> Unit = { o ->
        val on = o.value in selected
        Chip(o.label, pressed = on, color = o.color, icon = o.icon, onClick = {
            onChange(if (multiple) (if (on) selected - o.value else selected + o.value) else if (on) emptySet() else setOf(o.value))
        })
    }
    val m = modifier.semantics { if (label != null) contentDescription = label }
    if (scroll) Row(m.horizontalScroll(rememberScrollState()), Arrangement.spacedBy(DkSpace.s2)) { options.forEach { chip(it) } }
    else FlowRow(m, Arrangement.spacedBy(DkSpace.s2), Arrangement.spacedBy(DkSpace.s2)) { options.forEach { chip(it) } }
}

/* ───────── Tarjetas, cifras, avatares ───────── */

/** `card`: superficie con borde y filo; medios con proporción, barra de progreso opcional, título (2 líneas) y meta.
 *  Toda la tarjeta es pulsable (`onOpen`); `more` va arriba a la derecha. */
@Composable
fun Card(
    title: String, modifier: Modifier = Modifier, meta: String? = null, ratio: Float = 16f / 9f,
    media: (@Composable () -> Unit)? = null, progress: Float? = null, onOpen: (() -> Unit)? = null,
    openLabel: String = title, more: (@Composable () -> Unit)? = null,
) {
    val c = DkTheme.colors
    val i = remember { MutableInteractionSource() }
    val pulsada by i.collectIsPressedAsState()
    val escala by animateFloatAsState(if (pulsada && !DkTheme.reduceMotion) 0.99f else 1f, tween(DkMotion.BASE, easing = DkMotion.easeOut))
    Box(modifier.scale(escala)) {
        Column(
            Modifier.fillMaxWidth().clip(Pnl).background(c.surface).border(1.dp, c.line, Pnl).edge(c.edge, DkRadius.panel)
                .then(if (onOpen != null) Modifier.clickable(i, null, role = Role.Button, onClick = onOpen).semantics { contentDescription = openLabel } else Modifier),
        ) {
            if (media != null) Box(Modifier.fillMaxWidth().aspectRatio(ratio).background(c.surfaceSunk), Alignment.Center) { media() }
            if (progress != null) DkProgress(progress, title, size = ProgressSize.Sm, rounded = false)
            Column(Modifier.padding(horizontal = DkSpace.s4, vertical = DkSpace.s3), Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = c.text, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (meta != null) Text(meta, style = MaterialTheme.typography.bodySmall, color = c.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        if (more != null) Box(
            Modifier.align(Alignment.TopEnd).padding(DkSpace.s2).shadow(2.dp, Ctl).clip(Ctl).background(c.surface),
        ) { more() }
    }
}

enum class Trend { Up, Down }

/** `stat`: etiqueta, cifra de 28 en 650 (tabular) y variación (verde si sube, roja si baja). */
@Composable
fun Stat(label: String, value: String, modifier: Modifier = Modifier, delta: String? = null, trend: Trend? = null) {
    val c = DkTheme.colors
    Column(
        modifier.clip(Pnl).background(c.surface).border(1.dp, c.line, Pnl)
            .padding(horizontal = DkSpace.s4, vertical = DkSpace.s3).semantics(mergeDescendants = true) {},
        Arrangement.spacedBy(2.dp),
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = c.textMuted)
        Text(value, style = MaterialTheme.typography.headlineLarge.copy(fontFeatureSettings = "tnum", lineHeight = MaterialTheme.typography.headlineMedium.lineHeight),
            color = c.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (delta != null) Text(
            delta, style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
            color = when (trend) { Trend.Up -> c.accent; Trend.Down -> c.danger; null -> c.textMuted },
        )
    }
}

/** Iniciales de un nombre (dos palabras como máximo), como `initials()` del kit. */
fun initials(name: String) = name.trim().split(Regex("\\s+")).take(2).mapNotNull { it.firstOrNull()?.uppercase() }.joinToString("").ifEmpty { "?" }

enum class AvatarSize(val s: Dp) { Sm(24.dp), Md(40.dp), Lg(72.dp) }

/** `avatar`: círculo hundido con iniciales en 650. Se lee con el nombre completo. */
@Composable
fun Avatar(name: String, modifier: Modifier = Modifier, size: AvatarSize = AvatarSize.Md, color: Color = DkTheme.colors.textMuted) {
    val fs = with(LocalDensity.current) { (size.s * 0.4f).toSp() }
    Box(
        modifier.size(size.s).clip(CircleShape).background(DkTheme.colors.surfaceSunk).clearAndSetSemantics { contentDescription = name },
        Alignment.Center,
    ) { Text(initials(name), fontSize = fs, lineHeight = fs, fontWeight = Strong, color = color) }
}

/** `tileIcon`: mosaico de 36 (o 48) con icono o iniciales sobre fondo hundido. */
@Composable
fun TileIcon(modifier: Modifier = Modifier, icon: ImageVector? = null, text: String? = null, color: Color = DkTheme.colors.textMuted, large: Boolean = false, label: String? = null) {
    val s = if (large) 48.dp else 36.dp
    val forma = if (large) Pnl else Ctl
    val fs = with(LocalDensity.current) { (s * 0.4f).toSp() }
    Box(
        modifier.size(s).clip(forma).background(DkTheme.colors.surfaceSunk)
            .clearAndSetSemantics { if (label != null) contentDescription = label },
        Alignment.Center,
    ) {
        if (icon != null) Icon(icon, null, Modifier.size(if (large) 24.dp else 18.dp), tint = color)
        else Text(initials(text ?: ""), fontSize = fs, lineHeight = fs, fontWeight = Strong, color = color)
    }
}

/* ───────── Controles: rango, muestras, opciones, desplegable ───────── */

/** `range`: pista de 4 (acento hasta el valor, `line-strong` después), botón blanco de 18 que crece al arrastrar y valor a la derecha. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DkRange(
    value: Float, onValueChange: (Float) -> Unit, label: String, modifier: Modifier = Modifier,
    min: Float = 0f, max: Float = 100f, step: Float = 1f, format: (Float) -> String = { it.toInt().toString() },
    enabled: Boolean = true, onChangeFinished: (() -> Unit)? = null,
) {
    val c = DkTheme.colors
    val i = remember { MutableInteractionSource() }
    val activo = i.collectIsPressedAsState().value || i.collectIsDraggedAsState().value
    val escala by animateFloatAsState(if (activo) 1.15f else 1f, tween(dur(DkMotion.FAST), easing = DkMotion.ease))
    val pasos = if (step > 0f) (((max - min) / step).toInt() - 1).coerceAtLeast(0) else 0
    Row(modifier.alpha(if (enabled) 1f else 0.45f), Arrangement.spacedBy(DkSpace.s3), Alignment.CenterVertically) {
        Slider(
            value, onValueChange, Modifier.weight(1f).semantics { contentDescription = label; stateDescription = format(value) },
            enabled = enabled, onValueChangeFinished = onChangeFinished, interactionSource = i, steps = pasos, valueRange = min..max,
            thumb = { Box(Modifier.scale(escala).size(18.dp).shadow(1.dp, CircleShape).clip(CircleShape).background(c.knob).border(1.dp, c.lineStrong, CircleShape)) },
            track = { st: SliderState ->
                val f = ((st.value - st.valueRange.start) / (st.valueRange.endInclusive - st.valueRange.start)).coerceIn(0f, 1f)
                Canvas(Modifier.fillMaxWidth().height(4.dp)) {
                    val y = size.height / 2
                    drawLine(c.lineStrong, Offset(0f, y), Offset(size.width, y), size.height, StrokeCap.Round)
                    drawLine(c.accent, Offset(0f, y), Offset(size.width * f, y), size.height, StrokeCap.Round)
                }
            },
        )
        Text(format(value), Modifier.widthIn(min = 32.dp).clearAndSetSemantics {}, style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
            color = c.textMuted, textAlign = TextAlign.End)
    }
}

data class SwatchOption<T>(val value: T, val label: String, val color: Color)

/** `swatches`: muestras de 28 (radio 6); la elegida lleva anillo doble de su color y un visto. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> Swatches(options: List<SwatchOption<T>>, value: T, onChange: (T) -> Unit, modifier: Modifier = Modifier, label: String? = null) {
    val c = DkTheme.colors
    Column(modifier, Arrangement.spacedBy(DkSpace.s2)) {
        if (label != null) Text(label, style = MaterialTheme.typography.titleSmall, color = c.text)
        FlowRow(Modifier.selectableGroup(), Arrangement.spacedBy(DkSpace.s2), Arrangement.spacedBy(DkSpace.s2)) {
            options.forEach { o ->
                val sel = o.value == value
                Box(
                    Modifier.size(if (DkTheme.touch) 40.dp else 32.dp)
                        .selectable(sel, role = Role.RadioButton) { onChange(o.value) }.semantics { contentDescription = o.label },
                    Alignment.Center,
                ) {
                    Box(
                        Modifier.size(28.dp).focusRing(sel, o.color, DkRadius.control).clip(Ctl).background(o.color)
                            .border(1.dp, Color.Black.copy(alpha = 0.08f), Ctl),
                        Alignment.Center,
                    ) { if (sel) Icon(DkIcons.Check, null, Modifier.size(14.dp), tint = c.onSeal) }
                }
            }
        }
    }
}

data class RadioOption<T>(val value: T, val label: String, val hint: String? = null, val disabled: Boolean = false)

/** `radioGroup`: círculo de 18 con borde `line-strong`; elegido, borde y punto de acento (el punto crece con ease-out). */
@Composable
fun <T> RadioGroup(options: List<RadioOption<T>>, value: T, onChange: (T) -> Unit, modifier: Modifier = Modifier, label: String? = null) {
    val c = DkTheme.colors
    Column(modifier.selectableGroup(), Arrangement.spacedBy(if (DkTheme.touch) 0.dp else DkSpace.s3)) {
        if (label != null) Text(label, Modifier.padding(bottom = DkSpace.s1), style = MaterialTheme.typography.titleSmall, color = c.text)
        options.forEach { o ->
            val sel = o.value == value
            val punto by animateFloatAsState(if (sel) 1f else 0f, tween(dur(DkMotion.BASE), easing = DkMotion.easeOut))
            Row(
                Modifier.fillMaxWidth().heightIn(min = if (DkTheme.touch) 48.dp else 24.dp)
                    .selectable(sel, enabled = !o.disabled, role = Role.RadioButton) { onChange(o.value) }
                    .alpha(if (o.disabled) 0.45f else 1f),
                Arrangement.spacedBy(DkSpace.s2), Alignment.CenterVertically,
            ) {
                Box(Modifier.size(18.dp).border(1.5.dp, if (sel) c.accent else c.lineStrong, CircleShape), Alignment.Center) {
                    Box(Modifier.size(8.dp).scale(punto).clip(CircleShape).background(c.accent))
                }
                Column(Modifier.weight(1f), Arrangement.spacedBy(2.dp)) {
                    Text(o.label, style = MaterialTheme.typography.bodyMedium, color = c.text)
                    if (o.hint != null) Text(o.hint, style = MaterialTheme.typography.bodySmall, color = c.textMuted)
                }
            }
        }
    }
}

/** `disclosure`: panel plegable. Cabecera de 48 en peso 500 y chevron que gira 180°. */
@Composable
fun Disclosure(title: String, modifier: Modifier = Modifier, open: Boolean = false, onToggle: ((Boolean) -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val c = DkTheme.colors
    var abierto by rememberSaveable { mutableStateOf(open) }
    val expandedText = DkTheme.strings.expanded
    val collapsedText = DkTheme.strings.collapsed
    val giro by animateFloatAsState(if (abierto) 180f else 0f, tween(dur(DkMotion.BASE), easing = DkMotion.ease))
    Column(modifier.fillMaxWidth().clip(Pnl).background(c.surface).border(1.dp, c.line, Pnl)) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 48.dp)
                .toggleable(abierto, role = Role.Button) { abierto = it; onToggle?.invoke(it) }
                .semantics { stateDescription = if (abierto) expandedText else collapsedText }.padding(horizontal = DkSpace.s4),
            Arrangement.spacedBy(DkSpace.s3), Alignment.CenterVertically,
        ) {
            Text(title, Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.titleMedium, color = c.text)
            Icon(DkIcons.Down, null, Modifier.size(16.dp).rotate(giro), tint = c.textMuted)
        }
        AnimatedVisibility(
            abierto,
            enter = expandVertically(tween(dur(DkMotion.BASE), easing = DkMotion.easeOut)) + fadeIn(tween(dur(DkMotion.BASE))),
            exit = shrinkVertically(tween(dur(DkMotion.BASE), easing = DkMotion.easeIn)) + fadeOut(tween(dur(DkMotion.FAST))),
        ) {
            Column(Modifier.padding(start = DkSpace.s4, end = DkSpace.s4, bottom = DkSpace.s4), Arrangement.spacedBy(DkSpace.s3), content = content)
        }
    }
}

/* ───────── Datos: clave-valor, tabla, barra de herramientas, zona de soltar ───────── */

/** `keyValues`: pares clave (texto secundario) → valor. En estrecho se apilan. Los pares vacíos se omiten. */
@Composable
fun KeyValues(pairs: List<Pair<String, String?>>, modifier: Modifier = Modifier, stackNarrow: Boolean = true, mono: Set<String> = emptySet()) {
    val c = DkTheme.colors
    val t = MaterialTheme.typography
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val apilar = stackNarrow && maxWidth < 600.dp
        Column(verticalArrangement = Arrangement.spacedBy(DkSpace.s2)) {
            pairs.filter { !it.second.isNullOrEmpty() }.forEach { (k, v) ->
                val estilo = if (k in mono) DkTheme.type.mono else t.bodyMedium
                if (apilar) Column(Modifier.semantics(mergeDescendants = true) {}) {
                    Text(k, style = t.bodySmall, color = c.textMuted)
                    Text(v!!, style = estilo, color = c.text)
                } else Row(Modifier.semantics(mergeDescendants = true) {}, Arrangement.spacedBy(DkSpace.s4)) {
                    Text(k, Modifier.widthIn(min = 96.dp, max = 160.dp), style = t.bodyMedium, color = c.textMuted)
                    Text(v!!, Modifier.weight(1f), style = estilo, color = c.text)
                }
            }
        }
    }
}

/** Columna de `Table`: `weight` reparte el ancho; `end` alinea a la derecha (cifras). */
data class TableColumn<T>(val label: String, val weight: Float = 1f, val end: Boolean = false, val cell: (T) -> String)

/** `table`: cabecera en `bg`, celdas de 14 con cifras tabulares, filas pulsables con `onRow`.
 *  Si no cabe (`minWidth`), se desplaza en horizontal dentro de su panel. */
@Composable
fun <T> Table(columns: List<TableColumn<T>>, rows: List<T>, modifier: Modifier = Modifier, label: String? = null, minWidth: Dp = 0.dp, onRow: ((T) -> Unit)? = null) {
    val c = DkTheme.colors
    val t = MaterialTheme.typography
    BoxWithConstraints(
        modifier.fillMaxWidth().clip(Pnl).background(c.surface).border(1.dp, c.line, Pnl)
            .semantics { if (label != null) contentDescription = label },
    ) {
        val ancho = max(maxWidth, minWidth)
        Column(Modifier.horizontalScroll(rememberScrollState()).width(ancho)) {
            Row(Modifier.fillMaxWidth().background(c.bg)) {
                columns.forEach { col ->
                    Text(col.label, Modifier.weight(col.weight).padding(horizontal = DkSpace.s3, vertical = DkSpace.s2).semantics { heading() },
                        style = t.bodySmall.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Medium), color = c.textMuted,
                        textAlign = if (col.end) TextAlign.End else TextAlign.Start, maxLines = 1)
                }
            }
            rows.forEach { r ->
                HorizontalDivider(thickness = 1.dp, color = c.line)
                Row(
                    Modifier.fillMaxWidth().then(if (onRow != null) Modifier.clickable(role = Role.Button) { onRow(r) } else Modifier)
                        .heightIn(min = if (onRow != null && DkTheme.touch) 44.dp else 0.dp).semantics(mergeDescendants = true) {},
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    columns.forEach { col ->
                        Text(col.cell(r), Modifier.weight(col.weight).padding(horizontal = DkSpace.s3, vertical = DkSpace.s2),
                            style = t.bodyMedium.copy(fontFeatureSettings = "tnum"), color = c.text,
                            textAlign = if (col.end) TextAlign.End else TextAlign.Start)
                    }
                }
            }
        }
    }
}

/** `toolbar`: barra flotante de botones de icono (panel con sombra y filo). `flat` sin sombra. Separa con `ToolbarSep()`. */
@Composable
fun Toolbar(modifier: Modifier = Modifier, label: String? = null, flat: Boolean = false, content: @Composable RowScope.() -> Unit) {
    val c = DkTheme.colors
    Row(
        modifier.then(if (flat) Modifier else Modifier.shadow(3.dp, Pnl)).clip(Pnl).background(c.surface).border(1.dp, c.line, Pnl)
            .edge(c.edge, DkRadius.panel).horizontalScroll(rememberScrollState()).padding(4.dp)
            .semantics { if (label != null) contentDescription = label },
        Arrangement.spacedBy(2.dp), Alignment.CenterVertically, content = content,
    )
}

@Composable
fun ToolbarSep() = Box(Modifier.padding(horizontal = DkSpace.s1).width(1.dp).height(20.dp).background(DkTheme.colors.line))

/** `dropzone`: borde discontinuo; en móvil, tocarla abre el selector de archivos (`onClick`). `over` cuando se arrastra encima. */
@Composable
fun Dropzone(
    modifier: Modifier = Modifier, title: String = DkTheme.strings.dropFiles, hint: String? = null, icon: ImageVector = DkIcons.Upload,
    over: Boolean = false, onClick: (() -> Unit)? = null, action: (@Composable () -> Unit)? = null,
) {
    val c = DkTheme.colors
    val borde = if (over) c.accent else c.lineStrong
    Column(
        modifier.fillMaxWidth().clip(Pnl).background(if (over) c.accentSoft else Color.Transparent)
            .drawBehind {
                val w = 1.5.dp.toPx()
                drawRoundRect(
                    borde, Offset(w / 2, w / 2), Size(size.width - w, size.height - w), CornerRadius(DkRadius.panel.toPx()),
                    style = Stroke(w, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))),
                )
            }
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(horizontal = DkSpace.s4, vertical = DkSpace.s6),
        Arrangement.spacedBy(DkSpace.s2), Alignment.CenterHorizontally,
    ) {
        Icon(icon, null, Modifier.size(28.dp), tint = c.accent)
        Text(title, style = MaterialTheme.typography.titleSmall, color = c.text, textAlign = TextAlign.Center)
        if (hint != null) Text(hint, style = MaterialTheme.typography.bodySmall, color = c.textMuted, textAlign = TextAlign.Center)
        action?.invoke()
    }
}
