package com.anto426.liquidmonet.components.navigation.navigationbar.motion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.Dp
import com.anto426.liquidmonet.glass.runtime.LiquidGlassPerformanceState
import com.anto426.liquidmonet.motion.LiquidMotion
import com.anto426.liquidmonet.motion.animateLiquidDpAsState
import com.anto426.liquidmonet.motion.animateLiquidFloatAsState

/** Motion owned by LiquidNavigationBar; no rendering or application state. */
internal object LiquidNavigationBarMotion {
    @Composable
    fun animateDp(
        targetValue: Dp,
        performance: LiquidGlassPerformanceState,
        label: String,
    ): State<Dp> =
        animateLiquidDpAsState(
            targetValue,
            remember(performance) { LiquidMotion.screenSpring(performance) },
            label,
        )

    @Composable
    fun animateAlpha(
        targetValue: Float,
        performance: LiquidGlassPerformanceState,
        label: String,
    ): State<Float> =
        animateLiquidFloatAsState(
            targetValue,
            remember(performance) {
                LiquidMotion.tween(performance, LiquidMotion.FastDurationMillis, LiquidMotion.EmphasizedDecelerate)
            },
            label,
        )

    @Composable
    fun animateScale(
        targetValue: Float,
        performance: LiquidGlassPerformanceState,
        label: String,
    ): State<Float> =
        animateLiquidFloatAsState(
            targetValue,
            remember(performance) { LiquidMotion.screenSpring(performance) },
            label,
        )
}
