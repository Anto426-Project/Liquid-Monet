package com.anto426.liquidmonet.components.cards.herocard.motion

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.ui.graphics.Color
import com.anto426.liquidmonet.glass.runtime.LiquidGlassPerformanceState
import com.anto426.liquidmonet.motion.LiquidMotion

/** Motion owned by LiquidHeroCard; no rendering or application state. */
internal object LiquidHeroCardMotion {
    fun morphSpecFloat(
        performance: LiquidGlassPerformanceState,
        revealActive: Boolean,
    ): FiniteAnimationSpec<Float> =
        if (revealActive) snap()
        else LiquidMotion.tween(performance, 380, LiquidMotion.Emphasized)

    fun morphSpecColor(
        performance: LiquidGlassPerformanceState,
        revealActive: Boolean,
    ): FiniteAnimationSpec<Color> =
        if (revealActive) snap()
        else LiquidMotion.tween(performance, 380, LiquidMotion.Emphasized)
}
