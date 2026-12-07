package com.anto426.liquidmonet.components.menu.contextmenu

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.anto426.liquidmonet.components.internal.LiquidHapticCue
import com.anto426.liquidmonet.components.internal.performLiquidHaptic
import com.anto426.liquidmonet.components.menu.dropdownmenu.LiquidDropdownMenu
import com.anto426.liquidmonet.components.menu.dropdownmenu.internal.LiquidGlassMenuSurface
import com.anto426.liquidmonet.components.menu.dropdownmenu.motion.rememberLiquidDropdownEnterTransition
import com.anto426.liquidmonet.components.menu.dropdownmenu.motion.rememberLiquidDropdownExitTransition
import com.anto426.liquidmonet.glass.LiquidGlassBackdropPolicy
import com.anto426.liquidmonet.glass.LiquidGlassContainerMode
import com.anto426.liquidmonet.glass.LiquidGlassLegibility
import com.anto426.liquidmonet.glass.LocalLiquidGlassContainerMode
import com.anto426.liquidmonet.glass.LocalLiquidGlassLegibility
import com.anto426.liquidmonet.glass.emptyLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.overlay.LiquidGlassDropdownPlacement
import com.anto426.liquidmonet.glass.overlay.LiquidGlassOverlayAnchorState
import com.anto426.liquidmonet.glass.overlay.LocalLiquidGlassOverlayState
import com.anto426.liquidmonet.glass.overlay.liquidGlassOverlayAnchor
import com.anto426.liquidmonet.glass.overlay.rememberLiquidGlassOverlayAnchorState
import com.anto426.liquidmonet.glass.resolveLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.runtime.LocalLiquidGlassPerformance
import com.anto426.liquidmonet.motion.LiquidMotion
import com.anto426.liquidmonet.motion.animateLiquidFloatAsState
import com.kyant.backdrop.Backdrop

/**
 * Resolves a preferred vertical placement for a popover given the anchor vertical center and
 * viewport height so popovers in the lower half open upward instead of clipping.
 */
fun resolveLiquidPopoverPlacement(
    anchorCenterY: Float,
    viewportHeight: Float,
    alignEnd: Boolean = false,
): LiquidGlassDropdownPlacement {
    val openAbove = viewportHeight > 0f && anchorCenterY > viewportHeight * 0.58f
    return when {
        openAbove && alignEnd -> LiquidGlassDropdownPlacement.AboveEnd
        openAbove -> LiquidGlassDropdownPlacement.AboveStart
        alignEnd -> LiquidGlassDropdownPlacement.BelowEnd
        else -> LiquidGlassDropdownPlacement.BelowStart
    }
}

/**
 * Long-press context menu container. Holding [content] lifts the target subtly with haptic
 * feedback and reveals a refractive glass menu anchored over the live scene.
 */
@Composable
fun LiquidContextMenu(
    menuContent: @Composable ColumnScope.(dismiss: () -> Unit) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onTap: (() -> Unit)? = null,
    placement: LiquidGlassDropdownPlacement = LiquidGlassDropdownPlacement.BelowStart,
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
    content: @Composable () -> Unit,
) {
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop)
    val performance = LocalLiquidGlassPerformance.current
    val haptic = LocalHapticFeedback.current
    val anchorState = rememberLiquidGlassOverlayAnchorState()
    var expanded by remember { mutableStateOf(false) }

    val targetScale by
        animateLiquidFloatAsState(
            targetValue = if (expanded) 1.025f else 1f,
            animationSpec =
                LiquidMotion.spring(
                    performance,
                    LiquidMotion.SnappyDampingRatio,
                    LiquidMotion.SnappyStiffness,
                ),
            label = "contextMenuTargetLift",
        )

    Box(
        modifier =
            modifier
                .liquidGlassOverlayAnchor(anchorState)
                .graphicsLayer {
                    scaleX = targetScale
                    scaleY = targetScale
                }
                .pointerInput(enabled, onTap) {
                    if (!enabled) return@pointerInput
                    detectTapGestures(
                        onTap = { onTap?.invoke() },
                        onLongPress = {
                            haptic.performLiquidHaptic(LiquidHapticCue.Threshold)
                            expanded = true
                        },
                    )
                },
    ) {
        content()

        LiquidDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            anchorState = anchorState,
            placement = placement,
            offset = DpOffset(0.dp, 8.dp),
            backdrop = effectiveBackdrop,
        ) {
            menuContent { expanded = false }
        }
    }
}

/**
 * Anchored refractive glass popover built directly on the SDK's [LiquidGlassMenuSurface] so it
 * shares the exact optical blur, specular rim, and frosted legibility of [LiquidDropdownMenu].
 */
@Composable
fun LiquidPopover(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    anchorState: LiquidGlassOverlayAnchorState? = null,
    placement: LiquidGlassDropdownPlacement = LiquidGlassDropdownPlacement.BelowStart,
    offset: DpOffset = DpOffset(0.dp, 8.dp),
    minWidth: Dp = 200.dp,
    maxWidth: Dp = 312.dp,
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
    backdropPolicy: LiquidGlassBackdropPolicy = LiquidGlassBackdropPolicy.SceneFirst,
    legibility: LiquidGlassLegibility = LiquidGlassLegibility.Frosted,
    content: @Composable ColumnScope.() -> Unit,
) {
    val overlayState = LocalLiquidGlassOverlayState.current
    val overlayKey = remember { Any() }
    val anchorBounds = anchorState?.boundsInWindow
    val canUseHostedOverlay = overlayState != null && anchorBounds != null
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop, policy = backdropPolicy)
    val latestOnDismiss by rememberUpdatedState(onDismissRequest)
    val latestContent by rememberUpdatedState(content)

    val surfaceContent: @Composable () -> Unit = {
        // Reset container mode to Isolated so LiquidGlassMenuSurface always renders its frosted
        // refractive surface even when triggered from inside a Shared card/inset group.
        CompositionLocalProvider(
            LocalLiquidGlassContainerMode provides LiquidGlassContainerMode.Layered,
            LocalLiquidGlassLegibility provides legibility,
        ) {
            LiquidGlassMenuSurface(
                backdrop = effectiveBackdrop,
                backdropPolicy = backdropPolicy,
                modifier = modifier,
                minWidth = minWidth,
                maxWidth = maxWidth,
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    content = latestContent,
                )
            }
        }
    }

    LaunchedEffect(expanded, overlayState, anchorBounds, placement, offset, canUseHostedOverlay) {
        if (overlayState != null && anchorBounds != null) {
            if (expanded) {
                overlayState.show(
                    key = overlayKey,
                    anchorBoundsInWindow = anchorBounds,
                    placement = placement,
                    offset = offset,
                    onDismissRequest = { latestOnDismiss() },
                    content = { surfaceContent() },
                )
            } else {
                overlayState.dismiss(overlayKey)
            }
        }
    }

    DisposableEffect(overlayState, overlayKey) {
        onDispose { overlayState?.dismiss(overlayKey) }
    }

    if (!canUseHostedOverlay && expanded) {
        val density = LocalDensity.current
        Popup(
            offset =
                with(density) {
                    IntOffset(offset.x.roundToPx(), offset.y.roundToPx())
                },
            onDismissRequest = onDismissRequest,
            properties = PopupProperties(focusable = true),
        ) {
            AnimatedVisibility(
                visible = true,
                enter = rememberLiquidDropdownEnterTransition(),
                exit = rememberLiquidDropdownExitTransition(),
            ) {
                surfaceContent()
            }
        }
    }
}
