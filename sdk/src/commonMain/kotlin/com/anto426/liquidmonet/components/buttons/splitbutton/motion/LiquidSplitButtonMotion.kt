package com.anto426.liquidmonet.components.buttons.splitbutton.motion

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.anto426.liquidmonet.glass.runtime.LiquidGlassPerformanceState
import com.anto426.liquidmonet.motion.LiquidMotion

/** Motion owned by LiquidSplitButton; no rendering or application state. */
internal object LiquidSplitButtonMotion {
    fun chevronSpring(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<Float> =
        LiquidMotion.spring(
            performance,
            LiquidMotion.SnappyDampingRatio,
            LiquidMotion.SnappyStiffness,
        )

    fun radiusSpring(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<Dp> =
        LiquidMotion.spring(
            performance,
            LiquidMotion.SnappyDampingRatio,
            LiquidMotion.SnappyStiffness,
        )

    fun colorSpec(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<Color> =
        LiquidMotion.tween(
            performance,
            LiquidMotion.FastDurationMillis,
            LiquidMotion.EmphasizedDecelerate,
        )
}
