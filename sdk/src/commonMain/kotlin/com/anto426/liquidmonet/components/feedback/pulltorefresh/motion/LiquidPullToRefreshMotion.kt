package com.anto426.liquidmonet.components.feedback.pulltorefresh.motion

import androidx.compose.animation.core.FiniteAnimationSpec
import com.anto426.liquidmonet.glass.runtime.LiquidGlassPerformanceState
import com.anto426.liquidmonet.motion.LiquidMotion

/** Motion owned by LiquidPullToRefresh; no rendering or application state. */
internal object LiquidPullToRefreshMotion {
    fun settleSpring(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<Float> =
        LiquidMotion.spring(
            performance,
            LiquidMotion.FluidDampingRatio,
            LiquidMotion.FluidStiffness,
        )

    fun releaseSpring(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<Float> =
        LiquidMotion.spring(performance)
}
