// GENERADO por scripts/tokens.py desde tokens/tokens.json (DK 0.2.0). No editar a mano.
package dev.acpdk.kit

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val DkLight = DkColors(
    bg = Color(0xFFF3F5F7),
    surface = Color(0xFFFFFFFF),
    surfaceSunk = Color(0xFFE8ECF0),
    line = Color(0xFFD5DBE2),
    lineStrong = Color(0xFFB4BDC8),
    text = Color(0xFF1A2233),
    textMuted = Color(0xFF5B6677),
    textFaint = Color(0xFF8A94A3),
    accent = Color(0xFF1F7A6B),
    accentHover = Color(0xFF186457),
    accentSoft = Color(0xFFE8F3F0),
    onAccent = Color(0xFFFFFFFF),
    onSeal = Color(0xFFFFFFFF),
    knob = Color(0xFFFFFFFF),
    warn = Color(0xFF945D0B),
    warnSoft = Color(0xFFF6EAD3),
    danger = Color(0xFFB23A33),
    dangerSoft = Color(0xFFF6DFDC),
    scrim = Color(0x7310151D),
    edge = Color(0xB3FFFFFF), dark = false,
)

val DkDark = DkColors(
    bg = Color(0xFF10151D),
    surface = Color(0xFF171E28),
    surfaceSunk = Color(0xFF0B0F15),
    line = Color(0xFF263040),
    lineStrong = Color(0xFF3A4658),
    text = Color(0xFFE6EBF0),
    textMuted = Color(0xFF93A0B2),
    textFaint = Color(0xFF5E6A7C),
    accent = Color(0xFF4DB6A2),
    accentHover = Color(0xFF6CC8B6),
    accentSoft = Color(0xFF16322E),
    onAccent = Color(0xFF08201C),
    onSeal = Color(0xFF0B0F15),
    knob = Color(0xFFFFFFFF),
    warn = Color(0xFFE0A548),
    warnSoft = Color(0xFF33270F),
    danger = Color(0xFFEE7A70),
    dangerSoft = Color(0xFF3A1B19),
    scrim = Color(0x99000000),
    edge = Color(0x0AFFFFFF), dark = true,
)

/** Colores de app: solo para el sello y el icono del sistema. Dentro de la app, el acento es siempre cardenillo. */
enum class DkApp(val producto: String, val sello: String, val claro: Color, val oscuro: Color, val nombreColor: String) {
    Authenticator("Authenticator", "Au", Color(0xFF1F7A6B), Color(0xFF4DB6A2), "Cardenillo"),
    Mail("Mail", "Ma", Color(0xFF3F4FB8), Color(0xFF8C98EC), "Índigo"),
    Drive("Drive", "Dr", Color(0xFFA86A0C), Color(0xFFE0A548), "Ámbar"),
    Passwords("Passwords", "Pa", Color(0xFF2D6A9F), Color(0xFF72A9DA), "Acero"),
    Notes("Notes", "No", Color(0xFF8A3F7A), Color(0xFFCF86C0), "Ciruela"),
    Calendar("Calendar", "Ca", Color(0xFF5E7A2A), Color(0xFFA3C267), "Oliva"),
    Calculator("Calculator", "Cl", Color(0xFF9C5A2C), Color(0xFFD99A6C), "Cobre"),
    Send("Send", "Se", Color(0xFFA8355E), Color(0xFFE57FA3), "Frambuesa"),
    Chat("Chat", "Ch", Color(0xFF56637A), Color(0xFF9AA8BD), "Pizarra"),
    Draw("Draw", "Dw", Color(0xFFB3412B), Color(0xFFEE8A72), "Bermellón"),
    Books("Books", "Bo", Color(0xFF6447A8), Color(0xFFA891E6), "Violeta"),
    Tube("Tube", "Tu", Color(0xFF7D6B12), Color(0xFFD6C25A), "Mostaza"),
    Pdf("PDF", "Pd", Color(0xFF8E2B3A), Color(0xFFE58A95), "Granate"),
    ;
    val color: Color @Composable @ReadOnlyComposable get() = if (DkTheme.colors.dark) oscuro else claro
}

/** Colores de calendario (marcas, no texto). */
val DkCalNombres = listOf("Oliva", "Índigo", "Ámbar", "Acero", "Ciruela", "Frambuesa", "Pizarra", "Cardenillo")
val DkCalClaro = listOf(Color(0xFF5E7A2A), Color(0xFF3F4FB8), Color(0xFFA86A0C), Color(0xFF2D6A9F), Color(0xFF8A3F7A), Color(0xFFA8355E), Color(0xFF56637A), Color(0xFF1F7A6B))
val DkCalOscuro = listOf(Color(0xFFA3C267), Color(0xFF8C98EC), Color(0xFFE0A548), Color(0xFF72A9DA), Color(0xFFCF86C0), Color(0xFFE57FA3), Color(0xFF9AA8BD), Color(0xFF4DB6A2))

/** DK Draw: tinta y fondo; no cambian con el tema. */
val DkInk = listOf(Color(0xFF1A2233), Color(0xFFB23A33), Color(0xFF5E7A2A), Color(0xFF2D6A9F), Color(0xFFA86A0C), Color(0xFF8A3F7A))
val DkWash = listOf(Color(0x00000000), Color(0xFFF6DFDC), Color(0xFFE3ECD3), Color(0xFFDBE8F4), Color(0xFFF6EAD3), Color(0xFFF0DFEC))

/** DK Books: sepia (fija) y muestras del selector de tema. */
object DkLectura {
    val sepiaBg = Color(0xFFF4ECD8); val sepiaText = Color(0xFF3B2F22); val sepiaMuted = Color(0xFF6E5D49); val sepiaLine = Color(0xFFDDCFAF)
    val paperBg = Color(0xFFFFFFFF); val paperText = Color(0xFF1A2233); val nightBg = Color(0xFF10151D); val nightText = Color(0xFFE6EBF0)
}

object DkSpace { val s1 = 4.dp; val s2 = 8.dp; val s3 = 12.dp; val s4 = 16.dp; val s5 = 24.dp; val s6 = 32.dp; val s7 = 48.dp; val s8 = 64.dp; val s9 = 96.dp }
object DkRadius { val inner = 4.dp; val control = 6.dp; val panel = 10.dp; const val SEAL = 0.28f }
object DkControl { val sm = 32.dp; val md = 40.dp; val lg = 48.dp }

object DkMotion {
    const val FAST = 120; const val BASE = 200; const val SLOW = 320; const val STAGGER = 30; const val PRESS = 0.97f
    val ease = CubicBezierEasing(0.2f, 0f, 0f, 1f)       // cambios dentro de un control
    val easeOut = CubicBezierEasing(0.16f, 1f, 0.3f, 1f) // lo que entra
    val easeIn = CubicBezierEasing(0.4f, 0f, 1f, 1f)     // lo que sale
}

/** Escala tipográfica, pesos, interlineados y tracking (en em). */
object DkFont {
    const val XS = 13; const val SM = 14; const val BASE = 16; const val MD = 19; const val LG = 23; const val XL = 28; const val S2XL = 40; const val S3XL = 56; const val S4XL = 80
    const val W_REGULAR = 400; const val W_MEDIUM = 500; const val W_STRONG = 650
    const val LH_DISPLAY = 1.04f; const val LH_TIGHT = 1.15f; const val LH_SNUG = 1.3f; const val LH_BODY = 1.55f
    const val TRACK_TIGHT = -0.035f; const val TRACK_DISPLAY = -0.02f; const val TRACK_CODE = 0.08f
}
