package com.anto426.liquidmonet.components.charts.gauge.motion

import androidx.compose.animation.core.FiniteAnimationSpec
import com.anto426.liquidmonet.glass.runtime.LiquidGlassPerformanceState
import com.anto426.liquidmonet.motion.LiquidMotion

/** Motion owned by LiquidGauge; no rendering or application state. */
internal object LiquidGaugeMotion {
    fun valueSpring(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<Float> =
        LiquidMotion.spring(
            performance = performance,
            dampingRatio = LiquidMotion.FluidDampingRatio,
            stiffness = LiquidMotion.FluidStiffness,
        )
}
