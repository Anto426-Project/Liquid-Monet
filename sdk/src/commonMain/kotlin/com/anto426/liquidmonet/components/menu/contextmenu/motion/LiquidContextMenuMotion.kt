package com.anto426.liquidmonet.components.menu.contextmenu.motion

import androidx.compose.animation.core.FiniteAnimationSpec
import com.anto426.liquidmonet.glass.runtime.LiquidGlassPerformanceState
import com.anto426.liquidmonet.motion.LiquidMotion

/** Motion owned by LiquidContextMenu; no rendering or application state. */
internal object LiquidContextMenuMotion {
    fun targetLiftSpring(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<Float> =
        LiquidMotion.spring(
            performance,
            LiquidMotion.SnappyDampingRatio,
            LiquidMotion.SnappyStiffness,
        )
}
