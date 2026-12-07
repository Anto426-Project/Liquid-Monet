package com.anto426.liquidmonet.components.feedback.sheet.motion

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.FiniteAnimationSpec
import com.anto426.liquidmonet.glass.runtime.LiquidGlassPerformanceState
import com.anto426.liquidmonet.motion.LiquidMotion

internal object LiquidSheetMotion {
    fun enter(performance: LiquidGlassPerformanceState): EnterTransition =
        fadeIn(LiquidMotion.tween(performance, 180, LiquidMotion.EmphasizedDecelerate))

    fun exit(performance: LiquidGlassPerformanceState): ExitTransition =
        fadeOut(LiquidMotion.tween(performance, 140, LiquidMotion.EmphasizedAccelerate))

    fun <T> entranceSpring(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<T> =
        LiquidMotion.spring(
            performance = performance,
            dampingRatio = 0.92f,
            stiffness = 380f,
        )

    fun <T> fade(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<T> =
        LiquidMotion.tween(performance, 150, LiquidMotion.EmphasizedDecelerate)

    fun <T> exitFade(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<T> =
        LiquidMotion.tween(performance, 120, LiquidMotion.EmphasizedAccelerate)

    fun <T> exitSpring(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<T> =
        LiquidMotion.spring(
            performance = performance,
            dampingRatio = 0.96f,
            stiffness = 460f,
        )

    fun <T> returnSpring(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<T> =
        LiquidMotion.spring(
            performance = performance,
            dampingRatio = 0.88f,
            stiffness = 420f,
        )

    fun surfaceEnter(performance: LiquidGlassPerformanceState): EnterTransition =
        slideInVertically(animationSpec = entranceSpring(performance), initialOffsetY = { it }) +
            fadeIn(fade(performance))

    fun surfaceExit(performance: LiquidGlassPerformanceState): ExitTransition =
        slideOutVertically(animationSpec = exitSpring(performance), targetOffsetY = { it }) +
            fadeOut(exitFade(performance))
}
