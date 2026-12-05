package com.kirti.batterytwin.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class ChartSeries(
    val label: String,
    val points: List<Float>,
    val color: Color,
    val fill: Boolean = false
)

/** Dependency-free line chart. y axis is 0..yMax (battery %). marker = 0..1 vertical playhead. */
@Composable
fun LineChart(
    series: List<ChartSeries>,
    modifier: Modifier = Modifier,
    yMax: Float = 100f,
    marker: Float? = null
) {
    val grid = MaterialTheme.colorScheme.outlineVariant
    val markerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)

    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val pad = 4.dp.toPx()
        val inner = h - 2 * pad
        fun yOf(v: Float) = pad + inner * (1f - v.coerceIn(0f, yMax) / yMax)

        for (i in 0..4) {
            val y = pad + inner * i / 4f
            drawLine(grid, Offset(0f, y), Offset(w, y), 1.dp.toPx())
        }

        series.forEach { s ->
            if (s.points.size < 2) return@forEach
            val line = Path()
            s.points.forEachIndexed { i, v ->
                val x = w * i / (s.points.size - 1)
                val y = yOf(v)
                if (i == 0) line.moveTo(x, y) else line.lineTo(x, y)
            }
            if (s.fill) {
                val area = Path().apply {
                    addPath(line)
                    lineTo(w, pad + inner)
                    lineTo(0f, pad + inner)
                    close()
                }
                drawPath(
                    area,
                    Brush.verticalGradient(listOf(s.color.copy(alpha = 0.30f), s.color.copy(alpha = 0.02f)))
                )
            }
            drawPath(
                line, s.color,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        marker?.let { m ->
            val x = w * m.coerceIn(0f, 1f)
            drawLine(markerColor, Offset(x, 0f), Offset(x, h), 2.dp.toPx())
        }
    }
}

/** LineChart with a 0-100% y axis label column on the left. */
@Composable
fun AxisLineChart(
    series: List<ChartSeries>,
    height: Dp,
    modifier: Modifier = Modifier,
    marker: Float? = null
) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Column(Modifier.height(height), verticalArrangement = Arrangement.SpaceBetween) {
            listOf("100%", "75%", "50%", "25%", "0%").forEach {
                Text(it, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        LineChart(series, Modifier.weight(1f).height(height), marker = marker)
    }
}