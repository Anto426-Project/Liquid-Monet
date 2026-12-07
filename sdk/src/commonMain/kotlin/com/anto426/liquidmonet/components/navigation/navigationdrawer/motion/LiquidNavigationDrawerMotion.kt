package com.anto426.liquidmonet.components.navigation.navigationdrawer.motion

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.ui.graphics.Color
import com.anto426.liquidmonet.glass.runtime.LiquidGlassPerformanceState
import com.anto426.liquidmonet.motion.LiquidMotion

/** Motion owned by LiquidNavigationDrawer; no rendering or application state. */
internal object LiquidNavigationDrawerMotion {
    fun openSpring(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<Float> =
        LiquidMotion.spring(
            performance = performance,
            dampingRatio = LiquidMotion.SpatialDampingRatio,
            stiffness = LiquidMotion.SpatialStiffness,
        )

    fun dragReturnSpring(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<Float> =
        LiquidMotion.spring(performance)

    fun itemColorSpec(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<Color> =
        LiquidMotion.tween(performance, LiquidMotion.FastDurationMillis)
}
