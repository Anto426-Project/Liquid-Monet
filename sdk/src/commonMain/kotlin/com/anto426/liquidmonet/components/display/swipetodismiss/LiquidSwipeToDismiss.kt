package com.anto426.liquidmonet.components.display.swipetodismiss

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastCoerceIn
import androidx.compose.ui.util.lerp
import com.anto426.liquidmonet.components.display.swipetodismiss.motion.LiquidSwipeToDismissMotion
import com.anto426.liquidmonet.components.internal.LiquidHapticCue
import com.anto426.liquidmonet.components.internal.LiquidInputNormalization
import com.anto426.liquidmonet.components.internal.liquidControlInteractive
import com.anto426.liquidmonet.components.internal.performLiquidHaptic
import com.anto426.liquidmonet.components.internal.rememberLiquidControlHighlight
import com.anto426.liquidmonet.glass.LiquidGlassContainerMode
import com.anto426.liquidmonet.glass.LiquidGlassLegibility
import com.anto426.liquidmonet.glass.LiquidGlassRole
import com.anto426.liquidmonet.glass.LocalLiquidGlassContainerMode
import com.anto426.liquidmonet.glass.liquidGlass
import com.anto426.liquidmonet.glass.overlay.LocalLiquidGlassContentBackdrop
import com.anto426.liquidmonet.glass.resolveLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.runtime.LocalLiquidGlassPerformance
import com.anto426.liquidmonet.icons.LiquidIcons
import com.anto426.liquidmonet.motion.LiquidDragMotion
import com.anto426.liquidmonet.motion.animateLiquidFloat
import com.anto426.liquidmonet.theme.LiquidGlassDefaults
import com.anto426.liquidmonet.theme.LiquidGlassTheme
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.emptyBackdrop
import com.kyant.shapes.Capsule
import com.kyant.shapes.RoundedRectangle
import kotlin.math.abs
import kotlinx.coroutines.launch

/**
 * Legacy alias for the single-action swipe overload of [LiquidSwipeBox].
 */
@Deprecated(
    message = "Use LiquidSwipeBox instead.",
    replaceWith = ReplaceWith(
        "LiquidSwipeBox(modifier, onDismissLeft, onDismissRight, leftActionIcon, leftActionColor, rightActionIcon, rightActionColor, threshold, maxDrag, shape, backdrop, content)",
        "com.anto426.liquidmonet.components.display.swipetodismiss.LiquidSwipeBox",
    ),
)
@Composable
fun LiquidSwipeToDismissBox(
    modifier: Modifier = Modifier,
    onDismissLeft: (() -> Unit)? = null,
    onDismissRight: (() -> Unit)? = null,
    leftActionIcon: ImageVector = LiquidIcons.Star,
    leftActionColor: Color = MaterialTheme.colorScheme.primary,
    rightActionIcon: ImageVector = LiquidIcons.Delete,
    rightActionColor: Color = Color.Unspecified,
    threshold: Dp = 95.dp,
    maxDrag: Dp = 150.dp,
    shape: Shape = RoundedRectangle(20.dp),
    backdrop: Backdrop = emptyBackdrop(),
    content: @Composable () -> Unit,
) {
    LiquidSwipeBox(
        modifier = modifier,
        onDismissLeft = onDismissLeft,
        onDismissRight = onDismissRight,
        leftActionIcon = leftActionIcon,
        leftActionColor = leftActionColor,
        rightActionIcon = rightActionIcon,
        rightActionColor = rightActionColor,
        threshold = threshold,
        maxDrag = maxDrag,
        shape = shape,
        backdrop = backdrop,
        content = content,
    )
}

/**
 * LiquidSwipeBox - Optical Liquid Glass Swipe-to-Action Container (single-action viscous dismiss).
 * Tracks the finger directly with bounded resistance and the shared navigation return spring.
 */
@Composable
fun LiquidSwipeBox(
    modifier: Modifier = Modifier,
    onDismissLeft: (() -> Unit)? = null, // Swiping left reveals right action (e.g. Delete)
    onDismissRight: (() -> Unit)? = null, // Swiping right reveals left action (e.g. Favorite)
    leftActionIcon: ImageVector = LiquidIcons.Star,
    leftActionColor: Color = MaterialTheme.colorScheme.primary,
    rightActionIcon: ImageVector = LiquidIcons.Delete,
    rightActionColor: Color = Color.Unspecified,
    threshold: Dp = 95.dp,
    maxDrag: Dp = 150.dp,
    shape: Shape = RoundedRectangle(20.dp),
    backdrop: Backdrop = emptyBackdrop(),
    content: @Composable () -> Unit,
) {
    LiquidInputNormalization.positive(threshold, "LiquidSwipeToDismissBox threshold")
    LiquidInputNormalization.positive(maxDrag, "LiquidSwipeToDismissBox maxDrag")
    require(maxDrag >= threshold) {
        "LiquidSwipeToDismissBox maxDrag must be greater than or equal to threshold."
    }
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop)
    val performance = LocalLiquidGlassPerformance.current
    val resolvedRightActionColor =
        if (rightActionColor.isSpecified) rightActionColor else LiquidGlassTheme.colors.error

    val density = LocalDensity.current
    val hapticFeedback = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()
    var hasTriggeredHaptic by remember { mutableStateOf(false) }

    val thresholdPx = with(density) { threshold.toPx() }
    val maxDragPx = with(density) { maxDrag.toPx() }

    val motion = LiquidSwipeToDismissMotion.rememberSwipe(thresholdPx, maxDragPx, performance)
    val currentLeft = rememberUpdatedState(onDismissLeft)
    val currentRight = rememberUpdatedState(onDismissRight)
    val currentOffset = motion.offset
    val dragFraction =
        if (thresholdPx > 0) (abs(currentOffset) / thresholdPx).fastCoerceIn(0f, 1.6f) else 0f
    val isPastThreshold = abs(currentOffset) >= thresholdPx

    LaunchedEffect(isPastThreshold) {
        if (isPastThreshold && !hasTriggeredHaptic) {
            hapticFeedback.performLiquidHaptic(LiquidHapticCue.Threshold)
            hasTriggeredHaptic = true
        } else if (!isPastThreshold) {
            hasTriggeredHaptic = false
        }
    }

    Box(
        modifier =
            modifier.fillMaxWidth().pointerInput(thresholdPx, maxDragPx, motion) {
                detectHorizontalDragGestures(
                    onDragStart = {
                        hasTriggeredHaptic = false
                        motion.begin()
                    },
                    onDragEnd = {
                        val finalOffset = motion.offset
                        val action =
                            when {
                                finalOffset <= -thresholdPx -> currentLeft.value
                                finalOffset >= thresholdPx -> currentRight.value
                                else -> null
                            }
                        if (action != null) {
                            hapticFeedback.performLiquidHaptic(LiquidHapticCue.Action)
                            action()
                        }
                        motion.release()
                    },
                    onDragCancel = { motion.release() },
                    onHorizontalDrag = { change, amount ->
                        change.consume()
                        motion.move(amount, currentLeft.value != null, currentRight.value != null)
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        // Optical Liquid Action Underlayer with True Viscous Metaball Extrusion & Pinch-Off
        if (abs(currentOffset) > 1.5f) {
            val isSwipingRight = currentOffset > 0 // reveals left action
            val actionColor = if (isSwipingRight) leftActionColor else resolvedRightActionColor
            val actionIcon = if (isSwipingRight) leftActionIcon else rightActionIcon
            val liquidPath = remember { androidx.compose.ui.graphics.Path() }
            val specularPath = remember { androidx.compose.ui.graphics.Path() }

            Box(
                modifier =
                    Modifier.matchParentSize().clip(shape).drawBehind {
                        val w = size.width
                        val h = size.height
                        val centerY = h / 2f
                        val podRadius = 26.dp.toPx()
                        val podCenterX =
                            if (isSwipingRight) {
                                (32.dp.toPx() + (abs(currentOffset) * 0.42f)).coerceAtMost(
                                    w * 0.45f
                                )
                            } else {
                                (w - 32.dp.toPx() - (abs(currentOffset) * 0.42f)).coerceAtLeast(
                                    w * 0.55f
                                )
                            }
                        val glowCenter = androidx.compose.ui.geometry.Offset(podCenterX, centerY)

                        // 1. Fluid Ambient Chromatic Glow Bloom & Shockwave
                        val glowRadius = h * 1.8f * dragFraction.coerceAtMost(1.4f)
                        drawCircle(
                            brush =
                                Brush.radialGradient(
                                    colors =
                                        listOf(
                                            actionColor.copy(
                                                alpha =
                                                    if (isPastThreshold) 0.55f
                                                    else 0.32f * dragFraction.coerceAtMost(1f)
                                            ),
                                            actionColor.copy(
                                                alpha = 0.10f * dragFraction.coerceAtMost(1f)
                                            ),
                                            actionColor.copy(alpha = 0f),
                                        ),
                                    center = glowCenter,
                                    radius = glowRadius,
                                ),
                            radius = glowRadius,
                            center = glowCenter,
                        )

                        // Concentric Liquid Ripple Shockwave upon crossing threshold
                        if (isPastThreshold) {
                            val rippleProgress = ((dragFraction - 1f) / 0.6f).coerceIn(0f, 1f)
                            drawCircle(
                                color = actionColor.copy(alpha = 0.60f * (1f - rippleProgress)),
                                radius = podRadius + (28.dp.toPx() * rippleProgress),
                                center = glowCenter,
                                style =
                                    androidx.compose.ui.graphics.drawscope.Stroke(
                                        width = (2.8f * (1f - rippleProgress)).dp.toPx()
                                    ),
                            )
                        }

                        // 2. Organic Viscous Liquid Metaball Bridge with Pinch-Off Detachment
                        val isPinchedOff = dragFraction >= 1.05f
                        liquidPath.rewind()

                        if (!isPinchedOff) {
                            val neckWidth =
                                (h * 0.46f * (1f - dragFraction * 0.82f)).coerceAtLeast(6.dp.toPx())
                            if (isSwipingRight) {
                                val edgeX = 0f
                                liquidPath.moveTo(edgeX, centerY - neckWidth)
                                liquidPath.cubicTo(
                                    edgeX + podCenterX * 0.40f,
                                    centerY - neckWidth * 0.85f,
                                    podCenterX - podRadius * 0.88f,
                                    centerY - podRadius,
                                    podCenterX,
                                    centerY - podRadius,
                                )
                                liquidPath.arcTo(
                                    rect =
                                        androidx.compose.ui.geometry.Rect(
                                            podCenterX - podRadius,
                                            centerY - podRadius,
                                            podCenterX + podRadius,
                                            centerY + podRadius,
                                        ),
                                    startAngleDegrees = -90f,
                                    sweepAngleDegrees = 180f,
                                    forceMoveTo = false,
                                )
                                liquidPath.cubicTo(
                                    podCenterX - podRadius * 0.88f,
                                    centerY + podRadius,
                                    edgeX + podCenterX * 0.40f,
                                    centerY + neckWidth * 0.85f,
                                    edgeX,
                                    centerY + neckWidth,
                                )
                                liquidPath.close()
                            } else {
                                val edgeX = w
                                liquidPath.moveTo(edgeX, centerY - neckWidth)
                                liquidPath.cubicTo(
                                    edgeX - (w - podCenterX) * 0.40f,
                                    centerY - neckWidth * 0.85f,
                                    podCenterX + podRadius * 0.88f,
                                    centerY - podRadius,
                                    podCenterX,
                                    centerY - podRadius,
                                )
                                liquidPath.arcTo(
                                    rect =
                                        androidx.compose.ui.geometry.Rect(
                                            podCenterX - podRadius,
                                            centerY - podRadius,
                                            podCenterX + podRadius,
                                            centerY + podRadius,
                                        ),
                                    startAngleDegrees = -90f,
                                    sweepAngleDegrees = -180f,
                                    forceMoveTo = false,
                                )
                                liquidPath.cubicTo(
                                    podCenterX + podRadius * 0.88f,
                                    centerY + podRadius,
                                    edgeX - (w - podCenterX) * 0.40f,
                                    centerY + neckWidth * 0.85f,
                                    edgeX,
                                    centerY + neckWidth,
                                )
                                liquidPath.close()
                            }

                            // Fill viscous liquid body
                            val liquidBrush =
                                Brush.horizontalGradient(
                                    colors =
                                        if (isSwipingRight) {
                                            listOf(
                                                actionColor.copy(alpha = 0.38f),
                                                actionColor.copy(alpha = 0.78f),
                                            )
                                        } else {
                                            listOf(
                                                actionColor.copy(alpha = 0.78f),
                                                actionColor.copy(alpha = 0.38f),
                                            )
                                        },
                                    startX = if (isSwipingRight) 0f else podCenterX - podRadius,
                                    endX = if (isSwipingRight) podCenterX + podRadius else w,
                                )
                            drawPath(liquidPath, liquidBrush)
                        }

                        // 3. Specular Caustic Reflection Arc on the Droplet
                        specularPath.rewind()
                        val arcRadius = podRadius * 0.80f
                        specularPath.addArc(
                            oval =
                                androidx.compose.ui.geometry.Rect(
                                    podCenterX - arcRadius,
                                    centerY - arcRadius - 3.dp.toPx(),
                                    podCenterX + arcRadius,
                                    centerY + arcRadius - 3.dp.toPx(),
                                ),
                            startAngleDegrees = if (isSwipingRight) 190f else -10f,
                            sweepAngleDegrees = if (isSwipingRight) 130f else -130f,
                        )
                        drawPath(
                            path = specularPath,
                            color =
                                Color.White.copy(
                                    alpha =
                                        if (isPastThreshold) 0.85f
                                        else 0.45f * dragFraction.coerceAtMost(1f)
                                ),
                            style =
                                androidx.compose.ui.graphics.drawscope.Stroke(
                                    width = 2.6.dp.toPx(),
                                    cap = androidx.compose.ui.graphics.StrokeCap.Round,
                                ),
                        )
                    }
            ) {
                // Free Floating Optical Liquid Glass Sphere with Snell Refraction
                val basePodScale =
                    lerp(
                        0.65f,
                        if (isPastThreshold) 1.28f else 1.08f,
                        dragFraction.fastCoerceIn(0f, 1f),
                    )
                val podAlpha = lerp(0.35f, 1f, (dragFraction / 0.35f).fastCoerceIn(0f, 1f))

                val podContainerColor =
                    if (isPastThreshold) actionColor.copy(alpha = 0.92f)
                    else actionColor.copy(alpha = 0.35f)
                val podIconTint =
                    LiquidGlassDefaults.contentColorFor(
                        containerColor = podContainerColor,
                        colorScheme = MaterialTheme.colorScheme,
                    )

                Box(
                    modifier =
                        Modifier.size(52.dp)
                            .align(Alignment.CenterStart)
                            .graphicsLayer {
                                val podRadiusPx = 26.dp.toPx()
                                val targetCenterX =
                                    if (isSwipingRight) {
                                        (32.dp.toPx() + (abs(currentOffset) * 0.42f)).coerceAtMost(
                                            size.width * 0.45f
                                        )
                                    } else {
                                        (size.width - 32.dp.toPx() - (abs(currentOffset) * 0.42f))
                                            .coerceAtLeast(size.width * 0.55f)
                                    }
                                translationX = targetCenterX - podRadiusPx
                                scaleX = basePodScale
                                scaleY = basePodScale
                                alpha = podAlpha
                            }
                            .liquidGlass(
                                backdrop = effectiveBackdrop,
                                shape = Capsule(),
                                role = LiquidGlassRole.Control,
                                containerColor = podContainerColor,
                            ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = actionIcon,
                        contentDescription = null,
                        tint = podIconTint,
                        modifier =
                            Modifier.size(26.dp).graphicsLayer {
                                rotationZ =
                                    if (isSwipingRight) (1f - dragFraction) * -28f
                                    else (1f - dragFraction) * 28f
                                scaleX = if (isPastThreshold) 1.15f else 1.0f
                                scaleY = if (isPastThreshold) 1.15f else 1.0f
                            },
                    )
                }
            }
        }

        // Foreground Content Card with Fluid Squeeze and 3D Perspective Tilt
        Box(
            modifier =
                Modifier.fillMaxWidth()
                    .graphicsLayer {
                        translationX = currentOffset
                        val deformation =
                            if (motion.motionEnabled) dragFraction.coerceAtMost(1f) else 0f
                        scaleX = 1f + deformation * 0.02f
                        scaleY = 1f - deformation * 0.014f
                    }
                    .liquidGlass(
                        backdrop = effectiveBackdrop,
                        shape = shape,
                        role = LiquidGlassRole.Surface,
                    )
        ) {
            CompositionLocalProvider(
                LocalLiquidGlassContentBackdrop provides effectiveBackdrop,
                LocalLiquidGlassContainerMode provides LiquidGlassContainerMode.Shared,
            ) {
                content()
            }
        }
    }
}

/** Action descriptor revealed by [LiquidSwipeActionsBox] on either the start or end side. */
@Immutable
data class LiquidSwipeAction(
    val icon: ImageVector,
    val label: String? = null,
    val containerColor: Color = Color.Unspecified,
    val contentColor: Color = Color.Unspecified,
    val onClick: () -> Unit,
)

/** Resting snap position for [LiquidSwipeActionsBox]. */
enum class LiquidSwipeTrayState {
    Closed,
    StartOpen,
    EndOpen,
}

/** Clamps a horizontal drag offset to the available start/end action trays with elastic overscroll. */
fun clampLiquidSwipeOffset(
    rawOffsetPx: Float,
    startTrayWidthPx: Float,
    endTrayWidthPx: Float,
    overscrollResistance: Float = 0.25f,
): Float {
    val resistance = overscrollResistance.coerceIn(0f, 1f)
    val maxPositive = startTrayWidthPx.coerceAtLeast(0f)
    val maxNegative = -endTrayWidthPx.coerceAtLeast(0f)
    return when {
        rawOffsetPx > maxPositive ->
            if (maxPositive == 0f) 0f else maxPositive + (rawOffsetPx - maxPositive) * resistance
        rawOffsetPx < maxNegative ->
            if (maxNegative == 0f) 0f else maxNegative + (rawOffsetPx - maxNegative) * resistance
        else -> rawOffsetPx
    }
}

/** Resolves the resting [LiquidSwipeTrayState] after a horizontal drag or fling ends. */
fun resolveLiquidSwipeActionsSettle(
    currentOffsetPx: Float,
    velocityPx: Float,
    startTrayWidthPx: Float,
    endTrayWidthPx: Float,
    flingVelocityThresholdPx: Float = 600f,
): LiquidSwipeTrayState {
    if (startTrayWidthPx > 0f && velocityPx > flingVelocityThresholdPx && currentOffsetPx > 0f) {
        return LiquidSwipeTrayState.StartOpen
    }
    if (endTrayWidthPx > 0f && velocityPx < -flingVelocityThresholdPx && currentOffsetPx < 0f) {
        return LiquidSwipeTrayState.EndOpen
    }
    if (startTrayWidthPx > 0f && currentOffsetPx >= startTrayWidthPx * 0.45f) {
        return LiquidSwipeTrayState.StartOpen
    }
    if (endTrayWidthPx > 0f && currentOffsetPx <= -endTrayWidthPx * 0.45f) {
        return LiquidSwipeTrayState.EndOpen
    }
    return LiquidSwipeTrayState.Closed
}

/**
 * Multi-action tray overload of [LiquidSwipeBox] that reveals spring-snapped start and/or end
 * glass action trays (e.g., Pin, Archive, Delete) while keeping the foreground card interactive.
 */
@Composable
fun LiquidSwipeBox(
    startActions: List<LiquidSwipeAction> = emptyList(),
    endActions: List<LiquidSwipeAction> = emptyList(),
    modifier: Modifier = Modifier,
    actionWidth: Dp = 74.dp,
    autoCloseOnAction: Boolean = true,
    shape: Shape = RoundedRectangle(20.dp),
    backdrop: Backdrop = emptyBackdrop(),
    content: @Composable () -> Unit,
) {
    LiquidInputNormalization.positive(actionWidth, "LiquidSwipeActionsBox actionWidth")
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop)
    val performance = LocalLiquidGlassPerformance.current
    val density = LocalDensity.current
    val hapticFeedback = LocalHapticFeedback.current
    val colorScheme = MaterialTheme.colorScheme
    val coroutineScope = rememberCoroutineScope()

    val itemSpacing = 6.dp
    val trayPadding = 6.dp
    val startTrayWidthDp =
        if (startActions.isEmpty()) 0.dp
        else actionWidth * startActions.size + itemSpacing * (startActions.size - 1) + trayPadding * 2
    val endTrayWidthDp =
        if (endActions.isEmpty()) 0.dp
        else actionWidth * endActions.size + itemSpacing * (endActions.size - 1) + trayPadding * 2

    val startTrayWidthPx = with(density) { startTrayWidthDp.toPx() }
    val endTrayWidthPx = with(density) { endTrayWidthDp.toPx() }
    val flingThresholdPx = with(density) { 450.dp.toPx() }

    var offsetPx by remember { mutableFloatStateOf(0f) }
    var trayState by remember { mutableStateOf(LiquidSwipeTrayState.Closed) }

    fun animateTo(targetState: LiquidSwipeTrayState) {
        trayState = targetState
        val targetOffset =
            when (targetState) {
                LiquidSwipeTrayState.Closed -> 0f
                LiquidSwipeTrayState.StartOpen -> startTrayWidthPx
                LiquidSwipeTrayState.EndOpen -> -endTrayWidthPx
            }
        coroutineScope.launch {
            animateLiquidFloat(
                initialValue = offsetPx,
                targetValue = targetOffset,
                animationSpec = LiquidDragMotion.panelReturn(performance),
            ) { value, _ ->
                offsetPx = value
            }
        }
    }

    Box(
        modifier = modifier.fillMaxWidth().clip(shape),
        contentAlignment = Alignment.Center,
    ) {
        // Start tray (revealed when swiping right)
        if (startActions.isNotEmpty() && offsetPx > 1f) {
            val revealProgress = (offsetPx / startTrayWidthPx.coerceAtLeast(1f)).coerceIn(0f, 1f)
            Row(
                modifier =
                    Modifier.matchParentSize()
                        .padding(horizontal = trayPadding, vertical = 4.dp)
                        .graphicsLayer { alpha = (revealProgress * 1.4f).coerceIn(0f, 1f) },
                horizontalArrangement = Arrangement.spacedBy(itemSpacing, Alignment.Start),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                startActions.forEach { action ->
                    SwipeActionPill(
                        action = action,
                        width = actionWidth,
                        revealProgress = revealProgress,
                        backdrop = effectiveBackdrop,
                        defaultContainerColor = colorScheme.primary,
                        onInvoke = {
                            hapticFeedback.performLiquidHaptic(LiquidHapticCue.Action)
                            action.onClick()
                            if (autoCloseOnAction) animateTo(LiquidSwipeTrayState.Closed)
                        },
                    )
                }
            }
        }

        // End tray (revealed when swiping left)
        if (endActions.isNotEmpty() && offsetPx < -1f) {
            val revealProgress = (abs(offsetPx) / endTrayWidthPx.coerceAtLeast(1f)).coerceIn(0f, 1f)
            Row(
                modifier =
                    Modifier.matchParentSize()
                        .padding(horizontal = trayPadding, vertical = 4.dp)
                        .graphicsLayer { alpha = (revealProgress * 1.4f).coerceIn(0f, 1f) },
                horizontalArrangement = Arrangement.spacedBy(itemSpacing, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                endActions.forEach { action ->
                    SwipeActionPill(
                        action = action,
                        width = actionWidth,
                        revealProgress = revealProgress,
                        backdrop = effectiveBackdrop,
                        defaultContainerColor = LiquidGlassTheme.colors.error,
                        onInvoke = {
                            hapticFeedback.performLiquidHaptic(LiquidHapticCue.Action)
                            action.onClick()
                            if (autoCloseOnAction) animateTo(LiquidSwipeTrayState.Closed)
                        },
                    )
                }
            }
        }

        // Foreground surface (Isolated + Frosted so swiped action pills never bleed through the card)
        CompositionLocalProvider(
            LocalLiquidGlassContainerMode provides LiquidGlassContainerMode.Layered,
        ) {
            Box(
                modifier =
                    Modifier.fillMaxWidth()
                        .graphicsLayer { translationX = offsetPx }
                        .draggable(
                            orientation = Orientation.Horizontal,
                            enabled = startActions.isNotEmpty() || endActions.isNotEmpty(),
                            state =
                                rememberDraggableState { delta ->
                                    offsetPx =
                                        clampLiquidSwipeOffset(
                                            rawOffsetPx = offsetPx + delta,
                                            startTrayWidthPx = startTrayWidthPx,
                                            endTrayWidthPx = endTrayWidthPx,
                                        )
                                },
                            onDragStopped = { velocity ->
                                val nextState =
                                    resolveLiquidSwipeActionsSettle(
                                        currentOffsetPx = offsetPx,
                                        velocityPx = velocity,
                                        startTrayWidthPx = startTrayWidthPx,
                                        endTrayWidthPx = endTrayWidthPx,
                                        flingVelocityThresholdPx = flingThresholdPx,
                                    )
                                if (nextState != trayState && nextState != LiquidSwipeTrayState.Closed) {
                                    hapticFeedback.performLiquidHaptic(LiquidHapticCue.Threshold)
                                }
                                animateTo(nextState)
                            },
                        )
                        .then(
                            if (trayState != LiquidSwipeTrayState.Closed) {
                                Modifier.clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = { animateTo(LiquidSwipeTrayState.Closed) },
                                )
                            } else {
                                Modifier
                            }
                        )
                        .liquidGlass(
                            backdrop = effectiveBackdrop,
                            shape = shape,
                            role = LiquidGlassRole.Surface,
                            legibility = LiquidGlassLegibility.Frosted,
                        )
            ) {
                CompositionLocalProvider(
                    LocalLiquidGlassContentBackdrop provides effectiveBackdrop,
                    LocalLiquidGlassContainerMode provides LiquidGlassContainerMode.Shared,
                ) {
                    content()
                }
            }
        }
    }
}

@Composable
private fun SwipeActionPill(
    action: LiquidSwipeAction,
    width: Dp,
    revealProgress: Float,
    backdrop: Backdrop,
    defaultContainerColor: Color,
    onInvoke: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val interactiveHighlight = rememberLiquidControlHighlight()
    val containerColor =
        if (action.containerColor.isSpecified) action.containerColor else defaultContainerColor
    val contentColor =
        if (action.contentColor.isSpecified) {
            action.contentColor
        } else {
            LiquidGlassDefaults.contentColorFor(containerColor, colorScheme)
        }
    val pillShape = remember { RoundedRectangle(16.dp) }

    Column(
        modifier =
            Modifier.width(width)
                .fillMaxHeight()
                .graphicsLayer {
                    val scale = lerp(0.84f, 1f, revealProgress)
                    scaleX = scale
                    scaleY = scale
                }
                .liquidControlInteractive(
                    enabled = true,
                    interactiveHighlight = interactiveHighlight,
                    backdrop = backdrop,
                    shape = pillShape,
                    containerColor = containerColor.copy(alpha = 0.88f),
                    onClick = onInvoke,
                )
                .padding(horizontal = 6.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically),
    ) {
        Icon(
            imageVector = action.icon,
            contentDescription = action.label,
            tint = contentColor,
            modifier = Modifier.size(20.dp),
        )
        if (!action.label.isNullOrBlank()) {
            Text(
                text = action.label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
