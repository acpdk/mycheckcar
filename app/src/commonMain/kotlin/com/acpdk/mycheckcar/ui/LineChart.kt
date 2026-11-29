package com.acpdk.mycheckcar.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.acpdk.mycheckcar.car.Point
import dev.acpdk.kit.DkSpace
import dev.acpdk.kit.DkTheme
import kotlin.math.abs

@Composable
internal fun LineChart(
    points: List<Point>,
    label: (Point) -> String,
    description: String,
    modifier: Modifier = Modifier,
    height: Dp = 120.dp,
    average: Double? = null,
    edge: (Point) -> String = label,
) {
    val c = DkTheme.colors
    var selected by remember(points) { mutableIntStateOf(points.lastIndex) }
    val first = points.minOfOrNull { it.day.epochDay } ?: 0L
    val last = points.maxOfOrNull { it.day.epochDay } ?: 0L
    val values = points.map { it.value } + listOfNotNull(average)
    val high = values.maxOrNull() ?: 1.0
    val span = (high - (values.minOrNull() ?: 0.0)).takeIf { it > 0 } ?: 1.0
    Column(modifier.fillMaxWidth(), Arrangement.spacedBy(DkSpace.s2)) {
        Text(
            points.getOrNull(selected)?.let(label) ?: " ",
            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
            color = c.textMuted,
        )
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(height)
                .semantics { contentDescription = description }
                .pointerInput(points) {
                    detectTapGestures { tap ->
                        val pad = PAD.toPx()
                        selected =
                            points.indices.minByOrNull { index ->
                                abs(x(points[index].day.epochDay, first, last, size.width.toFloat(), pad) - tap.x)
                            } ?: selected
                    }
                },
        ) {
            val pad = PAD.toPx()
            fun y(value: Double) = pad + ((high - value) / span * (size.height - 2 * pad)).toFloat()
            if (average != null) {
                drawLine(
                    c.lineStrong,
                    Offset(0f, y(average)),
                    Offset(size.width, y(average)),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())),
                )
            }
            val path = Path()
            points.forEachIndexed { index, point ->
                val at = Offset(x(point.day.epochDay, first, last, size.width, pad), y(point.value))
                if (index == 0) path.moveTo(at.x, at.y) else path.lineTo(at.x, at.y)
            }
            drawPath(path, c.accent, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            points.forEachIndexed { index, point ->
                val at = Offset(x(point.day.epochDay, first, last, size.width, pad), y(point.value))
                drawCircle(c.surface, radius = 4.dp.toPx(), center = at)
                drawCircle(c.accent, radius = if (index == selected) 4.dp.toPx() else 2.5.dp.toPx(), center = at)
            }
        }
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            Text(points.firstOrNull()?.let(edge).orEmpty(), style = MaterialTheme.typography.bodySmall, color = c.textMuted)
            Text(points.lastOrNull()?.let(edge).orEmpty(), style = MaterialTheme.typography.bodySmall, color = c.textMuted)
        }
    }
}

private fun x(day: Long, first: Long, last: Long, width: Float, pad: Float): Float =
    if (last == first) width / 2 else pad + (day - first).toFloat() / (last - first) * (width - 2 * pad)

private val PAD = 8.dp
