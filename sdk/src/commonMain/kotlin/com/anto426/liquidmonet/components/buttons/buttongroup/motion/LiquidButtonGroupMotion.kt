package com.anto426.liquidmonet.components.buttons.buttongroup.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.anto426.liquidmonet.glass.runtime.LiquidGlassPerformanceState
import com.anto426.liquidmonet.motion.LiquidMotion

/** Motion owned by LiquidButtonGroup; no rendering or application state. */
internal object LiquidButtonGroupMotion {
    @Composable
    fun rememberFloatAnimatable(initialValue: Float = 0f): Animatable<Float, AnimationVector1D> =
        remember { Animatable(initialValue) }

    fun indicatorSpring(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<Float> =
        LiquidMotion.spring(
            performance = performance,
            dampingRatio = 0.78f,
            stiffness = 420f,
        )

    fun fastFloatTween(
        performance: LiquidGlassPerformanceState,
        durationMillis: Int = LiquidMotion.FastDurationMillis,
    ): FiniteAnimationSpec<Float> = LiquidMotion.tween(performance, durationMillis)

    fun weightSpring(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<Float> =
        LiquidMotion.spring(
            performance = performance,
            dampingRatio = 0.86f,
            stiffness = 460f,
        )

    fun radiusSpring(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<Dp> =
        LiquidMotion.spring(
            performance = performance,
            dampingRatio = LiquidMotion.SnappyDampingRatio,
            stiffness = LiquidMotion.SnappyStiffness,
        )

    fun colorSpec(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<Color> =
        LiquidMotion.tween(
            performance = performance,
            durationMillis = LiquidMotion.FastDurationMillis,
            easing = LiquidMotion.EmphasizedDecelerate,
        )
}
