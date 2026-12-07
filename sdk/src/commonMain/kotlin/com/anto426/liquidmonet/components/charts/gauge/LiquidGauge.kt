package com.anto426.liquidmonet.components.charts.gauge

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.anto426.liquidmonet.glass.runtime.LocalLiquidGlassPerformance
import com.anto426.liquidmonet.motion.LiquidMotion
import com.anto426.liquidmonet.motion.animateLiquidFloatAsState
import com.anto426.liquidmonet.theme.LiquidGlassTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/** Normalizes a numeric [value] within [valueRange] into `0f..1f`. */
fun normalizeLiquidGaugeFraction(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
): Float {
    val span = valueRange.endInclusive - valueRange.start
    if (!span.isFinite() || span <= 0f || !value.isFinite()) return 0f
    return ((value - valueRange.start) / span).coerceIn(0f, 1f)
}

/**
 * Animated radial KPI arc gauge supporting custom numeric ranges (e.g. `0..100`, `18..30`),
 * Monet gradient sweep, optional scale ticks, luminous tip dot, and tabular central readout.
 */
@Composable
fun LiquidGauge(
    value: Float,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..100f,
    sweepAngle: Float = 230f,
    strokeWidth: Dp = 14.dp,
    gaugeSize: Dp = 176.dp,
    showTicks: Boolean = true,
    tickCount: Int = 9,
    startColor: Color? = null,
    endColor: Color? = null,
    trackColor: Color? = null,
    label: String? = null,
    valueText: String? = null,
    centerContent: (@Composable () -> Unit)? = null,
) {
    val performance = LocalLiquidGlassPerformance.current
    val colorScheme = MaterialTheme.colorScheme
    val glassColors = LiquidGlassTheme.colors

    val resolvedStart = startColor ?: colorScheme.primary
    val resolvedEnd = endColor ?: colorScheme.tertiary
    val resolvedTrack = trackColor ?: glassColors.inactiveTrack
    val targetFraction = normalizeLiquidGaugeFraction(value, valueRange)
    val animatedFraction by
        animateLiquidFloatAsState(
            targetValue = targetFraction,
            animationSpec =
                LiquidMotion.spring(
                    performance = performance,
                    dampingRatio = LiquidMotion.FluidDampingRatio,
                    stiffness = LiquidMotion.FluidStiffness,
                ),
            label = "liquidGaugeFraction",
        )
    val clampedSweep = sweepAngle.coerceIn(120f, 320f)
    val startAngle = 90f + (360f - clampedSweep) / 2f

    Box(
        modifier = modifier.size(gaugeSize),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(gaugeSize)) {
            val strokePx = strokeWidth.toPx().coerceAtMost(size.minDimension * 0.2f)
            val inset = strokePx * 1.15f
            val arcDiameter = (size.minDimension - inset * 2f).coerceAtLeast(1f)
            val topLeft = Offset((size.width - arcDiameter) / 2f, (size.height - arcDiameter) / 2f)
            val arcSize = Size(arcDiameter, arcDiameter)
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = arcDiameter / 2f

            // Background glass track arc
            drawArc(
                color = resolvedTrack,
                startAngle = startAngle,
                sweepAngle = clampedSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )

            // Optional inner scale ticks
            if (showTicks && tickCount >= 2) {
                val outerTickR = radius - strokePx * 0.82f
                val innerTickR = outerTickR - 6.dp.toPx()
                for (i in 0 until tickCount) {
                    val t = i.toFloat() / (tickCount - 1).toFloat()
                    val deg = startAngle + clampedSweep * t
                    val rad = deg * (PI / 180.0)
                    val cosA = cos(rad).toFloat()
                    val sinA = sin(rad).toFloat()
                    val isLit = t <= animatedFraction
                    drawLine(
                        color =
                            if (isLit) lerp(resolvedStart, resolvedEnd, t).copy(alpha = 0.78f)
                            else colorScheme.onSurfaceVariant.copy(alpha = 0.28f),
                        start = Offset(center.x + innerTickR * cosA, center.y + innerTickR * sinA),
                        end = Offset(center.x + outerTickR * cosA, center.y + outerTickR * sinA),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            }

            // Active gradient arc + aura + luminous meniscus tip
            val activeSweep = clampedSweep * animatedFraction
            if (activeSweep > 0.5f) {
                val gradientBrush =
                    Brush.linearGradient(
                        colors = listOf(resolvedStart, resolvedEnd),
                        start = Offset(topLeft.x, center.y),
                        end = Offset(topLeft.x + arcDiameter, center.y),
                    )
                drawArc(
                    brush = gradientBrush,
                    startAngle = startAngle,
                    sweepAngle = activeSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    alpha = 0.22f,
                    style = Stroke(width = strokePx * 1.65f, cap = StrokeCap.Round),
                )
                drawArc(
                    brush = gradientBrush,
                    startAngle = startAngle,
                    sweepAngle = activeSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )

                val tipRad = (startAngle + activeSweep) * (PI / 180.0)
                val tipOffset =
                    Offset(
                        center.x + radius * cos(tipRad).toFloat(),
                        center.y + radius * sin(tipRad).toFloat(),
                    )
                drawCircle(
                    color = Color.White.copy(alpha = 0.92f),
                    radius = strokePx * 0.26f,
                    center = tipOffset,
                )
            }
        }

        if (centerContent != null) {
            centerContent()
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = valueText ?: "${(animatedFraction * 100f).roundToInt()}%",
                    style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                    fontWeight = FontWeight.Black,
                    color = colorScheme.onSurface,
                )
                if (!label.isNullOrBlank()) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
