package com.anto426.liquidmonet.components.buttons.floatingactionbutton.motion

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.unit.Dp
import com.anto426.liquidmonet.glass.runtime.LiquidGlassPerformanceState
import com.anto426.liquidmonet.motion.LiquidMotion
import com.anto426.liquidmonet.motion.animateLiquidColorAsState
import com.anto426.liquidmonet.motion.animateLiquidDpAsState
import com.anto426.liquidmonet.motion.animateLiquidFloatAsState

/** Motion owned by LiquidFloatingActionButton; no rendering or application state. */
internal object LiquidFloatingActionButtonMotion {
    @Composable
    fun animateDpPrimary(
        targetValue: Dp,
        performance: LiquidGlassPerformanceState,
        label: String,
    ): State<Dp> =
        animateLiquidDpAsState(
            targetValue,
            remember(performance) { LiquidMotion.spatialSpring(performance) },
            label,
        )

    @Composable
    fun animateFloat(
        targetValue: Float,
        performance: LiquidGlassPerformanceState,
        label: String,
    ): State<Float> =
        animateLiquidFloatAsState(
            targetValue,
            remember(performance) { LiquidMotion.snappySpring(performance) },
            label,
        )

    @Composable
    fun animateDpSecondary(
        targetValue: Dp,
        performance: LiquidGlassPerformanceState,
        label: String,
    ): State<Dp> =
        animateLiquidDpAsState(
            targetValue,
            remember(performance) { LiquidMotion.interactiveSpring(performance) },
            label,
        )

    @Composable
    fun animateColor(
        targetValue: Color,
        performance: LiquidGlassPerformanceState,
        label: String,
    ): State<Color> =
        animateLiquidColorAsState(
            targetValue,
            remember(performance) {
                LiquidMotion.tween(performance, LiquidMotion.FastDurationMillis)
            },
            label,
        )

    fun enter(performance: LiquidGlassPerformanceState): EnterTransition =
        fadeIn(
            animationSpec =
                LiquidMotion.tween(
                    performance,
                    LiquidMotion.FastDurationMillis,
                    LiquidMotion.EmphasizedDecelerate,
                )
        ) +
            expandHorizontally(
                animationSpec = LiquidMotion.spatialSpring(performance),
                expandFrom = Alignment.Start,
            )

    fun exit(performance: LiquidGlassPerformanceState): ExitTransition =
        fadeOut(
            animationSpec =
                LiquidMotion.tween(
                    performance,
                    LiquidMotion.FastDurationMillis,
                    LiquidMotion.EmphasizedAccelerate,
                )
        ) +
            shrinkHorizontally(
                animationSpec = LiquidMotion.spatialSpring(performance),
                shrinkTowards = Alignment.Start,
            )

    fun snappyFloatSpring(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<Float> =
        LiquidMotion.spring(
            performance,
            LiquidMotion.SnappyDampingRatio,
            LiquidMotion.SnappyStiffness,
        )

    fun snappyDpSpring(performance: LiquidGlassPerformanceState): FiniteAnimationSpec<Dp> =
        LiquidMotion.spring(
            performance,
            LiquidMotion.SnappyDampingRatio,
            LiquidMotion.SnappyStiffness,
        )

    fun speedDialItemEnter(
        performance: LiquidGlassPerformanceState,
        delayMs: Int,
    ): EnterTransition =
        fadeIn(LiquidMotion.tween(performance, 150, delayMillis = delayMs)) +
            slideInVertically(
                animationSpec =
                    LiquidMotion.spring(
                        performance,
                        LiquidMotion.FluidDampingRatio,
                        LiquidMotion.FluidStiffness,
                    ),
                initialOffsetY = { it / 2 },
            ) +
            scaleIn(
                initialScale = 0.88f,
                transformOrigin = TransformOrigin(1f, 0.5f),
                animationSpec = LiquidMotion.spring(performance),
            )

    fun speedDialItemExit(performance: LiquidGlassPerformanceState): ExitTransition =
        fadeOut(LiquidMotion.tween(performance, 110)) +
            slideOutVertically(targetOffsetY = { it / 2 }) +
            scaleOut(
                targetScale = 0.90f,
                transformOrigin = TransformOrigin(1f, 0.5f),
            )
}
