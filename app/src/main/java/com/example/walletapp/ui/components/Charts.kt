package com.example.walletapp.ui.components

import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp
import androidx.compose.animation.core.Spring

data class ChartPoint(
    val label: String,
    val value: Float
)

/**
 * Custom animated area/line chart drawn with Canvas. The line "draws" itself
 * with an easing animation and a soft glowing dot sweeps along the path.
 */
@Composable
fun AnimatedLineChart(
    points: List<ChartPoint>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    val progress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 1400, easing = EaseOutCubic),
        label = "chartDraw"
    )
    val sweep by rememberInfiniteTransition(label = "sweep").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweepPos"
    )

    Canvas(modifier = modifier) {
        if (points.size < 2) return@Canvas
        val maxV = (points.maxOf { it.value }).coerceAtLeast(1f)
        val minV = points.minOf { it.value }.coerceAtMost(maxV - 1f)
        val w = size.width
        val h = size.height
        val topPad = h * 0.12f
        val bottomPad = h * 0.10f
        val usableH = h - topPad - bottomPad
        val range = (maxV - minV).coerceAtLeast(1f)

        fun y(v: Float) = topPad + usableH * (1f - (v - minV) / range)

        val stepX = w / (points.size - 1)
        val coords = points.mapIndexed { i, p ->
            Offset(i * stepX, y(p.value))
        }

        // Smooth cubic path through points
        fun buildPath(): Path = Path().apply {
            moveTo(coords.first().x, coords.first().y)
            for (i in 1 until coords.size) {
                val prev = coords[i - 1]
                val cur = coords[i]
                val midX = (prev.x + cur.x) / 2f
                cubicTo(midX, prev.y, midX, cur.y, cur.x, cur.y)
            }
        }

        val clipW = w * progress
        withTransform({
            clipRect(0f, 0f, clipW, h)
        }) {
            // Gradient fill under the line
            val fillPath = buildPath().apply {
                lineTo(coords.last().x, h)
                lineTo(coords.first().x, h)
                close()
            }
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        lineColor.copy(alpha = 0.34f),
                        lineColor.copy(alpha = 0.05f),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = h
                )
            )
            // Main line
            drawPath(
                path = buildPath(),
                color = lineColor,
                style = Stroke(
                    width = 3.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
            // Sweeping glow dot travelling along the top edge
            val seg = sweep * (points.size - 1)
            val i0 = seg.toInt().coerceIn(0, coords.size - 2)
            val frac = seg - i0
            val a = coords[i0]
            val b = coords[i0 + 1]
            val midX = (a.x + b.x) / 2f
            val dot = quadraticPoint(a, Offset(midX, b.y), b, frac)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(lineColor.copy(alpha = 0.55f), Color.Transparent),
                    center = dot,
                    radius = 18.dp.toPx()
                ),
                radius = 18.dp.toPx(),
                center = dot
            )
            drawCircle(color = lineColor, radius = 4.dp.toPx(), center = dot)
        }

        // Dashed baseline
        drawLine(
            color = Color.White.copy(alpha = 0.08f),
            start = Offset(0f, h - bottomPad),
            end = Offset(w, h - bottomPad),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 10f))
        )
    }
}

private fun quadraticPoint(p0: Offset, p1: Offset, p2: Offset, t: Float): Offset {
    val u = 1f - t
    return Offset(
        u * u * p0.x + 2 * u * t * p1.x + t * t * p2.x,
        u * u * p0.y + 2 * u * t * p1.y + t * t * p2.y
    )
}

/**
 * Weekly bar chart with spring-based grow animation per bar.
 */
@Composable
fun AnimatedBarChart(
    bars: List<ChartPoint>,
    barColor: Color,
    highlightColor: Color,
    modifier: Modifier = Modifier
) {
    val maxV = bars.maxOfOrNull { it.value }?.coerceAtLeast(1f) ?: 1f
    val animatedValues = bars.map { bar ->
        animateFloatAsState(
            targetValue = if (bar.value <= 0f) 0f else bar.value / maxV,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "bar"
        ).value
    }
    Canvas(modifier = modifier) {
        if (bars.isEmpty() || animatedValues.size != bars.size) return@Canvas
        val gap = size.width * 0.14f
        val barW = (size.width - gap * (bars.size - 1)) / bars.size
        val maxBarH = size.height * 0.86f
        val maxIndex = bars.indices.maxByOrNull { bars[it].value } ?: -1
        bars.forEachIndexed { i, _ ->
            val animated = animatedValues[i]
            val barH = animated * maxBarH
            val x = i * (barW + gap)
            val y = size.height - barH
            drawRoundRect(
                color = if (i == maxIndex) highlightColor else barColor,
                topLeft = Offset(x, y),
                size = androidx.compose.ui.geometry.Size(barW, barH.coerceAtLeast(2.dp.toPx())),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(barW / 2.2f)
            )
        }
    }
}
