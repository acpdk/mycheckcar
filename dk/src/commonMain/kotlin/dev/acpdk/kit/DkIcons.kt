package dev.acpdk.kit

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/* Iconos del kit DK, generados desde design/kit/js/icons.js (24 × 24, trazo 1,75, extremos redondeados).
 * Sin iconos de terceros: regla 3 de DESIGN.md («Nada sale sin permiso»). */

private fun icono(vararg trazos: String): ImageVector =
    ImageVector.Builder(defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f).apply {
        trazos.forEach {
            addPath(
                pathData = addPathNodes(it), fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round,
            )
        }
    }.build()

object DkIcons {
    val Back: ImageVector by lazy { icono("M19 12H5m6-6-6 6 6 6") }
    val Menu: ImageVector by lazy { icono("M4 7h16M4 12h16M4 17h16") }
    val More: ImageVector by lazy { icono("M4.0 12.0a1.0 1.0 0 1 0 2.0 0a1.0 1.0 0 1 0 -2.0 0Z", "M11.0 12.0a1.0 1.0 0 1 0 2.0 0a1.0 1.0 0 1 0 -2.0 0Z", "M18.0 12.0a1.0 1.0 0 1 0 2.0 0a1.0 1.0 0 1 0 -2.0 0Z") }
    val Search: ImageVector by lazy { icono("M4.5 11.0a6.5 6.5 0 1 0 13.0 0a6.5 6.5 0 1 0 -13.0 0Z", "m20 20-4.2-4.2") }
    val Command: ImageVector by lazy { icono("M4.5 10.5a6.0 6.0 0 1 0 12.0 0a6.0 6.0 0 1 0 -12.0 0Z", "m19.5 19.5-4.2-4.2M10.5 7.5v6M7.5 10.5h6") }
    val Gear: ImageVector by lazy { icono("M9.0 12.0a3.0 3.0 0 1 0 6.0 0a3.0 3.0 0 1 0 -6.0 0Z", "M19.4 15a1.7 1.7 0 0 0 .3 1.8l.1.1a2 2 0 1 1-2.8 2.8l-.1-.1a1.7 1.7 0 0 0-1.8-.3 1.7 1.7 0 0 0-1 1.5V21a2 2 0 1 1-4 0v-.1a1.7 1.7 0 0 0-1.1-1.5 1.7 1.7 0 0 0-1.8.3l-.1.1a2 2 0 1 1-2.8-2.8l.1-.1a1.7 1.7 0 0 0 .3-1.8 1.7 1.7 0 0 0-1.5-1H3a2 2 0 1 1 0-4h.1a1.7 1.7 0 0 0 1.5-1.1 1.7 1.7 0 0 0-.3-1.8l-.1-.1a2 2 0 1 1 2.8-2.8l.1.1a1.7 1.7 0 0 0 1.8.3H9a1.7 1.7 0 0 0 1-1.5V3a2 2 0 1 1 4 0v.1a1.7 1.7 0 0 0 1 1.5 1.7 1.7 0 0 0 1.8-.3l.1-.1a2 2 0 1 1 2.8 2.8l-.1.1a1.7 1.7 0 0 0-.3 1.8V9a1.7 1.7 0 0 0 1.5 1H21a2 2 0 1 1 0 4h-.1a1.7 1.7 0 0 0-1.5 1Z") }
    val Lock: ImageVector by lazy { icono("M7.0 10.5h10.0a2.0 2.0 0 0 1 2.0 2.0v6.0a2.0 2.0 0 0 1 -2.0 2.0h-10.0a2.0 2.0 0 0 1 -2.0 -2.0v-6.0a2.0 2.0 0 0 1 2.0 -2.0Z", "M8 10.5V8a4 4 0 0 1 8 0v2.5") }
    val Sync: ImageVector by lazy { icono("M20 11a8 8 0 0 0-14.3-4.5L4 8.5M4 4v4.5h4.5M4 13a8 8 0 0 0 14.3 4.5l1.7-2M20 20v-4.5h-4.5") }
    val Check: ImageVector by lazy { icono("m5 12.5 4.5 4.5L19 7.5") }
    val Plus: ImageVector by lazy { icono("M12 5v14M5 12h14") }
    val Trash: ImageVector by lazy { icono("M5 7h14M10 7V4h4v3m-7 0 1 13h8l1-13") }
    val Edit: ImageVector by lazy { icono("M4 20h4L19 9l-4-4L4 16v4Z") }
    val Copy: ImageVector by lazy { icono("M10.0 8.0h7.0a2.0 2.0 0 0 1 2.0 2.0v7.0a2.0 2.0 0 0 1 -2.0 2.0h-7.0a2.0 2.0 0 0 1 -2.0 -2.0v-7.0a2.0 2.0 0 0 1 2.0 -2.0Z", "M5 15V6a1 1 0 0 1 1-1h9") }
    val Download: ImageVector by lazy { icono("M12 4v11m0 0-4-4m4 4 4-4M5 20h14") }
    val Upload: ImageVector by lazy { icono("M12 16V5m0 0-4 4m4-4 4 4M5 20h14") }
    val Info: ImageVector by lazy { icono("M3.5 12.0a8.5 8.5 0 1 0 17.0 0a8.5 8.5 0 1 0 -17.0 0Z", "M12 11v5M12 8h.01") }
    val Alert: ImageVector by lazy { icono("M12 4 2.5 20h19L12 4Z", "M12 10v4M12 17h.01") }
    val Undo: ImageVector by lazy { icono("M9 14 4 9l5-5", "M4 9h10a6 6 0 0 1 0 12h-3") }
    val Sun: ImageVector by lazy { icono("M8.0 12.0a4.0 4.0 0 1 0 8.0 0a4.0 4.0 0 1 0 -8.0 0Z", "M12 2v2M12 20v2M4.9 4.9l1.4 1.4M17.7 17.7l1.4 1.4M2 12h2M20 12h2M4.9 19.1l1.4-1.4M17.7 6.3l1.4-1.4") }
    val Moon: ImageVector by lazy { icono("M20 14.5A8 8 0 1 1 9.5 4a6.5 6.5 0 0 0 10.5 10.5Z") }
    val Devices: ImageVector by lazy { icono("M4.5 5.0h10.0a1.5 1.5 0 0 1 1.5 1.5v7.0a1.5 1.5 0 0 1 -1.5 1.5h-10.0a1.5 1.5 0 0 1 -1.5 -1.5v-7.0a1.5 1.5 0 0 1 1.5 -1.5Z", "M16.5 9.0h3.0a1.5 1.5 0 0 1 1.5 1.5v8.0a1.5 1.5 0 0 1 -1.5 1.5h-3.0a1.5 1.5 0 0 1 -1.5 -1.5v-8.0a1.5 1.5 0 0 1 1.5 -1.5Z", "M7 19h6") }
    val Shield: ImageVector by lazy { icono("M12 3 4.5 6v5.5c0 4.6 3.2 8.3 7.5 9.5 4.3-1.2 7.5-4.9 7.5-9.5V6L12 3Z") }
    val Archive: ImageVector by lazy { icono("M4.0 4.0h16.0a1.0 1.0 0 0 1 1.0 1.0v3.0a1.0 1.0 0 0 1 -1.0 1.0h-16.0a1.0 1.0 0 0 1 -1.0 -1.0v-3.0a1.0 1.0 0 0 1 1.0 -1.0Z", "M5 9v10h14V9M10 13h4") }
    val Folder: ImageVector by lazy { icono("M3 7a2 2 0 0 1 2-2h4l2 2h8a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V7Z") }
    val Star: ImageVector by lazy { icono("m12 4 2.5 5 5.5.8-4 3.9.9 5.5L12 16.6 7.1 19.2l.9-5.5-4-3.9 5.5-.8L12 4Z") }
    val Qr: ImageVector by lazy { icono("M5.0 4.0h4.0a1.0 1.0 0 0 1 1.0 1.0v4.0a1.0 1.0 0 0 1 -1.0 1.0h-4.0a1.0 1.0 0 0 1 -1.0 -1.0v-4.0a1.0 1.0 0 0 1 1.0 -1.0Z", "M15.0 4.0h4.0a1.0 1.0 0 0 1 1.0 1.0v4.0a1.0 1.0 0 0 1 -1.0 1.0h-4.0a1.0 1.0 0 0 1 -1.0 -1.0v-4.0a1.0 1.0 0 0 1 1.0 -1.0Z", "M5.0 14.0h4.0a1.0 1.0 0 0 1 1.0 1.0v4.0a1.0 1.0 0 0 1 -1.0 1.0h-4.0a1.0 1.0 0 0 1 -1.0 -1.0v-4.0a1.0 1.0 0 0 1 1.0 -1.0Z", "M14 14h2v2h-2zM18 18h2v2h-2zM14 18h2M18 14h2") }
    val X: ImageVector by lazy { icono("M6 6l12 12M18 6 6 18") }
    val Down: ImageVector by lazy { icono("m6 9 6 6 6-6") }
    val Key: ImageVector by lazy { icono("M4.0 15.0a4.0 4.0 0 1 0 8.0 0a4.0 4.0 0 1 0 -8.0 0Z", "m11 12 9-9M17 6l2 2") }
}
