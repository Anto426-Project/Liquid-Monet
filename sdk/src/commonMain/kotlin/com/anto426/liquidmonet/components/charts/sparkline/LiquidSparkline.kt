package com.anto426.liquidmonet.components.charts.sparkline

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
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

/** Normalized coordinate (`0f..1f` in X and Y, where `y = 0f` is bottom and `y = 1f` is top). */
@Immutable
data class LiquidSparklinePoint(
    val xFraction: Float,
    val yFraction: Float,
)

/** Normalizes a series of numeric samples into `[0..1]` sparkline coordinates. */
fun normalizeLiquidSparklinePoints(values: List<Float>): List<LiquidSparklinePoint> {
    val finite = values.filter { it.isFinite() }
    if (finite.isEmpty()) return emptyList()
    if (finite.size == 1) return listOf(LiquidSparklinePoint(0.5f, 0.5f))

    val minVal = finite.min()
    val maxVal = finite.max()
    val span = maxVal - minVal
    val lastIndex = (finite.size - 1).toFloat()

    return finite.mapIndexed { index, v ->
        val x = index / lastIndex
        val y = if (span <= 1e-6f) 0.5f else ((v - minVal) / span).coerceIn(0f, 1f)
        LiquidSparklinePoint(xFraction = x, yFraction = y)
    }
}

/**
 * Axis-free inline sparkline chart with optional gradient area fill and glowing end marker.
 * Compact enough to embed inside [com.anto426.liquidmonet.components.cards.bento.LiquidBentoTile]
 * or [com.anto426.liquidmonet.components.cards.insetgroup.LiquidInsetRow].
 */
@Composable
fun LiquidSparkline(
    values: List<Float>,
    modifier: Modifier = Modifier,
    lineColor: Color? = null,
    strokeWidth: Dp = 2.5.dp,
    showAreaFill: Boolean = true,
    showEndDot: Boolean = true,
    smooth: Boolean = true,
) {
    val colorScheme = MaterialTheme.colorScheme
    val resolvedColor = lineColor ?: colorScheme.primary
    val points = remember(values) { normalizeLiquidSparklinePoints(values) }

    Canvas(modifier = modifier.size(width = 116.dp, height = 42.dp)) {
        if (points.size < 2) return@Canvas
        val strokePx = strokeWidth.toPx()
        val pad = strokePx * 3.2f
        val drawW = (size.width - pad * 2f).coerceAtLeast(1f)
        val drawH = (size.height - pad * 2f).coerceAtLeast(1f)

        val coords =
            points.map { p ->
                Offset(
                    x = pad + p.xFraction * drawW,
                    y = pad + (1f - p.yFraction) * drawH,
                )
            }

        val linePath = Path().apply {
            moveTo(coords.first().x, coords.first().y)
            for (i in 1 until coords.size) {
                val prev = coords[i - 1]
                val curr = coords[i]
                if (smooth) {
                    val midX = (prev.x + curr.x) * 0.5f
                    cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                } else {
                    lineTo(curr.x, curr.y)
                }
            }
        }

        if (showAreaFill) {
            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(coords.last().x, size.height)
                lineTo(coords.first().x, size.height)
                close()
            }
            drawPath(
                path = fillPath,
                brush =
                    Brush.verticalGradient(
                        colors = listOf(resolvedColor.copy(alpha = 0.30f), Color.Transparent),
                        startY = 0f,
                        endY = size.height,
                    ),
            )
        }

        drawPath(
            path = linePath,
            color = resolvedColor,
            style =
                Stroke(
                    width = strokePx,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
        )

        if (showEndDot) {
            val end = coords.last()
            drawCircle(
                color = resolvedColor.copy(alpha = 0.28f),
                radius = strokePx * 2.4f,
                center = end,
            )
            drawCircle(
                color = resolvedColor,
                radius = strokePx * 1.25f,
                center = end,
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.9f),
                radius = strokePx * 0.5f,
                center = end,
            )
        }
    }
}
