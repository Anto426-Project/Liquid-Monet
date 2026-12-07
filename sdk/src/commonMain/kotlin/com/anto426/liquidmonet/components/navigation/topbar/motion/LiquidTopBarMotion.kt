package com.anto426.liquidmonet.components.navigation.topbar.motion

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import com.anto426.liquidmonet.glass.runtime.LiquidGlassPerformanceState
import com.anto426.liquidmonet.motion.LiquidMotion

internal object LiquidTopBarMotion {
    private fun motionDisabled(performance: LiquidGlassPerformanceState): Boolean =
        performance.motionScale.isFinite() && performance.motionScale <= 0f

    fun enter(performance: LiquidGlassPerformanceState): EnterTransition =
        if (motionDisabled(performance)) {
            EnterTransition.None
        } else {
            expandVertically(animationSpec = LiquidMotion.interactiveSpring(performance)) +
                fadeIn(
                    LiquidMotion.tween(
                        performance,
                        LiquidMotion.FastDurationMillis,
                        LiquidMotion.EmphasizedDecelerate,
                    )
                )
        }

    fun exit(performance: LiquidGlassPerformanceState): ExitTransition =
        if (motionDisabled(performance)) {
            ExitTransition.None
        } else {
            shrinkVertically(animationSpec = LiquidMotion.snappySpring(performance)) +
                fadeOut(
                    LiquidMotion.tween(
                        performance,
                        120,
                        LiquidMotion.EmphasizedAccelerate,
                    )
                )
        }

    fun navIconEnter(performance: LiquidGlassPerformanceState): EnterTransition =
        if (motionDisabled(performance)) {
            EnterTransition.None
        } else {
            expandHorizontally(
                animationSpec = LiquidMotion.snappySpring(performance),
                expandFrom = Alignment.Start,
            ) +
                scaleIn(
                    animationSpec = LiquidMotion.snappySpring(performance),
                    initialScale = 0.86f,
                ) +
                fadeIn(
                    LiquidMotion.tween(
                        performance,
                        160,
                        LiquidMotion.EmphasizedDecelerate,
                    )
                )
        }

    fun navIconExit(performance: LiquidGlassPerformanceState): ExitTransition =
        if (motionDisabled(performance)) {
            ExitTransition.None
        } else {
            shrinkHorizontally(
                animationSpec = LiquidMotion.snappySpring(performance),
                shrinkTowards = Alignment.Start,
            ) +
                scaleOut(
                    animationSpec = LiquidMotion.snappySpring(performance),
                    targetScale = 0.86f,
                ) +
                fadeOut(
                    LiquidMotion.tween(
                        performance,
                        100,
                        LiquidMotion.EmphasizedAccelerate,
                    )
                )
        }

    @Composable
    fun <T> titleTransition(
        performance: LiquidGlassPerformanceState,
    ): AnimatedContentTransitionScope<T>.() -> ContentTransform =
        remember(performance) {
            {
                if (motionDisabled(performance)) {
                    (EnterTransition.None togetherWith ExitTransition.None).using(null)
                } else {
                    val enter =
                        fadeIn(
                            LiquidMotion.tween(
                                performance = performance,
                                durationMillis = 175,
                                delayMillis = 25,
                                easing = LiquidMotion.EmphasizedDecelerate,
                            )
                        )
                    val exit =
                        fadeOut(
                            LiquidMotion.tween(
                                performance = performance,
                                durationMillis = 85,
                                easing = LiquidMotion.EmphasizedAccelerate,
                            )
                        )
                    (enter togetherWith exit).using(null)
                }
            }
        }
}
