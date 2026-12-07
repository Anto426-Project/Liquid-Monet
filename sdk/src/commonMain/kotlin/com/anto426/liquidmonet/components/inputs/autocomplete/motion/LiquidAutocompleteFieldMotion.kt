package com.anto426.liquidmonet.components.inputs.autocomplete.motion

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import com.anto426.liquidmonet.glass.runtime.LiquidGlassPerformanceState
import com.anto426.liquidmonet.motion.LiquidMotion

/** Motion owned by LiquidAutocompleteField; no rendering or application state. */
internal object LiquidAutocompleteFieldMotion {
    fun panelEnter(performance: LiquidGlassPerformanceState): EnterTransition =
        fadeIn(LiquidMotion.tween(performance, LiquidMotion.FastDurationMillis)) +
            expandVertically(LiquidMotion.spring(performance))

    fun panelExit(performance: LiquidGlassPerformanceState): ExitTransition =
        fadeOut(LiquidMotion.tween(performance, 120)) +
            shrinkVertically(LiquidMotion.spring(performance))
}
