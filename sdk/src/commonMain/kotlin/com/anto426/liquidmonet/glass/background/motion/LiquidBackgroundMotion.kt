package com.anto426.liquidmonet.glass.background.motion

import androidx.compose.animation.core.InfiniteTransition
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.anto426.liquidmonet.glass.runtime.LiquidGlassPerformanceState
import com.anto426.liquidmonet.motion.LiquidMotion
import com.anto426.liquidmonet.motion.animateLiquidColorAsState

/** Motion owned by LiquidBackground; no rendering or application state. */
internal object LiquidBackgroundMotion {
    @Composable
    fun animateColor(
        targetValue: Color,
        performance: LiquidGlassPerformanceState,
        label: String,
    ): State<Color> =
        animateLiquidColorAsState(
            targetValue,
            remember(performance) { LiquidMotion.tween<Color>(performance, 850) },
            label,
        )

    @Composable
    fun rememberP1(
        transition: InfiniteTransition,
        initialValue: Float,
        targetValue: Float,
        label: String,
        normalizedSpeed: Float,
    ): State<Float> =
        rememberPhase(transition, initialValue, targetValue, label, 22_000, normalizedSpeed)

    @Composable
    fun rememberP2(
        transition: InfiniteTransition,
        initialValue: Float,
        targetValue: Float,
        label: String,
        normalizedSpeed: Float,
    ): State<Float> =
        rememberPhase(transition, initialValue, targetValue, label, 29_000, normalizedSpeed)

    @Composable
    fun rememberP3(
        transition: InfiniteTransition,
        initialValue: Float,
        targetValue: Float,
        label: String,
        normalizedSpeed: Float,
    ): State<Float> =
        rememberPhase(transition, initialValue, targetValue, label, 37_000, normalizedSpeed)

    @Composable
    fun rememberP4(
        transition: InfiniteTransition,
        initialValue: Float,
        targetValue: Float,
        label: String,
        normalizedSpeed: Float,
    ): State<Float> =
        rememberPhase(transition, initialValue, targetValue, label, 17_000, normalizedSpeed)

    @Composable
    private fun rememberPhase(
        transition: InfiniteTransition,
        initialValue: Float,
        targetValue: Float,
        label: String,
        baseDurationMillis: Int,
        normalizedSpeed: Float,
    ): State<Float> =
        transition.animateFloat(
            initialValue = initialValue,
            targetValue = targetValue,
            animationSpec =
                remember(baseDurationMillis, normalizedSpeed) {
                    infiniteRepeatable(
                        animation =
                            tween(
                                (baseDurationMillis / normalizedSpeed).toInt().coerceAtLeast(100),
                                easing = LinearEasing,
                            ),
                        repeatMode = RepeatMode.Restart,
                    )
                },
            label = label,
        )
}
