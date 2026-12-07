package com.anto426.liquidmonet.components.navigation.navigationrail.motion

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.anto426.liquidmonet.glass.runtime.LiquidGlassPerformanceState
import com.anto426.liquidmonet.motion.LiquidMotion

/** Motion owned by LiquidNavigationRail; no rendering or application state. */
internal object LiquidNavigationRailMotion {
    fun widthSpring(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<Dp> =
        LiquidMotion.spring(
            performance,
            LiquidMotion.SpatialDampingRatio,
            LiquidMotion.SpatialStiffness,
        )

    fun indicatorSpring(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<Dp> =
        LiquidMotion.spring(
            performance,
            LiquidMotion.FluidDampingRatio,
            LiquidMotion.FluidStiffness,
        )

    fun itemTintSpec(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<Color> =
        LiquidMotion.tween(performance, LiquidMotion.FastDurationMillis)
}
