package com.anto426.liquidmonet.components.feedback.dialog.motion

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import com.anto426.liquidmonet.glass.runtime.LiquidGlassPerformanceState
import com.anto426.liquidmonet.motion.LiquidMotion

internal object LiquidDialogMotion {
    fun enter(performance: LiquidGlassPerformanceState): EnterTransition =
        fadeIn(LiquidMotion.tween(performance, 180, LiquidMotion.EmphasizedDecelerate))

    fun exit(performance: LiquidGlassPerformanceState): ExitTransition =
        fadeOut(LiquidMotion.tween(performance, 130, LiquidMotion.EmphasizedAccelerate))

    fun panelEnter(performance: LiquidGlassPerformanceState): EnterTransition =
        scaleIn(
            animationSpec =
                LiquidMotion.spring(
                    performance,
                    dampingRatio = 0.88f,
                    stiffness = 400f,
                ),
            initialScale = 0.93f,
        ) +
            fadeIn(
                animationSpec =
                    LiquidMotion.tween(
                        performance,
                        200,
                        LiquidMotion.EmphasizedDecelerate,
                    )
            )

    fun panelExit(performance: LiquidGlassPerformanceState): ExitTransition =
        scaleOut(
            animationSpec =
                LiquidMotion.spring(
                    performance,
                    LiquidMotion.ScreenSettleDampingRatio,
                    LiquidMotion.SnappyStiffness,
                ),
            targetScale = 0.95f,
        ) +
            fadeOut(
                animationSpec =
                    LiquidMotion.tween(
                        performance,
                        130,
                        LiquidMotion.EmphasizedAccelerate,
                    )
            )
}
