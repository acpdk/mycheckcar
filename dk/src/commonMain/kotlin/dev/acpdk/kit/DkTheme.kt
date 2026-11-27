package dev.acpdk.kit

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dev.acpdk.kit.recursos.Res
import dev.acpdk.kit.recursos.hanken_grotesk_400
import dev.acpdk.kit.recursos.hanken_grotesk_500
import dev.acpdk.kit.recursos.hanken_grotesk_650
import dev.acpdk.kit.recursos.ibm_plex_mono_500
import org.jetbrains.compose.resources.Font

/* ───────── DK · sistema de diseño ACPDK para Compose Multiplatform (Android · iOS · escritorio) ─────────
 * Fuente de verdad: ACPDK/design/tokens.css · tokens.json · DESIGN.md · UI.md (v0.2).
 * Cualquier token nuevo se añade allí primero y después aquí. */

/** Orden del segmentado de Ajustes según UI.md: Claro · Sistema · Oscuro. Sin negro puro (DESIGN.md). */
enum class Tema { Claro, Sistema, Oscuro }

/* ───────── Color (--acp-*) ───────── */

@Immutable
data class DkColors(
    val bg: Color, val surface: Color, val surfaceSunk: Color, val line: Color, val lineStrong: Color,
    val text: Color, val textMuted: Color, val textFaint: Color,
    val accent: Color, val accentHover: Color, val accentSoft: Color, val onAccent: Color,
    val onSeal: Color, val knob: Color,
    val warn: Color, val warnSoft: Color, val danger: Color, val dangerSoft: Color,
    val scrim: Color, val edge: Color, val dark: Boolean,
)

// DkLight, DkDark, DkApp, DkCal*, DkInk, DkWash, DkLectura, DkSpace, DkRadius, DkControl, DkMotion y DkFont
// se generan en DkTokens.kt desde tokens/tokens.json (python3 scripts/tokens.py).

/* ───────── Tipografía: Hanken Grotesk 400 · 500 · 650 + IBM Plex Mono 500 (solo datos) ───────── */

val Strong = FontWeight(DkFont.W_STRONG)

@Immutable
data class DkType(
    /** Códigos, claves, hashes, rutas: IBM Plex Mono 500, tracking 0,08 em, cifras tabulares. */
    val mono: TextStyle,
    /** Código grande (TOTP): 28 px en mono. */
    val monoLarge: TextStyle,
    /** Registro editorial (bienvenida, bloqueo): 40 px, 650, tracking −0,035 em. */
    val display: TextStyle,
)

@Immutable
private data class Dk(val colors: DkColors, val type: DkType, val touch: Boolean, val reduceMotion: Boolean, val strings: DkStrings)

private val LocalDk = staticCompositionLocalOf<Dk> { error("Envuelve la app en DkTheme { … }") }

/** Acceso a los tokens que Material 3 no tiene: `DkTheme.colors.lineStrong`, `DkTheme.type.mono`… */
object DkTheme {
    val colors: DkColors @Composable @ReadOnlyComposable get() = LocalDk.current.colors
    val type: DkType @Composable @ReadOnlyComposable get() = LocalDk.current.type
    /** Puntero grueso (móvil): botones de icono de 44 y controles de 48. */
    val touch: Boolean @Composable @ReadOnlyComposable get() = LocalDk.current.touch
    /** «Reducir movimiento»: duraciones a 0 y sin pulsación. */
    val reduceMotion: Boolean @Composable @ReadOnlyComposable get() = LocalDk.current.reduceMotion
    /** Textos del kit en el idioma de la app (`DkStrings.Es` por defecto). */
    val strings: DkStrings @Composable @ReadOnlyComposable get() = LocalDk.current.strings
}

/** Duración respetando «reducir movimiento». */
@Composable @ReadOnlyComposable
fun dur(ms: Int) = if (DkTheme.reduceMotion) 0 else ms

@Composable
fun DkTheme(
    tema: Tema = Tema.Sistema,
    touch: Boolean = true,
    reduceMotion: Boolean = systemReduceMotion(),
    strings: DkStrings = DkStrings.Es,
    content: @Composable () -> Unit,
) {
    val c = when (tema) { Tema.Claro -> DkLight; Tema.Oscuro -> DkDark; Tema.Sistema -> if (isSystemInDarkTheme()) DkDark else DkLight }
    val sans = FontFamily(
        Font(Res.font.hanken_grotesk_400, FontWeight.Normal),
        Font(Res.font.hanken_grotesk_500, FontWeight.Medium),
        Font(Res.font.hanken_grotesk_650, Strong),
    )
    val mono = FontFamily(Font(Res.font.ibm_plex_mono_500, FontWeight.Medium))
    val typography = remember(sans) { tipografia(sans) }
    val type = remember(mono) {
        val m = TextStyle(fontFamily = mono, fontWeight = FontWeight.Medium, fontFeatureSettings = "tnum")
        DkType(
            mono = m.copy(fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = DkFont.TRACK_CODE.em),
            monoLarge = m.copy(fontSize = 28.sp, lineHeight = 32.sp, letterSpacing = DkFont.TRACK_CODE.em),
            display = TextStyle(fontFamily = sans, fontWeight = Strong, fontSize = DkFont.S2XL.sp, lineHeight = (DkFont.S2XL * DkFont.LH_TIGHT).sp, letterSpacing = DkFont.TRACK_TIGHT.em),
        )
    }
    CompositionLocalProvider(LocalDk provides Dk(c, type, touch, reduceMotion, strings)) {
        MaterialTheme(colorScheme = esquema(c), typography = typography, shapes = Formas, content = content)
    }
}

/** Mapea los tokens --acp-* a los roles de Material 3, para que cualquier componente M3 que uses salga en DK. */
private fun esquema(c: DkColors) = lightColorScheme(
    primary = c.accent, onPrimary = c.onAccent, primaryContainer = c.accentSoft, onPrimaryContainer = c.accent,
    secondary = c.accent, onSecondary = c.onAccent, secondaryContainer = c.accentSoft, onSecondaryContainer = c.accent,
    tertiary = c.warn, onTertiary = c.onSeal, tertiaryContainer = c.warnSoft, onTertiaryContainer = c.warn,
    error = c.danger, onError = c.onSeal, errorContainer = c.dangerSoft, onErrorContainer = c.danger,
    background = c.bg, onBackground = c.text, surface = c.surface, onSurface = c.text,
    surfaceVariant = c.surfaceSunk, onSurfaceVariant = c.textMuted, surfaceTint = Color.Transparent,
    inverseSurface = c.text, inverseOnSurface = c.bg, inversePrimary = c.accentHover,
    outline = c.lineStrong, outlineVariant = c.line, scrim = c.scrim,
    surfaceBright = c.surface, surfaceDim = c.surfaceSunk,
    surfaceContainerLowest = c.surface, surfaceContainerLow = c.surface, surfaceContainer = c.surface,
    surfaceContainerHigh = c.surface, surfaceContainerHighest = c.surface,
)

/** Escala 1,2 sobre 16: 13 · 14 · 16 · 19 · 23 · 28 · 40 · 56 · 80. Títulos −0,02 em e interlineado 1,15; cuerpo 1,55;
 *  40 o más, −0,035 em. Sin mayúsculas sostenidas en etiquetas. */
private fun tipografia(f: FontFamily): Typography {
    fun s(size: Int, lh: Float, w: FontWeight = FontWeight.Normal, em: Float = 0f) = TextStyle(
        fontFamily = f, fontSize = size.sp, lineHeight = (size * lh).sp, fontWeight = w, letterSpacing = (em * size).sp,
    )
    val F = DkFont
    return Typography(
        displayLarge = s(F.S4XL, F.LH_DISPLAY, Strong, F.TRACK_TIGHT),   // solo registro editorial
        displayMedium = s(F.S3XL, F.LH_DISPLAY, Strong, F.TRACK_TIGHT),
        displaySmall = s(F.S2XL, F.LH_TIGHT, Strong, F.TRACK_TIGHT),
        headlineLarge = s(F.XL, F.LH_SNUG, Strong, F.TRACK_DISPLAY),     // título de vista
        headlineMedium = s(F.LG, F.LH_TIGHT, Strong, F.TRACK_DISPLAY),
        headlineSmall = s(F.MD, F.LH_SNUG, Strong, F.TRACK_DISPLAY),     // barra de página, diálogos, estado vacío
        titleLarge = s(F.MD, F.LH_SNUG, Strong, F.TRACK_DISPLAY),
        titleMedium = s(F.BASE, F.LH_SNUG, FontWeight.Medium),
        titleSmall = s(F.SM, F.LH_SNUG, FontWeight.Medium),               // título de fila, etiqueta de campo, cabecera de grupo
        bodyLarge = s(F.BASE, F.LH_BODY),
        bodyMedium = s(F.SM, F.LH_BODY),
        bodySmall = s(F.XS, 1.4f),
        labelLarge = s(F.SM, F.LH_SNUG, FontWeight.Medium),               // botón normal
        labelMedium = s(F.XS, F.LH_SNUG, FontWeight.Medium),              // botón pequeño, insignias, contadores
        labelSmall = s(F.XS, F.LH_SNUG, FontWeight.Medium),
    )
}

/** Radios con jerarquía: interior 4 · controles 6 · paneles 10. Nada es pastilla salvo interruptores y progreso. */
private val Formas = Shapes(
    extraSmall = RoundedCornerShape(DkRadius.inner),
    small = RoundedCornerShape(DkRadius.control),
    medium = RoundedCornerShape(DkRadius.panel),
    large = RoundedCornerShape(DkRadius.panel),
    extraLarge = RoundedCornerShape(DkRadius.panel),
)
