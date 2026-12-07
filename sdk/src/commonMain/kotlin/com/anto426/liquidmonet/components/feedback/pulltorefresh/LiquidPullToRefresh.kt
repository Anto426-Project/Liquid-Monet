package com.anto426.liquidmonet.components.feedback.pulltorefresh

import com.anto426.liquidmonet.components.feedback.pulltorefresh.motion.LiquidPullToRefreshMotion

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.anto426.liquidmonet.components.feedback.progressbar.LiquidProgressIndicator
import com.anto426.liquidmonet.components.feedback.progressbar.LiquidProgressIndicatorStyle
import com.anto426.liquidmonet.components.internal.LiquidHapticCue
import com.anto426.liquidmonet.components.internal.performLiquidHaptic
import com.anto426.liquidmonet.glass.LiquidGlassRole
import com.anto426.liquidmonet.glass.emptyLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.liquidGlass
import com.anto426.liquidmonet.glass.resolveLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.runtime.LocalLiquidGlassPerformance
import com.anto426.liquidmonet.motion.LiquidMotion
import com.anto426.liquidmonet.motion.animateLiquidFloat
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.Capsule
import kotlinx.coroutines.launch

/** Computes normalized pull progress (`0f..1.5f`) relative to [thresholdPx]. */
fun computeLiquidPullProgress(pullDistancePx: Float, thresholdPx: Float): Float {
    if (thresholdPx <= 0f) return 0f
    return (pullDistancePx.coerceAtLeast(0f) / thresholdPx).coerceIn(0f, 1.5f)
}

/** Applies rubber-band resistance to raw downward overscroll distance. */
fun applyLiquidPullResistance(
    rawPullPx: Float,
    thresholdPx: Float,
    maxPullPx: Float,
): Float {
    val positive = rawPullPx.coerceAtLeast(0f)
    if (positive <= 0f || maxPullPx <= 0f) return 0f
    val damped =
        if (positive <= thresholdPx) {
            positive * 0.55f
        } else {
            thresholdPx * 0.55f + (positive - thresholdPx) * 0.24f
        }
    return damped.coerceIn(0f, maxPullPx)
}

/** State holder tracking pull distance and threshold progress for [LiquidPullToRefreshBox]. */
@Stable
class LiquidPullToRefreshState(
    val thresholdPx: Float,
    val maxPullPx: Float,
) {
    internal var rawDistancePx by mutableFloatStateOf(0f)
    var indicatorOffsetPx: Float by mutableFloatStateOf(0f)
        internal set

    val progress: Float
        get() = computeLiquidPullProgress(indicatorOffsetPx, thresholdPx)

    val isThresholdReached: Boolean
        get() = indicatorOffsetPx >= thresholdPx
}

@Composable
fun rememberLiquidPullToRefreshState(
    threshold: Dp = 76.dp,
    maxPull: Dp = 128.dp,
): LiquidPullToRefreshState {
    val density = LocalDensity.current
    val thresholdPx = with(density) { threshold.toPx() }
    val maxPullPx = with(density) { maxPull.toPx() }
    return remember(thresholdPx, maxPullPx) {
        LiquidPullToRefreshState(thresholdPx = thresholdPx, maxPullPx = maxPullPx)
    }
}

/**
 * Pull-to-refresh container with a nested-scroll-driven refractive glass droplet indicator,
 * threshold haptic cue, and smooth spring settle.
 */
@Composable
fun LiquidPullToRefreshBox(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    state: LiquidPullToRefreshState = rememberLiquidPullToRefreshState(),
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
    content: @Composable BoxScope.() -> Unit,
) {
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop)
    val performance = LocalLiquidGlassPerformance.current
    val haptic = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()
    val latestOnRefresh by rememberUpdatedState(onRefresh)
    val latestIsRefreshing by rememberUpdatedState(isRefreshing)
    val latestEnabled by rememberUpdatedState(enabled)
    var hapticFired by remember { mutableStateOf(false) }

    LaunchedEffect(isRefreshing) {
        val targetOffset = if (isRefreshing) state.thresholdPx * 0.85f else 0f
        if (!isRefreshing) {
            state.rawDistancePx = 0f
            hapticFired = false
        }
        animateLiquidFloat(
            initialValue = state.indicatorOffsetPx,
            targetValue = targetOffset,
            animationSpec = LiquidPullToRefreshMotion.settleSpring(performance),
        ) { value, _ ->
            state.indicatorOffsetPx = value
        }
    }

    val nestedScrollConnection =
        remember(state, performance) {
            object : NestedScrollConnection {
                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    if (!latestEnabled || latestIsRefreshing || source != NestedScrollSource.UserInput) {
                        return Offset.Zero
                    }
                    if (available.y < 0f && state.rawDistancePx > 0f) {
                        val nextRaw = (state.rawDistancePx + available.y).coerceAtLeast(0f)
                        val consumedY = nextRaw - state.rawDistancePx
                        state.rawDistancePx = nextRaw
                        state.indicatorOffsetPx =
                            applyLiquidPullResistance(nextRaw, state.thresholdPx, state.maxPullPx)
                        if (!state.isThresholdReached) hapticFired = false
                        return Offset(0f, consumedY)
                    }
                    return Offset.Zero
                }

                override fun onPostScroll(
                    consumed: Offset,
                    available: Offset,
                    source: NestedScrollSource,
                ): Offset {
                    if (!latestEnabled || latestIsRefreshing || source != NestedScrollSource.UserInput) {
                        return Offset.Zero
                    }
                    if (available.y > 0f) {
                        state.rawDistancePx += available.y
                        state.indicatorOffsetPx =
                            applyLiquidPullResistance(
                                state.rawDistancePx,
                                state.thresholdPx,
                                state.maxPullPx,
                            )
                        if (state.isThresholdReached && !hapticFired) {
                            haptic.performLiquidHaptic(LiquidHapticCue.Threshold)
                            hapticFired = true
                        }
                        return Offset(0f, available.y)
                    }
                    return Offset.Zero
                }

                override suspend fun onPreFling(available: Velocity): Velocity {
                    if (!latestEnabled || latestIsRefreshing) return Velocity.Zero
                    if (state.isThresholdReached) {
                        haptic.performLiquidHaptic(LiquidHapticCue.Action)
                        latestOnRefresh()
                    } else if (state.indicatorOffsetPx > 0f) {
                        state.rawDistancePx = 0f
                        hapticFired = false
                        coroutineScope.launch {
                            animateLiquidFloat(
                                initialValue = state.indicatorOffsetPx,
                                targetValue = 0f,
                                animationSpec = LiquidPullToRefreshMotion.releaseSpring(performance),
                            ) { value, _ ->
                                state.indicatorOffsetPx = value
                            }
                        }
                    }
                    return Velocity.Zero
                }
            }
        }

    Box(modifier = modifier.nestedScroll(nestedScrollConnection)) {
        Box(modifier = Modifier.fillMaxSize(), content = content)

        if (isRefreshing || state.indicatorOffsetPx > 1f) {
            val progress = state.progress.coerceIn(0f, 1f)
            val reduceMotion = performance.motionScale <= 0f
            Box(
                modifier =
                    Modifier.align(Alignment.TopCenter)
                        .padding(top = 10.dp)
                        .graphicsLayer {
                            translationY =
                                if (reduceMotion) 0f else (state.indicatorOffsetPx - 28.dp.toPx()).coerceAtLeast(0f)
                            val scale = if (isRefreshing) 1f else (0.65f + 0.35f * progress)
                            scaleX = scale
                            scaleY = scale
                            alpha = if (isRefreshing) 1f else (progress * 1.4f).coerceIn(0f, 1f)
                        }
                        .size(44.dp)
                        .liquidGlass(
                            backdrop = effectiveBackdrop,
                            shape = Capsule(),
                            role = LiquidGlassRole.Control,
                        ),
                contentAlignment = Alignment.Center,
            ) {
                LiquidProgressIndicator(
                    style = LiquidProgressIndicatorStyle.Circular,
                    progress = if (isRefreshing) null else progress.coerceIn(0.08f, 0.96f),
                    indicatorSize = 24.dp,
                    strokeWidth = 3.dp,
                )
            }
        }
    }
}
