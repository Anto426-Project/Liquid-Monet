package com.anto426.liquidmonet.components.navigation.bottomappbar.motion

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.ui.unit.Dp
import com.anto426.liquidmonet.glass.runtime.LiquidGlassPerformanceState
import com.anto426.liquidmonet.motion.LiquidMotion

/** Motion owned by LiquidBottomAppBar; no rendering or application state. */
internal object LiquidBottomAppBarMotion {
    fun offsetSpring(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<Dp> =
        LiquidMotion.spring(
            performance = performance,
            dampingRatio = LiquidMotion.SpatialDampingRatio,
            stiffness = LiquidMotion.SpatialStiffness,
        )

    fun alphaSpec(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<Float> =
        LiquidMotion.tween(performance, LiquidMotion.FastDurationMillis)
}
