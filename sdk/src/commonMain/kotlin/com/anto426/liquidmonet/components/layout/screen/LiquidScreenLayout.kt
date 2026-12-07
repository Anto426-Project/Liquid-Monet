package com.anto426.liquidmonet.components.layout.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Shared viewport inset padding provided by the app shell (top bar + bottom nav clearance). */
val LocalLiquidScreenPadding = compositionLocalOf { PaddingValues(0.dp) }

/** Monotonic tick incremented when the active navigation tab is re-tapped to scroll back to top. */
val LocalLiquidScrollToTopTick = compositionLocalOf { 0 }

/**
 * Canonical scrollable page column for Liquid Glass screens.
 *
 * Automatically consumes [LocalLiquidScreenPadding] and [LocalLiquidScrollToTopTick], applies
 * [imePadding], and keeps `graphicsLayer(clip = false)` so glass shadows and highlights breathe
 * cleanly past container bounds.
 */
@Composable
fun LiquidScreenColumn(
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 18.dp,
    verticalSpacing: Dp = 18.dp,
    bottomExtraPadding: Dp = 16.dp,
    contentPadding: PaddingValues = LocalLiquidScreenPadding.current,
    listState: LazyListState = rememberLazyListState(),
    content: @Composable ColumnScope.() -> Unit,
) {
    val scrollToTopTick = LocalLiquidScrollToTopTick.current

    LaunchedEffect(scrollToTopTick) {
        if (
            scrollToTopTick > 0 &&
                (listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0)
        ) {
            listState.animateScrollToItem(0)
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize().imePadding().graphicsLayer(clip = false),
        contentPadding =
            PaddingValues(
                start = horizontalPadding,
                top = contentPadding.calculateTopPadding(),
                end = horizontalPadding,
                bottom = contentPadding.calculateBottomPadding() + bottomExtraPadding,
            ),
    ) {
        item(key = "liquid-screen-column-body", contentType = "liquid-screen-column-body") {
            Column(
                modifier = Modifier.fillMaxWidth().graphicsLayer(clip = false),
                verticalArrangement = Arrangement.spacedBy(verticalSpacing),
                content = content,
            )
        }
    }
}

/**
 * Canonical lazy vertical list screen wrapper with [LocalLiquidScreenPadding],
 * [LocalLiquidScrollToTopTick], [imePadding], and non-clipping glass shadows.
 */
@Composable
fun LiquidScreenLazyColumn(
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 18.dp,
    verticalSpacing: Dp = 14.dp,
    bottomExtraPadding: Dp = 16.dp,
    contentPadding: PaddingValues = LocalLiquidScreenPadding.current,
    listState: LazyListState = rememberLazyListState(),
    content: LazyListScope.() -> Unit,
) {
    val scrollToTopTick = LocalLiquidScrollToTopTick.current

    LaunchedEffect(scrollToTopTick) {
        if (
            scrollToTopTick > 0 &&
                (listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0)
        ) {
            listState.animateScrollToItem(0)
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize().imePadding().graphicsLayer(clip = false),
        verticalArrangement = Arrangement.spacedBy(verticalSpacing),
        contentPadding =
            PaddingValues(
                start = horizontalPadding,
                top = contentPadding.calculateTopPadding(),
                end = horizontalPadding,
                bottom = contentPadding.calculateBottomPadding() + bottomExtraPadding,
            ),
        content = content,
    )
}
