package com.anto426.liquidmonet.components.layout.statehost

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.anto426.liquidmonet.components.layout.animatedswitcher.LiquidAnimatedSwitcher
import com.anto426.liquidmonet.components.layout.animatedswitcher.LiquidSwitcherMode
import com.anto426.liquidmonet.components.layout.animatedswitcher.LiquidSwitcherTransition

/** Standard load lifecycle states rendered by [LiquidStateHost]. */
enum class LiquidContentLoadState {
    Loading,
    Error,
    Empty,
    Content,
}

/**
 * Signals to nested entrance composables (e.g. staggered cards) that content was swapped by a host
 * after initial composition so double-entrance animations can be suppressed cleanly.
 */
val LocalLiquidSuppressEntrance = compositionLocalOf { false }

/**
 * Animated state container switching seamlessly between [LiquidContentLoadState.Loading],
 * [LiquidContentLoadState.Error], [LiquidContentLoadState.Empty], and
 * [LiquidContentLoadState.Content] using [LiquidSwitcherMode.Inline].
 */
@Composable
fun LiquidStateHost(
    state: LiquidContentLoadState,
    modifier: Modifier = Modifier,
    transition: LiquidSwitcherTransition = LiquidSwitcherTransition.FadeThrough,
    loadingContent: @Composable () -> Unit,
    errorContent: @Composable () -> Unit,
    emptyContent: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    var hasSwitched by remember { mutableStateOf(false) }
    var lastState by remember { mutableStateOf(state) }

    LaunchedEffect(state) {
        if (state != lastState) {
            hasSwitched = true
            lastState = state
        }
    }

    LiquidAnimatedSwitcher(
        targetState = state,
        modifier = modifier,
        mode = LiquidSwitcherMode.Inline,
        transition = transition,
    ) { target ->
        CompositionLocalProvider(LocalLiquidSuppressEntrance provides hasSwitched) {
            when (target) {
                LiquidContentLoadState.Loading -> loadingContent()
                LiquidContentLoadState.Error -> errorContent()
                LiquidContentLoadState.Empty -> emptyContent()
                LiquidContentLoadState.Content -> content()
            }
        }
    }
}

/**
 * In-screen tab content host built on [LiquidAnimatedSwitcher] with [LiquidSwitcherMode.Tab]
 * and automatic [LocalLiquidSuppressEntrance] propagation after the first tab switch.
 */
@Composable
fun <T> LiquidTabContentHost(
    targetState: T,
    modifier: Modifier = Modifier,
    transition: LiquidSwitcherTransition = LiquidSwitcherTransition.DirectionalHorizontal,
    contentKey: (T) -> Any = { it as Any },
    content: @Composable (T) -> Unit,
) {
    var hasSwitched by remember { mutableStateOf(false) }
    var initialKey by remember { mutableStateOf(contentKey(targetState)) }

    LaunchedEffect(contentKey(targetState)) {
        if (contentKey(targetState) != initialKey) {
            hasSwitched = true
        }
    }

    LiquidAnimatedSwitcher(
        targetState = targetState,
        modifier = modifier,
        mode = LiquidSwitcherMode.Tab,
        transition = transition,
    ) { tab ->
        CompositionLocalProvider(LocalLiquidSuppressEntrance provides hasSwitched) {
            content(tab)
        }
    }
}
