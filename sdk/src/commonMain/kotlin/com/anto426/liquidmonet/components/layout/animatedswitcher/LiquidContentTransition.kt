package com.anto426.liquidmonet.components.layout.animatedswitcher

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.anto426.liquidmonet.components.layout.animatedswitcher.motion.LiquidAnimatedSwitcherMotion
import com.anto426.liquidmonet.components.layout.animatedswitcher.motion.TransitionZOrderState
import com.anto426.liquidmonet.glass.runtime.LocalLiquidGlassPerformance

/**
 * Shared monotonic Z-order coordinator across forward, pop, and predictive-pop navigation
 * transitions so layered slides and depth transitions never invert their stacking order.
 */
@Stable
class LiquidTransitionZOrder<T> internal constructor(
    internal val state: TransitionZOrderState<T> = TransitionZOrderState(),
)

/** Remembers a shared [LiquidTransitionZOrder] instance for a navigation host. */
@Composable
fun <T> rememberLiquidTransitionZOrder(): LiquidTransitionZOrder<T> =
    remember { LiquidTransitionZOrder() }

/**
 * Bundled forward, pop, and predictive-pop specs sharing one [LiquidTransitionZOrder], ready to
 * pass directly into Navigation 3 `NavDisplay`.
 */
@Immutable
data class LiquidNavigationTransitions<T>(
    val transitionSpec: AnimatedContentTransitionScope<T>.() -> ContentTransform,
    val popTransitionSpec: AnimatedContentTransitionScope<T>.() -> ContentTransform,
    val predictivePopTransitionSpec: AnimatedContentTransitionScope<T>.(swipeEdge: Int) -> ContentTransform,
)

/**
 * The same presets as [LiquidAnimatedSwitcher], for an existing navigation/content host.
 * Pass the returned lambda to that host's transition spec; this does not create another host.
 * [transitionFor] chooses a preset for a state pair, for example `None` across a session boundary.
 * Application route policy stays with the caller; timings, transforms, RTL and reduced motion
 * remain owned by the SDK. Pass a shared [zOrder] when wiring separate forward and pop specs.
 */
@Composable
fun <T> rememberLiquidContentTransition(
    transition: LiquidSwitcherTransition = LiquidSwitcherTransition.LiquidMorph,
    isForward: ((T, T) -> Boolean)? = null,
    transitionFor: ((T, T) -> LiquidSwitcherTransition)? = null,
    zOrder: LiquidTransitionZOrder<T> = rememberLiquidTransitionZOrder(),
): AnimatedContentTransitionScope<T>.() -> ContentTransform =
    LiquidAnimatedSwitcherMotion.contentTransition(
        performance = LocalLiquidGlassPerformance.current,
        transition = transition,
        isForward = isForward,
        isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr,
        transitionFor = transitionFor,
        zOrder = zOrder.state,
    )

/**
 * Edge-aware, linearly seekable predictive-pop transition designed for Navigation 3 `NavDisplay`'s
 * `predictivePopTransitionSpec`.
 *
 * Tracks left- and right-edge back swipes 1:1 with the gesture progress while respecting reduced
 * motion, [LiquidSwitcherTransition.None], and shared [zOrder] layering.
 */
@Composable
fun <T> rememberLiquidPredictivePopTransition(
    transition: LiquidSwitcherTransition = LiquidSwitcherTransition.SlideHorizontal,
    transitionFor: ((T, T) -> LiquidSwitcherTransition)? = null,
    zOrder: LiquidTransitionZOrder<T> = rememberLiquidTransitionZOrder(),
): AnimatedContentTransitionScope<T>.(swipeEdge: Int) -> ContentTransform =
    LiquidAnimatedSwitcherMotion.predictivePopTransition(
        performance = LocalLiquidGlassPerformance.current,
        transition = transition,
        transitionFor = transitionFor,
        zOrder = zOrder.state,
    )

/**
 * Remembers coordinated forward, pop, and predictive-pop transitions sharing one monotonic Z-order
 * for Navigation 3 `NavDisplay`.
 */
@Composable
fun <T> rememberLiquidNavigationTransitions(
    transition: LiquidSwitcherTransition = LiquidSwitcherTransition.SlideHorizontal,
    isForward: ((from: T, to: T, isPop: Boolean) -> Boolean)? = null,
    transitionFor: ((T, T) -> LiquidSwitcherTransition)? = null,
): LiquidNavigationTransitions<T> {
    val sharedZOrder = rememberLiquidTransitionZOrder<T>()
    val forwardSpec =
        rememberLiquidContentTransition(
            transition = transition,
            isForward = isForward?.let { resolver -> { from, to -> resolver(from, to, false) } },
            transitionFor = transitionFor,
            zOrder = sharedZOrder,
        )
    val popSpec =
        rememberLiquidContentTransition(
            transition = transition,
            isForward = isForward?.let { resolver -> { from, to -> resolver(from, to, true) } },
            transitionFor = transitionFor,
            zOrder = sharedZOrder,
        )
    val predictivePopSpec =
        rememberLiquidPredictivePopTransition(
            transition = transition,
            transitionFor = transitionFor,
            zOrder = sharedZOrder,
        )
    return remember(forwardSpec, popSpec, predictivePopSpec) {
        LiquidNavigationTransitions(
            transitionSpec = forwardSpec,
            popTransitionSpec = popSpec,
            predictivePopTransitionSpec = predictivePopSpec,
        )
    }
}
