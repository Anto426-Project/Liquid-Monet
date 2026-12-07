package com.anto426.liquidmonet.components.display.timeline.motion

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.ui.graphics.Color
import com.anto426.liquidmonet.glass.runtime.LiquidGlassPerformanceState
import com.anto426.liquidmonet.motion.LiquidMotion

/** Motion owned by LiquidTimeline and LiquidStepper; no rendering or application state. */
internal object LiquidTimelineMotion {
    fun nodeColorSpec(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<Color> =
        LiquidMotion.tween(performance, LiquidMotion.FastDurationMillis)

    fun connectorSpring(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<Float> =
        LiquidMotion.spring(performance)
}
