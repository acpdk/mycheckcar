package dev.acpdk.kit

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em

/* ───────── Kit DK para Compose: un componente por función (UI.md §1.3). Mismos nombres que design/kit. ───────── */

private val Control = RoundedCornerShape(DkRadius.control)
private val Inner = RoundedCornerShape(DkRadius.inner)
private val PanelShape = RoundedCornerShape(DkRadius.panel)

/* ───────── Base: pulsación, filo de luz y anillo de foco ───────── */

/** Lo pulsable cede a scale(0,97) en 120 ms (--acp-press). */
@Composable
fun Modifier.press(interaction: MutableInteractionSource): Modifier {
    val pressed by interaction.collectIsPressedAsState()
    val s by animateFloatAsState(
        if (pressed && !DkTheme.reduceMotion) DkMotion.PRESS else 1f, tween(DkMotion.FAST, easing = DkMotion.ease),
    )
    return graphicsLayer { scaleX = s; scaleY = s }
}

/** --acp-edge: filo de luz interior de 1 px arriba (botones con relleno y lo que flota). */
fun Modifier.edge(color: Color, radius: Dp) = drawWithContent {
    drawContent()
    val r = radius.toPx()
    drawLine(color, Offset(r, 0.5f), Offset(size.width - r, 0.5f), strokeWidth = 1f)
}

/** --acp-focus: anillo doble (2 px de fondo + 2 px de acento) por fuera del control. */
fun Modifier.focusRing(visible: Boolean, color: Color, radius: Dp) = drawBehind {
    if (!visible) return@drawBehind
    val o = 3.dp.toPx()
    drawRoundRect(
        color, topLeft = Offset(-o, -o), size = Size(size.width + 2 * o, size.height + 2 * o),
        cornerRadius = CornerRadius(radius.toPx() + o), style = Stroke(2.dp.toPx()),
    )
}

/* ───────── Marca: sello y logotipo ───────── */

private val SealPath by lazy {
    PathParser().parsePathString("M13.5 0H35l13 13v21.5A13.5 13.5 0 0 1 34.5 48h-21A13.5 13.5 0 0 1 0 34.5v-21A13.5 13.5 0 0 1 13.5 0Z").toPath()
}

/** Cuadrado con radio 28 % y la esquina superior derecha en chaflán («ranura de llave»). */
object SealShape : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val p = Path().apply { addPath(SealPath) }
        p.transform(Matrix().apply { scale(size.width / 48f, size.height / 48f) })
        return Outline.Generic(p)
    }
}

/** Sello (`.seal`): 20 · 26 · 40 · 64. Dos letras en peso 650 sobre el color de la app. */
@Composable
fun Seal(letters: String, modifier: Modifier = Modifier, color: Color = DkTheme.colors.accent, size: Dp = 26.dp) {
    val fs = with(LocalDensity.current) { (size * 0.36f).toSp() }
    Box(modifier.size(size).clip(SealShape).background(color).clearAndSetSemantics {}, Alignment.Center) {
        Text(letters, fontSize = fs, fontWeight = Strong, letterSpacing = (-0.01).em, lineHeight = fs, color = DkTheme.colors.onSeal)
    }
}

/** Logotipo (`.wm`): sello + «DK» en 400 + producto en 650. En estrecho, solo el sello. */
@Composable
fun Wordmark(app: DkApp, modifier: Modifier = Modifier, showText: Boolean = true, sealSize: Dp = 26.dp) =
    Wordmark(app.brand, modifier, showText, sealSize)

/** Logotipo de cualquier marca: sello + familia en 400 (si la hay) + nombre en 650. */
@Composable
fun Wordmark(brand: DkBrand, modifier: Modifier = Modifier, showText: Boolean = true, sealSize: Dp = 26.dp) = Row(
    modifier.semantics(mergeDescendants = true) { contentDescription = brand.fullName },
    Arrangement.spacedBy(DkSpace.s2), Alignment.CenterVertically,
) {
    Seal(brand.letters, color = brand.color, size = sealSize)
    if (showText) Text(
        buildAnnotatedString { brand.family?.let { append("$it ") }; withStyle(SpanStyle(fontWeight = Strong)) { append(brand.name) } },
        Modifier.clearAndSetSemantics {}, style = MaterialTheme.typography.bodyLarge.copy(fontSize = MaterialTheme.typography.headlineSmall.fontSize),
    )
}

/* ───────── Botones (`.btn`) ───────── */

enum class BtnKind { Primary, Secondary, Ghost, Danger, DangerFill }
enum class BtnSize { Sm, Md, Lg }

/** Botón DK. Principal: uno por vista. `DangerFill` solo en el diálogo de confirmación. */
@Composable
fun DkButton(
    text: String, onClick: () -> Unit, modifier: Modifier = Modifier,
    kind: BtnKind = BtnKind.Primary, size: BtnSize = if (DkTheme.touch) BtnSize.Lg else BtnSize.Md,
    icon: ImageVector? = null, enabled: Boolean = true, loading: Boolean = false, block: Boolean = false,
) {
    val c = DkTheme.colors
    val (bg, fg, border) = when (kind) {
        BtnKind.Primary -> Triple(c.accent, c.onAccent, Color.Transparent)
        BtnKind.Secondary -> Triple(c.surface, c.text, c.line)
        BtnKind.Ghost -> Triple(Color.Transparent, c.accent, Color.Transparent)
        BtnKind.Danger -> Triple(Color.Transparent, c.danger, Color.Transparent)
        BtnKind.DangerFill -> Triple(c.danger, c.onSeal, Color.Transparent)
    }
    val h = when (size) { BtnSize.Sm -> DkControl.sm; BtnSize.Md -> DkControl.md; BtnSize.Lg -> DkControl.lg }
    val style = when (size) {
        BtnSize.Sm -> MaterialTheme.typography.labelMedium
        BtnSize.Md -> MaterialTheme.typography.labelLarge
        BtnSize.Lg -> MaterialTheme.typography.titleMedium
    }
    val i = remember { MutableInteractionSource() }
    val focused by i.collectIsFocusedAsState()
    val padH = if (kind == BtnKind.Ghost || kind == BtnKind.Danger) h * 0.25f else h * 0.4f
    Box(
        modifier
            .then(if (block) Modifier.fillMaxWidth() else Modifier)
            .press(i).focusRing(focused, c.accent, DkRadius.control)
            .height(h).clip(Control).background(bg).border(1.dp, border, Control)
            .then(if (kind == BtnKind.Primary || kind == BtnKind.Secondary) Modifier.edge(c.edge, DkRadius.control) else Modifier)
            .clickable(i, null, enabled && !loading, role = Role.Button, onClick = onClick)
            .alpha(if (enabled) 1f else 0.45f).padding(horizontal = padH),
        Alignment.Center,
    ) {
        Row(Modifier.alpha(if (loading) 0f else 1f), Arrangement.spacedBy(DkSpace.s2), Alignment.CenterVertically) {
            if (icon != null) Icon(icon, null, Modifier.size(16.dp), tint = fg)
            Text(text, style = style, color = fg, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (loading) CircularProgressIndicator(
            Modifier.size(14.dp), color = if (kind == BtnKind.Primary || kind == BtnKind.DangerFill) fg else c.accent, strokeWidth = 2.dp,
        )
    }
}

/** Botón de icono (`.icon-btn`): 32 (44 táctil) o pequeño 28 (40). Siempre con etiqueta. */
@Composable
fun IconBtn(
    icon: ImageVector, label: String, onClick: () -> Unit, modifier: Modifier = Modifier,
    pressed: Boolean? = null, dot: Color? = null, small: Boolean = false, enabled: Boolean = true,
) {
    val c = DkTheme.colors
    val h = if (small) (if (DkTheme.touch) 40.dp else 28.dp) else (if (DkTheme.touch) 44.dp else DkControl.sm)
    val on = pressed == true
    val i = remember { MutableInteractionSource() }
    Box(
        modifier.press(i).size(h).clip(Control).background(if (on) c.accentSoft else Color.Transparent)
            .then(
                if (pressed != null) Modifier.toggleable(on, i, null, enabled, Role.Button) { onClick() }
                else Modifier.clickable(i, null, enabled, role = Role.Button, onClick = onClick)
            )
            .semantics { contentDescription = label }.alpha(if (enabled) 1f else 0.45f),
        Alignment.Center,
    ) {
        Icon(icon, null, Modifier.size(if (small) 16.dp else 18.dp), tint = if (on) c.accent else c.textMuted)
        if (dot != null) Box(
            Modifier.align(Alignment.TopEnd).padding(if (DkTheme.touch) 9.dp else 5.dp).size(7.dp)
                .border(2.dp, c.bg, CircleShape).clip(CircleShape).background(dot),
        )
    }
}

/** Botón flotante (`.fab`): solo en estrecho y solo para la acción primaria. */
@Composable
fun Fab(text: String, icon: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = DkTheme.colors
    val i = remember { MutableInteractionSource() }
    Row(
        modifier.press(i).heightIn(min = 56.dp).shadow(4.dp, PanelShape).clip(PanelShape).background(c.accent)
            .edge(c.edge, DkRadius.panel).clickable(i, null, role = Role.Button, onClick = onClick).padding(horizontal = DkSpace.s5),
        Arrangement.spacedBy(DkSpace.s2), Alignment.CenterVertically,
    ) {
        Icon(icon, null, Modifier.size(18.dp), tint = c.onAccent)
        Text(text, style = MaterialTheme.typography.titleMedium, color = c.onAccent)
    }
}

/* ───────── Campos (`.field`) ───────── */

/** Campo: etiqueta siempre visible encima, fondo hundido, borde transparente, anillo de acento en foco.
 *  `mono` para datos (claves, códigos). `password` añade «Mostrar / Ocultar». */
@Composable
fun Field(
    label: String, value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier,
    hint: String? = null, error: String? = null, placeholder: String? = null,
    mono: Boolean = false, password: Boolean = false, singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    val strings = DkTheme.strings
    val c = DkTheme.colors
    val t = MaterialTheme.typography
    var visible by rememberSaveable { mutableStateOf(false) }
    val i = remember { MutableInteractionSource() }
    val focused by i.collectIsFocusedAsState()
    val style = (if (mono) DkTheme.type.mono.copy(fontSize = t.bodyLarge.fontSize, letterSpacing = 0.06.em) else t.bodyLarge).copy(color = c.text)
    Column(modifier, Arrangement.spacedBy(6.dp)) {
        Text(label, style = t.titleSmall, color = c.text)
        BasicTextField(
            value, onValueChange,
            Modifier.fillMaxWidth().semantics { contentDescription = label; if (error != null) error(error) },
            textStyle = style, cursorBrush = SolidColor(c.accent), singleLine = singleLine, interactionSource = i,
            visualTransformation = if (password && !visible) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = if (password) KeyboardOptions(keyboardType = KeyboardType.Password) else keyboardOptions,
            decorationBox = { inner ->
                Row(
                    Modifier.heightIn(min = if (DkTheme.touch) DkControl.lg else DkControl.md)
                        .focusRing(focused, c.accent, DkRadius.control).clip(Control).background(c.surfaceSunk)
                        .border(1.dp, if (error != null) c.danger else Color.Transparent, Control)
                        .padding(start = DkSpace.s3, end = if (password) DkSpace.s1 else DkSpace.s3),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.weight(1f).padding(vertical = DkSpace.s2)) {
                        if (value.isEmpty() && placeholder != null) Text(placeholder, style = style, color = c.textFaint)
                        inner()
                    }
                    if (password) Box(Modifier.semantics { contentDescription = if (visible) strings.hidePassword else strings.showPassword }) {
                        DkButton(if (visible) DkTheme.strings.hide else DkTheme.strings.show, { visible = !visible }, kind = BtnKind.Ghost, size = BtnSize.Sm)
                    }
                }
            },
        )
        val nota = error ?: hint
        if (nota != null) Text(nota, style = t.bodySmall, color = if (error != null) c.danger else c.textMuted)
    }
}

/* ───────── Selección ───────── */

/** Interruptor (`.switch`): 36 × 20, botón blanco que se estira al pulsar. */
@Composable
fun DkSwitch(checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val c = DkTheme.colors
    val i = remember { MutableInteractionSource() }
    val pressed by i.collectIsPressedAsState()
    val ancho by animateDpAsState(if (pressed) 20.dp else 16.dp, tween(dur(DkMotion.FAST), easing = DkMotion.ease))
    val x by animateDpAsState(
        if (checked) (if (pressed) 12.dp else 16.dp) else 0.dp, tween(dur(DkMotion.SLOW), easing = DkMotion.easeOut),
    )
    val pista by animateColorAsState(if (checked) c.accent else c.lineStrong, tween(dur(DkMotion.BASE), easing = DkMotion.ease))
    Box(
        modifier.then(
            if (onCheckedChange != null) Modifier.minimumInteractiveComponentSize()
                .toggleable(checked, i, null, enabled, Role.Switch, onCheckedChange) else Modifier
        ).alpha(if (enabled) 1f else 0.45f),
        Alignment.Center,
    ) {
        Box(Modifier.size(36.dp, 20.dp).clip(CircleShape).background(pista).padding(2.dp)) {
            Box(Modifier.offset(x = x).size(ancho, 16.dp).shadow(1.dp, CircleShape).clip(CircleShape).background(c.knob))
        }
    }
}

/** Casilla (`.check-box`): 18 px, radio 4, el visto se dibuja. Toda la fila es pulsable. */
@Composable
fun CheckRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier, small: String? = null) {
    val c = DkTheme.colors
    Row(
        modifier.fillMaxWidth().heightIn(min = if (DkTheme.touch) 48.dp else 32.dp)
            .toggleable(checked, role = Role.Checkbox, onValueChange = onCheckedChange),
        Arrangement.spacedBy(DkSpace.s2), Alignment.CenterVertically,
    ) {
        Checkbox(
            checked, null,
            colors = CheckboxDefaults.colors(checkedColor = c.accent, uncheckedColor = c.lineStrong, checkmarkColor = c.onAccent),
        )
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = c.text)
            if (small != null) Text(small, style = MaterialTheme.typography.bodySmall, color = c.textMuted)
        }
    }
}

/** Control segmentado (`.seg`): pista hundida y pulgar de superficie que se desliza (ease-out, 200 ms). 2–4 opciones. */
@Composable
fun <T> Seg(options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit, modifier: Modifier = Modifier) {
    val c = DkTheme.colors
    val h = if (DkTheme.touch) 34.dp else 26.dp
    val idx = options.indexOfFirst { it.first == selected }.coerceAtLeast(0)
    BoxWithConstraints(modifier.fillMaxWidth().clip(Control).background(c.surfaceSunk).padding(3.dp).selectableGroup()) {
        val gap = 2.dp
        val w = (maxWidth - gap * (options.size - 1)) / options.size
        val x by animateDpAsState((w + gap) * idx, tween(dur(DkMotion.BASE), easing = DkMotion.easeOut))
        Box(Modifier.offset(x = x).size(w, h).clip(Inner).background(c.surface).border(1.dp, c.line, Inner).edge(c.edge, DkRadius.inner))
        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
            options.forEachIndexed { n, (valor, texto) ->
                val sel = n == idx
                Box(
                    Modifier.size(w, h).clip(Inner).selectable(sel, role = Role.RadioButton) { onSelect(valor) },
                    Alignment.Center,
                ) {
                    Text(texto, style = MaterialTheme.typography.bodyMedium, color = if (sel) c.text else c.textMuted, maxLines = 1)
                }
            }
        }
    }
}

/* ───────── Insignias y avisos ───────── */

enum class Tone { Ok, Warn, Danger, Plain }

@Composable
private fun Tone.colors(): Pair<Color, Color> = with(DkTheme.colors) {
    when (this@colors) {
        Tone.Ok -> accentSoft to accent
        Tone.Warn -> warnSoft to warn
        Tone.Danger -> dangerSoft to danger
        Tone.Plain -> surfaceSunk to textMuted
    }
}

/** Insignia (`.badge`): punto de color + texto en *sentence case*. Con `onRemove`, botón para quitarla. */
@Composable
fun Badge(text: String, modifier: Modifier = Modifier, tone: Tone = Tone.Ok, onRemove: (() -> Unit)? = null) {
    val removeText = DkTheme.strings.remove(text)
    val (fondo, tinta) = tone.colors()
    Row(
        modifier.clip(Inner).background(fondo).padding(start = 8.dp, end = if (onRemove != null) 0.dp else 8.dp, top = 2.dp, bottom = 2.dp),
        Arrangement.spacedBy(6.dp), Alignment.CenterVertically,
    ) {
        if (tone != Tone.Plain) Box(Modifier.size(6.dp).clip(CircleShape).background(tinta))
        Text(text, style = MaterialTheme.typography.labelMedium, color = tinta, maxLines = 1)
        if (onRemove != null) Box(
            Modifier.size(24.dp).clip(Inner).clickable(role = Role.Button, onClick = onRemove).semantics { contentDescription = removeText },
            Alignment.Center,
        ) { Icon(DkIcons.X, null, Modifier.size(12.dp), tint = tinta) }
    }
}

/** Aviso en línea (`.banner`): dentro de una página, no flota. `Plain` es el neutro. */
@Composable
fun Banner(text: String, modifier: Modifier = Modifier, tone: Tone = Tone.Plain, action: String? = null, onAction: () -> Unit = {}) {
    val c = DkTheme.colors
    val fondo = if (tone == Tone.Plain) c.surfaceSunk else tone.colors().first
    val tinta = if (tone == Tone.Plain) c.textMuted else tone.colors().second
    val (icono, nombre) = when (tone) {
        Tone.Ok -> DkIcons.Shield to DkTheme.strings.toneOk
        Tone.Warn -> DkIcons.Alert to DkTheme.strings.toneWarn
        Tone.Danger -> DkIcons.Alert to DkTheme.strings.toneDanger
        Tone.Plain -> DkIcons.Info to DkTheme.strings.toneInfo
    }
    Row(
        modifier.fillMaxWidth().clip(Control).background(fondo).semantics { liveRegion = LiveRegionMode.Polite }
            .padding(horizontal = DkSpace.s4, vertical = DkSpace.s3),
        Arrangement.spacedBy(DkSpace.s3),
    ) {
        Icon(icono, nombre, Modifier.padding(top = 2.dp).size(18.dp), tint = tinta)
        Text(text, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = c.text)
        if (action != null) DkButton(action, onAction, Modifier.offset(y = (-6).dp), kind = BtnKind.Ghost, size = BtnSize.Sm)
    }
}

/* ───────── Paneles, grupos, filas y listas ───────── */

/** Panel: superficie + borde de 1 px (`line`) + radio 10. La separación es borde, no sombra. */
@Composable
fun Panel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) = Column(
    modifier.fillMaxWidth().clip(PanelShape).background(DkTheme.colors.surface).border(1.dp, DkTheme.colors.line, PanelShape),
    content = content,
)

/** Constructor de filas: el kit pone el divisor de 1 px entre filas (`.setting + .setting`). */
class RowsScope internal constructor() {
    internal val rows = mutableListOf<@Composable () -> Unit>()
    fun row(content: @Composable () -> Unit) { rows += content }
}

/** Grupo de Ajustes (`.group`): título en *sentence case*, panel con filas y nota opcional. Sin título = lista (`.list`). */
@Composable
fun Group(
    title: String? = null, modifier: Modifier = Modifier, hint: String? = null,
    action: (@Composable () -> Unit)? = null, rows: RowsScope.() -> Unit,
) {
    val c = DkTheme.colors
    val filas = RowsScope().apply(rows).rows
    Column(modifier.fillMaxWidth(), Arrangement.spacedBy(DkSpace.s2)) {
        if (title != null || action != null) Row(Modifier.padding(horizontal = DkSpace.s1), verticalAlignment = Alignment.CenterVertically) {
            if (title != null) Text(title, Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.titleSmall, color = c.textMuted)
            action?.invoke()
        }
        Panel {
            filas.forEachIndexed { n, fila ->
                if (n > 0) HorizontalDivider(thickness = 1.dp, color = c.line)
                fila()
            }
        }
        if (hint != null) Text(hint, Modifier.padding(horizontal = DkSpace.s1), style = MaterialTheme.typography.bodySmall, color = c.textMuted)
    }
}

/** Lista (`.list`): panel con filas `RowItem`. */
@Composable
fun DkList(modifier: Modifier = Modifier, rows: RowsScope.() -> Unit) = Group(null, modifier, rows = rows)

/** Fila de ajuste (`.setting`): etiqueta y explicación a la izquierda, control a la derecha. 56 de alto mínimo. */
@Composable
fun SettingRow(
    label: String, modifier: Modifier = Modifier, small: String? = null, mono: Boolean = false,
    color: Color = DkTheme.colors.text, icon: ImageVector? = null, control: (@Composable RowScope.() -> Unit)? = null,
) = Row(
    modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = DkSpace.s4, vertical = DkSpace.s3),
    Arrangement.spacedBy(DkSpace.s4), Alignment.CenterVertically,
) {
    if (icon != null) Icon(icon, null, Modifier.size(20.dp), tint = DkTheme.colors.textMuted)
    Column(Modifier.weight(1f), Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = color)
        if (small != null) Text(
            small, style = if (mono) DkTheme.type.mono.copy(fontSize = MaterialTheme.typography.bodySmall.fontSize, letterSpacing = 0.04.em)
            else MaterialTheme.typography.bodySmall,
            color = DkTheme.colors.textMuted,
        )
    }
    control?.invoke(this)
}

/** `switchRow`: toda la fila conmuta. */
fun RowsScope.switchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit, small: String? = null) = row {
    SettingRow(label, Modifier.toggleable(checked, role = Role.Switch, onValueChange = onCheckedChange), small) {
        DkSwitch(checked, null)
    }
}

/** `linkRow`: abre una subpágina; valor actual a la derecha y chevron. */
fun RowsScope.linkRow(label: String, value: String? = null, small: String? = null, icon: ImageVector? = null, onClick: () -> Unit) = row {
    val c = DkTheme.colors
    SettingRow(label, Modifier.clickable(role = Role.Button, onClick = onClick), small, icon = icon) {
        if (value != null) Text(value, style = MaterialTheme.typography.bodySmall, color = c.textMuted)
        Icon(DkIcons.Down, null, Modifier.size(16.dp).rotate(-90f), tint = c.textMuted)
    }
}

/** `actionRow`: acción en acento (o `danger`). `enabled = false` si no aplica. */
fun RowsScope.actionRow(label: String, danger: Boolean = false, enabled: Boolean = true, small: String? = null, icon: ImageVector? = null, onClick: () -> Unit) = row {
    val c = DkTheme.colors
    val tinta = if (danger) c.danger else c.accent
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .alpha(if (enabled) 1f else 0.45f).padding(horizontal = DkSpace.s4, vertical = DkSpace.s3),
        Arrangement.spacedBy(DkSpace.s4), Alignment.CenterVertically,
    ) {
        if (icon != null) Icon(icon, null, Modifier.size(20.dp), tint = tinta)
        Column(Modifier.weight(1f), Arrangement.spacedBy(2.dp)) {
            Text(label, style = MaterialTheme.typography.titleSmall, color = tinta)
            if (small != null) Text(small, style = MaterialTheme.typography.bodySmall, color = c.textMuted)
        }
    }
}

/** `row`: fila informativa con control opcional (texto, insignia…). */
fun RowsScope.infoRow(label: String, small: String? = null, mono: Boolean = false, icon: ImageVector? = null, control: (@Composable RowScope.() -> Unit)? = null) =
    row { SettingRow(label, small = small, mono = mono, icon = icon, control = control) }

/** `segRow`: en estrecho se apila (etiqueta arriba, segmentado a todo el ancho). */
fun <T> RowsScope.segRow(label: String, options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit, small: String? = null) = row {
    Column(Modifier.fillMaxWidth().padding(horizontal = DkSpace.s4, vertical = DkSpace.s3), Arrangement.spacedBy(DkSpace.s3)) {
        Column(Modifier.semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = DkTheme.colors.text)
            if (small != null) Text(small, style = MaterialTheme.typography.bodySmall, color = DkTheme.colors.textMuted)
        }
        Seg(options, selected, onSelect)
    }
}

/** Fila de lista (`.row-item`): icono o sello · título y subtítulo · meta · ⋯. */
@Composable
fun RowItem(
    title: String, modifier: Modifier = Modifier, sub: String? = null, meta: String? = null,
    leading: (@Composable () -> Unit)? = null, trailing: (@Composable RowScope.() -> Unit)? = null, onClick: (() -> Unit)? = null,
) {
    val c = DkTheme.colors
    Row(
        modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .heightIn(min = 56.dp).padding(start = DkSpace.s4, end = if (trailing != null) DkSpace.s2 else DkSpace.s4, top = DkSpace.s3, bottom = DkSpace.s3),
        Arrangement.spacedBy(DkSpace.s3), Alignment.CenterVertically,
    ) {
        leading?.invoke()
        Column(Modifier.weight(1f), Arrangement.spacedBy(1.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = c.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (sub != null) Text(sub, style = MaterialTheme.typography.bodySmall, color = c.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (meta != null) Text(meta, style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"), color = c.textMuted)
        trailing?.invoke(this)
    }
}

/** Fila de navegación (`.nav-item`): icono 18 · texto · contador. Activa con fondo `accent-soft`. */
@Composable
fun NavItem(icon: ImageVector, label: String, current: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, count: Int? = null) {
    val c = DkTheme.colors
    Row(
        modifier.fillMaxWidth().heightIn(min = if (DkTheme.touch) 44.dp else 36.dp).clip(Control)
            .background(if (current) c.accentSoft else Color.Transparent)
            .selectable(current, role = Role.Tab, onClick = onClick).padding(horizontal = DkSpace.s3),
        Arrangement.spacedBy(DkSpace.s3), Alignment.CenterVertically,
    ) {
        Icon(icon, null, Modifier.size(18.dp), tint = if (current) c.accent else c.textMuted)
        Text(label, Modifier.weight(1f), style = if (current) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
            color = if (current) c.accent else c.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (count != null) Text("$count", style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"), color = c.textMuted)
    }
}

/* ───────── Estados: vacío y carga ───────── */

/** Estado vacío (`.empty`): sello 40, título, una frase que invita a actuar y un botón. Centrado. */
@Composable
fun Empty(
    title: String, text: String, modifier: Modifier = Modifier, app: DkApp = DkApp.Authenticator,
    action: String? = null, onAction: () -> Unit = {}, brand: DkBrand = app.brand,
) = Column(
    modifier.fillMaxWidth().padding(horizontal = DkSpace.s5, vertical = DkSpace.s8),
    Arrangement.spacedBy(DkSpace.s3), Alignment.CenterHorizontally,
) {
    Seal(brand.letters, color = brand.color, size = 40.dp)
    Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall, color = DkTheme.colors.text, textAlign = TextAlign.Center)
    Text(text, Modifier.widthIn(max = 300.dp), style = MaterialTheme.typography.bodyMedium, color = DkTheme.colors.textMuted, textAlign = TextAlign.Center)
    if (action != null) DkButton(action, onAction, Modifier.padding(top = DkSpace.s2))
}

/** Esqueleto (`.skeleton`): fondo hundido con pulso de 1,4 s. Oculto para lectores; el contenedor anuncia «Cargando». */
@Composable
fun Skeleton(modifier: Modifier = Modifier) {
    val c = DkTheme.colors
    val pulso = if (DkTheme.reduceMotion) 0f else rememberInfiniteTransition().animateFloat(
        0f, 0.5f, infiniteRepeatable(tween(700, easing = DkMotion.ease), RepeatMode.Reverse),
    ).value
    Box(modifier.clearAndSetSemantics {}.clip(Inner).background(c.surfaceSunk).drawWithContent { drawRect(c.surface.copy(alpha = pulso)) })
}

/* ───────── Panel de datos ───────── */

/** Cifra grande con unidad pequeña y comparación debajo. Cifras tabulares. */
@Composable
fun Kpi(
    label: String, value: String, modifier: Modifier = Modifier, unit: String? = null,
    comparison: String? = null, good: Boolean? = null,
) {
    val c = DkTheme.colors
    Column(modifier.semantics(mergeDescendants = true) {}, Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.titleSmall, color = c.textMuted)
        Row {
            Text(value, Modifier.alignByBaseline(), style = MaterialTheme.typography.headlineLarge.copy(fontFeatureSettings = "tnum"), color = c.text)
            if (unit != null) Text(unit, Modifier.alignByBaseline().padding(start = DkSpace.s1), style = MaterialTheme.typography.bodyMedium, color = c.textMuted)
        }
        if (comparison != null) Text(
            comparison, style = MaterialTheme.typography.bodySmall,
            color = when (good) { true -> c.accent; false -> c.danger; null -> c.textMuted },
        )
    }
}

/** Barras: una sola serie con acento (hoy o la mayor), el resto neutro. Al tocar una barra se lee su valor. */
@Composable
fun BarChart(
    values: List<Float>, labels: List<String>, modifier: Modifier = Modifier, highlight: Int = values.indices.maxByOrNull { values[it] } ?: -1,
    height: Dp = 96.dp, format: (Float) -> String = { it.toString() }, description: String? = null,
) {
    val c = DkTheme.colors
    var sel by remember { mutableIntStateOf(highlight) }
    val max = values.maxOrNull()?.takeIf { it > 0f } ?: 1f
    Column(modifier.fillMaxWidth(), Arrangement.spacedBy(DkSpace.s2)) {
        Text(
            if (sel in values.indices) "${labels.getOrElse(sel) { "" }} · ${format(values[sel])}" else " ",
            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"), color = c.textMuted,
        )
        Row(
            Modifier.fillMaxWidth().semantics { contentDescription = description ?: values.indices.joinToString { "${labels.getOrElse(it) { "" }} ${format(values[it])}" } },
            Arrangement.spacedBy(6.dp),
        ) {
            values.forEachIndexed { n, v ->
                Column(Modifier.weight(1f), Arrangement.spacedBy(6.dp), Alignment.CenterHorizontally) {
                    Box(
                        Modifier.fillMaxWidth().height(height).clickable(role = Role.Button) { sel = n }.clearAndSetSemantics {},
                        Alignment.BottomCenter,
                    ) {
                        Box(
                            Modifier.fillMaxWidth().fillMaxHeight((v / max).coerceIn(0.04f, 1f)).clip(Inner)
                                .background(if (n == highlight) c.accent else c.lineStrong)
                                .then(if (n == sel && n != highlight) Modifier.border(1.5.dp, c.text, Inner) else Modifier),
                        )
                    }
                    Text(labels.getOrElse(n) { "" }, Modifier.clearAndSetSemantics {}, style = MaterialTheme.typography.bodySmall,
                        color = if (n == highlight) c.accent else c.textMuted)
                }
            }
        }
    }
}

/* ───────── Barras: ventana y página ───────── */

/** Barra superior (`.bar`): 56 útiles + zona de estado. Orden fijo: ☰ · marca · acciones (primaria, secundaria, órdenes, sincronizar, ajustes, bloquear). */
@Composable
fun Bar(app: DkApp, modifier: Modifier = Modifier, onMenu: (() -> Unit)? = null, actions: @Composable RowScope.() -> Unit = {}) =
    Bar(app.brand, modifier, onMenu, actions)

/** Barra superior con cualquier marca (apps a medida). */
@Composable
fun Bar(brand: DkBrand, modifier: Modifier = Modifier, onMenu: (() -> Unit)? = null, actions: @Composable RowScope.() -> Unit = {}) {
    val c = DkTheme.colors
    Column(modifier.fillMaxWidth().background(c.bg).windowInsetsPadding(WindowInsets.statusBars)) {
        BoxWithConstraints {
            val estrecho = maxWidth < 600.dp
            Row(
                Modifier.fillMaxWidth().height(56.dp).padding(start = if (estrecho) DkSpace.s3 else DkSpace.s4, end = DkSpace.s3),
                Arrangement.spacedBy(DkSpace.s3), Alignment.CenterVertically,
            ) {
                if (onMenu != null) IconBtn(DkIcons.Menu, DkTheme.strings.menu, onMenu)
                Wordmark(brand, showText = !estrecho)
                Spacer(Modifier.weight(1f))
                Row(horizontalArrangement = Arrangement.spacedBy(DkSpace.s1), verticalAlignment = Alignment.CenterVertically, content = actions)
            }
        }
        HorizontalDivider(thickness = 1.dp, color = c.line)
    }
}

/** Página (`.page`): barra con Atrás (nunca una X), título y acción opcional; cuerpo de 720 máx. centrado. */
@Composable
fun Page(
    title: String, onBack: () -> Unit, modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {}, content: @Composable ColumnScope.() -> Unit,
) {
    val c = DkTheme.colors
    Column(modifier.fillMaxSize().background(c.bg)) {
        Column(Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
            Row(
                Modifier.fillMaxWidth().height(56.dp).padding(horizontal = DkSpace.s3),
                Arrangement.spacedBy(DkSpace.s2), Alignment.CenterVertically,
            ) {
                IconBtn(DkIcons.Back, DkTheme.strings.back, onBack)
                Text(title, Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.headlineSmall, color = c.text,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                actions()
            }
            HorizontalDivider(thickness = 1.dp, color = c.line)
        }
        Box(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), Alignment.TopCenter) {
            Column(
                Modifier.widthIn(max = 720.dp).fillMaxWidth().navigationBarsPadding()
                    .padding(start = DkSpace.s4, end = DkSpace.s4, top = DkSpace.s5, bottom = DkSpace.s8),
                Arrangement.spacedBy(DkSpace.s6), content = content,
            )
        }
    }
}

/* ───────── Modales: solo cinco tipos (UI.md §6). En estrecho, hoja inferior. ───────── */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Sheet(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val c = DkTheme.colors
    ModalBottomSheet(
        onDismissRequest = onDismiss, sheetMaxWidth = 440.dp,
        shape = RoundedCornerShape(topStart = DkRadius.panel, topEnd = DkRadius.panel),
        containerColor = c.surface, contentColor = c.text, scrimColor = c.scrim, tonalElevation = 0.dp,
        dragHandle = { BottomSheetDefaults.DragHandle(color = c.lineStrong) },
    ) { Column(Modifier.navigationBarsPadding(), content = content) }
}

@Composable
private fun SheetHead(title: String, body: String?) = Column(
    Modifier.padding(start = DkSpace.s5, end = DkSpace.s5), Arrangement.spacedBy(DkSpace.s2),
) {
    Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall, color = DkTheme.colors.text)
    if (body != null) Text(body, style = MaterialTheme.typography.bodyMedium, color = DkTheme.colors.textMuted)
}

@Composable
private fun SheetFoot(content: @Composable RowScope.() -> Unit) = Row(
    Modifier.fillMaxWidth().padding(start = DkSpace.s5, end = DkSpace.s5, top = DkSpace.s4, bottom = DkSpace.s5),
    Arrangement.spacedBy(DkSpace.s2, Alignment.End), content = content,
)

/** Confirmación: título = pregunta, cuerpo = consecuencia, botón = verbo (relleno rojo si destruye). Cancelar a la izquierda. */
@Composable
fun ConfirmSheet(title: String, body: String, action: String, onConfirm: () -> Unit, onDismiss: () -> Unit, danger: Boolean = false) =
    Sheet(onDismiss) {
        SheetHead(title, body)
        SheetFoot {
            DkButton(DkTheme.strings.cancel, onDismiss, kind = BtnKind.Secondary)
            DkButton(action, { onConfirm(); onDismiss() }, kind = if (danger) BtnKind.DangerFill else BtnKind.Primary)
        }
    }

/** Petición: uno a tres campos (renombrar, nueva carpeta, captura rápida). `empty` es el mensaje si se deja vacío. */
@Composable
fun PromptSheet(
    title: String, label: String, action: String, onSubmit: (String) -> Unit, onDismiss: () -> Unit,
    value: String = "", empty: String = DkTheme.strings.promptEmpty,
) {
    var texto by rememberSaveable { mutableStateOf(value) }
    var error by remember { mutableStateOf<String?>(null) }
    Sheet(onDismiss) {
        SheetHead(title, null)
        Field(label, texto, { texto = it; error = null }, Modifier.padding(horizontal = DkSpace.s5, vertical = DkSpace.s4), error = error)
        SheetFoot {
            DkButton(DkTheme.strings.cancel, onDismiss, kind = BtnKind.Secondary)
            DkButton(action, { if (texto.isBlank()) error = empty else { onSubmit(texto); onDismiss() } })
        }
    }
}

/** Selector: elegir una opción (elegir cierra). */
@Composable
fun <T> ChooseSheet(title: String, options: List<Pair<T, String>>, selected: T?, onChoose: (T) -> Unit, onDismiss: () -> Unit) =
    Sheet(onDismiss) {
        val c = DkTheme.colors
        SheetHead(title, null)
        Column(Modifier.padding(horizontal = DkSpace.s3, vertical = DkSpace.s3).selectableGroup(), Arrangement.spacedBy(2.dp)) {
            options.forEach { (v, texto) ->
                val sel = v == selected
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(Control)
                        .selectable(sel, role = Role.RadioButton) { onChoose(v); onDismiss() }.padding(horizontal = DkSpace.s3),
                    Arrangement.spacedBy(DkSpace.s3), Alignment.CenterVertically,
                ) {
                    Text(texto, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, color = c.text)
                    if (sel) Icon(DkIcons.Check, null, Modifier.size(18.dp), tint = c.accent)
                }
            }
        }
        SheetFoot { DkButton(DkTheme.strings.cancel, onDismiss, kind = BtnKind.Secondary) }
    }

/** Opción de menú. Orden: abrir/editar → acciones → separador → mover, compartir, exportar → separador → eliminar (última, en rojo). */
data class MenuItem(val label: String, val icon: ImageVector? = null, val danger: Boolean = false, val separatorBefore: Boolean = false, val onClick: () -> Unit)

/** Menú (`.menu`) en estrecho y táctil: hoja inferior con filas de 48. Máximo 9 opciones, sin submenús. */
@Composable
fun MenuSheet(items: List<MenuItem>, onDismiss: () -> Unit) = Sheet(onDismiss) {
    val c = DkTheme.colors
    Column(Modifier.padding(horizontal = DkSpace.s2, vertical = DkSpace.s2)) {
        items.take(9).forEach { m ->
            if (m.separatorBefore) HorizontalDivider(Modifier.padding(vertical = DkSpace.s1), 1.dp, c.line)
            Row(
                Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(Control)
                    .clickable(role = Role.Button) { m.onClick(); onDismiss() }.padding(horizontal = DkSpace.s3),
                Arrangement.spacedBy(DkSpace.s3), Alignment.CenterVertically,
            ) {
                if (m.icon != null) Icon(m.icon, null, Modifier.size(16.dp), tint = if (m.danger) c.danger else c.textMuted)
                Text(m.label, style = MaterialTheme.typography.bodyLarge, color = if (m.danger) c.danger else c.text)
            }
        }
    }
}

/* ───────── Toast ───────── */

/** Estado del toast. 4 s; 6 s si lleva acción o es error. El verbo coincide con el botón («Copiar» → «Copiado»). */
@Stable
class ToastState internal constructor() {
    internal var current by mutableStateOf<ToastData?>(null)
    private var n = 0
    fun show(message: String, error: Boolean = false, action: String? = null, onAction: () -> Unit = {}) {
        current = ToastData(++n, message, error, action, onAction)
    }
}

internal data class ToastData(val id: Int, val message: String, val error: Boolean, val action: String?, val onAction: () -> Unit)

@Composable
fun rememberToastState() = remember { ToastState() }

/** Toast (`#toast`): abajo a la izquierda, superficie flotante, barra de vida que se consume. */
@Composable
fun ToastHost(state: ToastState, modifier: Modifier = Modifier) {
    val d = state.current ?: return
    val c = DkTheme.colors
    val vida = remember(d.id) { Animatable(1f) }
    LaunchedEffect(d.id) {
        vida.animateTo(0f, tween(if (d.error || d.action != null) 6000 else 4000, easing = LinearEasing))
        if (state.current?.id == d.id) state.current = null
    }
    Column(
        modifier.padding(DkSpace.s4).widthIn(max = 440.dp).shadow(6.dp, PanelShape).clip(PanelShape)
            .background(c.surface).border(1.dp, c.line, PanelShape).edge(c.edge, DkRadius.panel)
            .semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        Row(
            Modifier.padding(start = DkSpace.s4, end = DkSpace.s2, top = DkSpace.s3, bottom = DkSpace.s3),
            Arrangement.spacedBy(DkSpace.s3), Alignment.CenterVertically,
        ) {
            if (d.error) Icon(DkIcons.Alert, DkTheme.strings.error, Modifier.size(18.dp), tint = c.danger)
            Text(d.message, Modifier.weight(1f, fill = false), style = MaterialTheme.typography.bodyMedium, color = c.text)
            if (d.action != null) DkButton(d.action, { d.onAction(); state.current = null }, kind = BtnKind.Ghost, size = BtnSize.Sm)
        }
        Box(Modifier.fillMaxWidth(vida.value).height(2.dp).background(if (d.error) c.danger else c.accent))
    }
}
