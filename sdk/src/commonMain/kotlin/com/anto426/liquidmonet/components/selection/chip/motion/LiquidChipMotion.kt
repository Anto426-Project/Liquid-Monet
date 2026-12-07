package com.anto426.liquidmonet.components.selection.chip.motion

import androidx.compose.animation.Animatable as ColorAnimatable
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.AnimationVector4D
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.anto426.liquidmonet.components.selection.chip.LiquidChipWaterPhysics
import com.anto426.liquidmonet.glass.runtime.LiquidGlassPerformanceState
import com.anto426.liquidmonet.motion.LiquidMotion
import com.anto426.liquidmonet.motion.animateLiquidColorAsState

/** Motion owned by LiquidChip and LiquidChipGroup; no rendering or application state. */
internal object LiquidChipMotion {
    @Composable
    fun animateColor(
        targetValue: Color,
        performance: LiquidGlassPerformanceState,
        label: String,
    ): State<Color> =
        animateLiquidColorAsState(
            targetValue,
            remember(performance) {
                LiquidMotion.spring(
                    performance = performance,
                    dampingRatio = 0.86f,
                    stiffness = 280f,
                )
            },
            label,
        )

    @Composable
    fun rememberFloatAnimatable(initialValue: Float): Animatable<Float, AnimationVector1D> =
        remember { Animatable(initialValue) }

    @Composable
    fun rememberColorAnimatable(initialValue: Color): Animatable<Color, AnimationVector4D> =
        remember { ColorAnimatable(initialValue) }

    fun cushionExpandSpec(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<Float> =
        LiquidMotion.spring(performance = performance, dampingRatio = 0.72f, stiffness = 520f)

    fun cushionSettleSpec(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<Float> =
        LiquidMotion.spring(performance = performance, dampingRatio = 0.62f, stiffness = 260f)

    fun cushionResetSpec(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<Float> =
        LiquidMotion.spring(performance = performance, dampingRatio = 0.85f, stiffness = 360f)

    fun dropletHideSpec(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<Float> =
        LiquidMotion.spring(performance = performance, dampingRatio = 0.90f, stiffness = 420f)

    fun dropletAlphaShowSpec(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<Float> =
        LiquidMotion.spring(performance = performance, dampingRatio = 0.88f, stiffness = 480f)

    fun dropletLeadingSpec(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<Float> =
        LiquidMotion.spring(
            performance = performance,
            dampingRatio = LiquidChipWaterPhysics.LeadingDampingRatio,
            stiffness = LiquidChipWaterPhysics.LeadingStiffness,
        )

    fun dropletTrailingSpec(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<Float> =
        LiquidMotion.spring(
            performance = performance,
            dampingRatio = LiquidChipWaterPhysics.TrailingDampingRatio,
            stiffness = LiquidChipWaterPhysics.TrailingStiffness,
        )

    fun dropletCrossRowSpec(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<Float> =
        LiquidMotion.spring(
            performance = performance,
            dampingRatio = LiquidChipWaterPhysics.CrossRowDampingRatio,
            stiffness = LiquidChipWaterPhysics.CrossRowStiffness,
        )

    fun dropletRippleSpec(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<Float> =
        LiquidMotion.spring(performance = performance, dampingRatio = 0.92f, stiffness = 170f)

    fun dropletColorSpec(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<Color> =
        LiquidMotion.spring(performance = performance, dampingRatio = 0.86f, stiffness = 260f)
}
