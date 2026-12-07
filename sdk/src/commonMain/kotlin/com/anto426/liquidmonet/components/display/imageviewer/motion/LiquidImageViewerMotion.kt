package com.anto426.liquidmonet.components.display.imageviewer.motion

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import com.anto426.liquidmonet.glass.runtime.LiquidGlassPerformanceState
import com.anto426.liquidmonet.motion.LiquidMotion

/** Motion owned by LiquidImageViewer; no rendering or application state. */
internal object LiquidImageViewerMotion {
    fun scaleSpring(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<Float> =
        LiquidMotion.spring(
            performance,
            LiquidMotion.SnappyDampingRatio,
            LiquidMotion.SnappyStiffness,
        )

    fun chromeEnter(performance: LiquidGlassPerformanceState): EnterTransition =
        fadeIn(LiquidMotion.tween(performance, LiquidMotion.FastDurationMillis))

    fun chromeExit(performance: LiquidGlassPerformanceState): ExitTransition =
        fadeOut(LiquidMotion.tween(performance, 140))
}
