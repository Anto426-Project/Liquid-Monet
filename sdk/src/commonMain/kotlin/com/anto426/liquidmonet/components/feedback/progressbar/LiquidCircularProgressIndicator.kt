package com.anto426.liquidmonet.components.feedback.progressbar

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.anto426.liquidmonet.components.feedback.progressbar.motion.LiquidProgressBarMotion
import com.anto426.liquidmonet.components.internal.LiquidInputNormalization
import com.anto426.liquidmonet.glass.runtime.LocalLiquidGlassPerformance
import com.anto426.liquidmonet.glass.runtime.animateFunctionalContent
import com.anto426.liquidmonet.motion.rememberLiquidInfiniteTransition
import com.anto426.liquidmonet.theme.LiquidGlassTheme
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.emptyBackdrop
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
/**
 * Legacy alias for `LiquidProgressIndicator(style = LiquidProgressIndicatorStyle.Circular, ...)`.
 */
@Deprecated(
    message = "Use LiquidProgressIndicator(style = LiquidProgressIndicatorStyle.Circular, ...) instead.",
    replaceWith = ReplaceWith(
        "LiquidProgressIndicator(modifier = modifier, style = LiquidProgressIndicatorStyle.Circular, progress = progress, indicatorSize = indicatorSize, strokeWidth = strokeWidth, trackColor = trackColor, progressColor = color ?: progressColor, backdrop = backdrop)",
        "com.anto426.liquidmonet.components.feedback.progressbar.LiquidProgressIndicator",
        "com.anto426.liquidmonet.components.feedback.progressbar.LiquidProgressIndicatorStyle",
    ),
)
@Composable
fun LiquidCircularProgressIndicator(
    modifier: Modifier = Modifier,
    progress: Float? = null,
    indicatorSize: Dp = 40.dp,
    strokeWidth: Dp = 4.dp,
    trackColor: Color? = null,
    progressColor: Color? = null,
    color: Color? = null,
    backdrop: Backdrop = emptyBackdrop(),
) {
    LiquidCircularProgressIndicatorImpl(
        modifier = modifier,
        progress = progress,
        indicatorSize = indicatorSize,
        strokeWidth = strokeWidth,
        trackColor = trackColor,
        progressColor = progressColor,
        color = color,
        backdrop = backdrop,
    )
}

@Composable
internal fun LiquidCircularProgressIndicatorImpl(
    modifier: Modifier = Modifier,
    progress: Float? = null,
    indicatorSize: Dp = 40.dp,
    strokeWidth: Dp = 4.dp,
    trackColor: Color? = null,
    progressColor: Color? = null,
    color: Color? = null,
    backdrop: Backdrop = emptyBackdrop(),
) {
    LiquidInputNormalization.positive(
        indicatorSize,
        "LiquidCircularProgressIndicator indicatorSize",
    )
    LiquidInputNormalization.positive(strokeWidth, "LiquidCircularProgressIndicator strokeWidth")
    val performance = LocalLiquidGlassPerformance.current
    val colorScheme = MaterialTheme.colorScheme
    val isLight = colorScheme.surface.luminance() > 0.5f
    val isCustomColor = color != null || progressColor != null
    val activePrimary = color ?: progressColor ?: colorScheme.primary
    val activeSecondary =
        if (isCustomColor) {
            lerp(activePrimary, Color.White, if (isLight) 0.26f else 0.36f)
        } else {
            lerp(activePrimary, colorScheme.tertiary, 0.55f)
        }
    val specularTip = lerp(activePrimary, Color.White, if (isLight) 0.62f else 0.78f)
    val defaultTrack = trackColor ?: LiquidGlassTheme.colors.inactiveTrack
    val normalizedProgress = LiquidInputNormalization.optionalUnit(progress)
    val semanticsModifier =
        if (normalizedProgress != null) {
            modifier.progressSemantics(normalizedProgress)
        } else {
            modifier.progressSemantics()
        }

    // Keep backdrop for API compatibility; rendering bare fluid geometry prevents nested
    // glass pills inside buttons, cards, and modal overlays.
    @Suppress("UNUSED_EXPRESSION") backdrop

    val infiniteTransition =
        if (normalizedProgress == null && performance.animateFunctionalContent) {
            rememberLiquidInfiniteTransition(label = "CircularFluidProgressAnimation")
        } else {
            null
        }
    val baseRotation by
        if (infiniteTransition != null) {
            LiquidProgressBarMotion.rememberRotation(
                transition = infiniteTransition,
                initialValue = 0f,
                targetValue = 360f,
                label = "CircularBaseRotation",
            )
        } else {
            remember { mutableFloatStateOf(-90f) }
        }

    val sweepCycle by
        if (infiniteTransition != null) {
            LiquidProgressBarMotion.rememberSweepCycle(
                transition = infiniteTransition,
                initialValue = 0f,
                targetValue = 1f,
                label = "CircularSweepCycle",
            )
        } else {
            remember { mutableFloatStateOf(0.25f) }
        }

    if (normalizedProgress != null) {
        val animatedProgress by
            LiquidProgressBarMotion.animateFloat(
                targetValue = normalizedProgress,
                performance = performance,
                label = "determinateCircularAnim",
            )

        Canvas(
            modifier = semanticsModifier.size(indicatorSize)
        ) {
            val strokePx = strokeWidth.toPx().coerceAtMost(size.minDimension * 0.45f)
            val arcDiameter = (size.minDimension - strokePx).coerceAtLeast(1f)
            val topLeft =
                Offset(
                    (size.width - arcDiameter) / 2f,
                    (size.height - arcDiameter) / 2f,
                )
            val arcSize = Size(arcDiameter, arcDiameter)
            val arcCenter = Offset(size.width / 2f, size.height / 2f)
            val radius = arcDiameter / 2f

            drawCircularGlassTrack(
                center = arcCenter,
                radius = radius,
                topLeft = topLeft,
                arcSize = arcSize,
                strokePx = strokePx,
                trackColor = defaultTrack,
                isLight = isLight,
                showInnerRim = size.minDimension >= 24.dp.toPx(),
            )

            val sweepAngle = (360f * animatedProgress).coerceIn(0f, 360f)
            if (sweepAngle > 0.5f) {
                val closeBlend = LiquidProgressBarMotion.smoothstep(0.92f, 1.0f, animatedProgress)
                val tailColor =
                    lerp(
                        activePrimary.copy(alpha = 0.62f),
                        activePrimary,
                        closeBlend,
                    )
                val tipColor = lerp(specularTip, activePrimary, closeBlend)
                val tipVisibility =
                    LiquidProgressBarMotion.smoothstep(0.03f, 0.12f, animatedProgress) *
                        LiquidProgressBarMotion.smoothstep(1.0f, 0.96f, animatedProgress)

                drawRotatedLiquidArc(
                    startRotationDegrees = -90f,
                    sweepAngle = sweepAngle,
                    center = arcCenter,
                    radius = radius,
                    topLeft = topLeft,
                    arcSize = arcSize,
                    strokePx = strokePx,
                    tailColor = tailColor,
                    midPrimary = activePrimary,
                    secondaryHarmony = activeSecondary,
                    tipColor = tipColor,
                    primaryColor = activePrimary,
                    isLight = isLight,
                    showAura = size.minDimension >= 22.dp.toPx(),
                    dropletAlpha = tipVisibility,
                )
            }
        }
    } else {
        Canvas(
            modifier = semanticsModifier.size(indicatorSize)
        ) {
            val strokePx = strokeWidth.toPx().coerceAtMost(size.minDimension * 0.45f)
            val arcDiameter = (size.minDimension - strokePx).coerceAtLeast(1f)
            val topLeft =
                Offset(
                    (size.width - arcDiameter) / 2f,
                    (size.height - arcDiameter) / 2f,
                )
            val arcSize = Size(arcDiameter, arcDiameter)
            val arcCenter = Offset(size.width / 2f, size.height / 2f)
            val radius = arcDiameter / 2f

            drawCircularGlassTrack(
                center = arcCenter,
                radius = radius,
                topLeft = topLeft,
                arcSize = arcSize,
                strokePx = strokePx,
                trackColor = defaultTrack,
                isLight = isLight,
                showInnerRim = size.minDimension >= 24.dp.toPx(),
            )

            val arcState =
                LiquidProgressBarMotion.computeIndeterminateCircularArc(
                    baseRotationDegrees = baseRotation,
                    sweepCycleFraction = sweepCycle,
                )

            drawRotatedLiquidArc(
                startRotationDegrees = arcState.startAngle,
                sweepAngle = arcState.sweepAngle,
                center = arcCenter,
                radius = radius,
                topLeft = topLeft,
                arcSize = arcSize,
                strokePx = strokePx,
                tailColor = activePrimary.copy(alpha = 0.04f),
                midPrimary = activePrimary.copy(alpha = 0.82f),
                secondaryHarmony = activeSecondary,
                tipColor = specularTip,
                primaryColor = activePrimary,
                isLight = isLight,
                showAura = size.minDimension >= 22.dp.toPx(),
                dropletAlpha = if (size.minDimension >= 22.dp.toPx()) 1f else 0.45f,
            )
        }
    }
}

private fun DrawScope.drawCircularGlassTrack(
    center: Offset,
    radius: Float,
    topLeft: Offset,
    arcSize: Size,
    strokePx: Float,
    trackColor: Color,
    isLight: Boolean,
    showInnerRim: Boolean,
) {
    drawArc(
        color = trackColor,
        startAngle = 0f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokePx, cap = StrokeCap.Round),
    )
    if (showInnerRim) {
        val innerRadius = (radius - strokePx * 0.42f).coerceAtLeast(1f)
        drawCircle(
            color = Color.White.copy(alpha = if (isLight) 0.30f else 0.10f),
            radius = innerRadius,
            center = center,
            style = Stroke(width = 0.75.dp.toPx()),
        )
    }
}

private fun DrawScope.drawRotatedLiquidArc(
    startRotationDegrees: Float,
    sweepAngle: Float,
    center: Offset,
    radius: Float,
    topLeft: Offset,
    arcSize: Size,
    strokePx: Float,
    tailColor: Color,
    midPrimary: Color,
    secondaryHarmony: Color,
    tipColor: Color,
    primaryColor: Color,
    isLight: Boolean,
    showAura: Boolean,
    dropletAlpha: Float,
) {
    rotate(degrees = startRotationDegrees, pivot = center) {
        val sweepFrac = (sweepAngle / 360f).coerceIn(0.06f, 0.94f)
        val stop1 = sweepFrac * 0.35f
        val stop2 = sweepFrac * 0.78f
        val tipCapEnd = (sweepFrac + 0.025f).coerceAtMost(0.965f)
        val tailCapStart = (tipCapEnd + 0.01f).coerceAtMost(0.985f)

        val sweepBrush =
            Brush.sweepGradient(
                0.0f to tailColor,
                stop1 to midPrimary,
                stop2 to secondaryHarmony,
                sweepFrac to tipColor,
                tipCapEnd to tipColor,
                tailCapStart to tailColor,
                1.0f to tailColor,
                center = center,
            )

        // Soft ambient refraction halo
        if (showAura) {
            drawArc(
                brush = sweepBrush,
                startAngle = 0f,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                alpha = if (isLight) 0.18f else 0.24f,
                style = Stroke(width = strokePx * 1.9f, cap = StrokeCap.Round),
            )
        }

        // Crisp comet liquid arc
        drawArc(
            brush = sweepBrush,
            startAngle = 0f,
            sweepAngle = sweepAngle,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Round),
        )

        // Specular leading meniscus droplet
        if (dropletAlpha > 0.02f) {
            val tipRad = sweepAngle * (PI / 180.0)
            val tipCenter =
                Offset(
                    x = center.x + radius * cos(tipRad).toFloat(),
                    y = center.y + radius * sin(tipRad).toFloat(),
                )
            drawMeniscusDroplet(
                center = tipCenter,
                strokePx = strokePx,
                primaryColor = primaryColor,
                specularTip = tipColor,
                alpha = dropletAlpha,
            )
        }
    }
}
