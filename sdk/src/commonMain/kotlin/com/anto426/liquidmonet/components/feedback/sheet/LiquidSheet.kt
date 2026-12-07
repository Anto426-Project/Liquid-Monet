package com.anto426.liquidmonet.components.feedback.sheet

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anto426.liquidmonet.components.cards.card.LiquidCard
import com.anto426.liquidmonet.components.display.divider.LiquidDivider
import com.anto426.liquidmonet.components.display.iconcontainer.liquidIconContainer
import com.anto426.liquidmonet.components.feedback.sheet.motion.LiquidSheetMotion
import com.anto426.liquidmonet.components.interaction.liquidClickable
import com.anto426.liquidmonet.components.internal.LiquidHapticCue
import com.anto426.liquidmonet.components.internal.performLiquidHaptic
import com.anto426.liquidmonet.glass.LiquidGlassAppearance
import com.anto426.liquidmonet.glass.LiquidGlassBackdropPolicy
import com.anto426.liquidmonet.glass.LiquidGlassContainerMode
import com.anto426.liquidmonet.glass.LiquidGlassLegibility
import com.anto426.liquidmonet.glass.LiquidGlassRole
import com.anto426.liquidmonet.glass.LocalLiquidGlassContainerMode
import com.anto426.liquidmonet.glass.LocalLiquidGlassLegibility
import com.anto426.liquidmonet.glass.emptyLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.liquidGlass
import com.anto426.liquidmonet.glass.overlay.LocalLiquidGlassContentBackdrop
import com.anto426.liquidmonet.glass.overlay.LocalLiquidGlassModalOverlayState
import com.anto426.liquidmonet.glass.resolveLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.runtime.LocalLiquidGlassPerformance
import com.anto426.liquidmonet.motion.animateLiquidDpAsState
import com.anto426.liquidmonet.motion.animateLiquidFloat
import com.anto426.liquidmonet.motion.rememberLiquidPredictiveBackState
import com.anto426.liquidmonet.theme.LiquidGlassDefaults
import com.anto426.liquidmonet.theme.LiquidGlassTheme
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.Capsule
import com.kyant.shapes.RoundedRectangle
import kotlin.math.abs
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Target height detents supported by [LiquidSheet] and [LiquidPersistentSheet].
 */
@Immutable
sealed interface LiquidSheetDetent {
    /** Sizes the sheet to wrap its content naturally. */
    data object Fit : LiquidSheetDetent

    /** Occupies roughly half of the available viewport height. */
    data object Half : LiquidSheetDetent

    /** Occupies almost the full viewport height (90%). */
    data object Expanded : LiquidSheetDetent

    /** Occupies an explicit fraction of the viewport height, clamped to `0.15f..0.95f`. */
    data class Fraction(val fraction: Float) : LiquidSheetDetent {
        val coercedFraction: Float
            get() = fraction.coerceIn(0.15f, 0.95f)
    }
}

/** Returns the viewport height fraction for a detent, or `null` for [LiquidSheetDetent.Fit]. */
fun LiquidSheetDetent.heightFraction(): Float? =
    when (this) {
        LiquidSheetDetent.Fit -> null
        LiquidSheetDetent.Half -> 0.50f
        LiquidSheetDetent.Expanded -> 0.90f
        is LiquidSheetDetent.Fraction -> coercedFraction
    }

/** Resolution produced when releasing a vertical drag gesture on a multi-detent sheet. */
sealed interface LiquidSheetDragResolution {
    data object Dismiss : LiquidSheetDragResolution

    data class SnapTo(val detent: LiquidSheetDetent) : LiquidSheetDragResolution
}

/**
 * Pure physics decision helper for resolving multi-detent sheet drags and flings.
 */
fun resolveLiquidSheetDetent(
    detents: List<LiquidSheetDetent>,
    currentDetent: LiquidSheetDetent,
    dragOffsetPx: Float,
    velocityPx: Float,
    availableHeightPx: Float,
    dismissDistancePx: Float,
    dismissVelocityPx: Float,
    allowDismiss: Boolean = true,
): LiquidSheetDragResolution {
    val fractionalDetents =
        detents
            .mapNotNull { detent -> detent.heightFraction()?.let { detent to it } }
            .sortedBy { it.second }

    if (fractionalDetents.size <= 1) {
        return if (
            allowDismiss && (dragOffsetPx > dismissDistancePx || velocityPx > dismissVelocityPx)
        ) {
            LiquidSheetDragResolution.Dismiss
        } else {
            LiquidSheetDragResolution.SnapTo(currentDetent)
        }
    }

    val currentIndex =
        fractionalDetents.indexOfFirst { it.first == currentDetent }.coerceAtLeast(0)
    val safeHeight = availableHeightPx.coerceAtLeast(1f)
    val currentFraction = fractionalDetents[currentIndex].second
    val projectedFraction = currentFraction - (dragOffsetPx / safeHeight)
    val lowestFraction = fractionalDetents.first().second

    // Fast downward fling from lowest detent dismisses; from higher detents steps down one detent.
    if (velocityPx > dismissVelocityPx) {
        return if (currentIndex == 0 && allowDismiss) {
            LiquidSheetDragResolution.Dismiss
        } else {
            LiquidSheetDragResolution.SnapTo(
                fractionalDetents[(currentIndex - 1).coerceAtLeast(0)].first
            )
        }
    }

    // Fast upward fling steps up one detent.
    if (velocityPx < -dismissVelocityPx) {
        return LiquidSheetDragResolution.SnapTo(
            fractionalDetents[(currentIndex + 1).coerceAtMost(fractionalDetents.lastIndex)].first
        )
    }

    // Slow drag significantly below the lowest detent dismisses if dismiss is allowed.
    if (
        allowDismiss &&
            currentIndex == 0 &&
            (dragOffsetPx > dismissDistancePx ||
                projectedFraction < lowestFraction - (dismissDistancePx / safeHeight))
    ) {
        return LiquidSheetDragResolution.Dismiss
    }

    val nearest = fractionalDetents.minBy { (_, fraction) -> abs(fraction - projectedFraction) }
    return LiquidSheetDragResolution.SnapTo(nearest.first)
}

/**
 * State holder for multi-detent [LiquidSheet] and [LiquidPersistentSheet] instances.
 */
@Stable
class LiquidSheetState(
    initialDetent: LiquidSheetDetent = LiquidSheetDetent.Fit,
    detents: List<LiquidSheetDetent> = listOf(initialDetent),
) {
    val detents: List<LiquidSheetDetent> =
        detents.ifEmpty { listOf(initialDetent) }.distinct()

    var currentDetent: LiquidSheetDetent by mutableStateOf(
        if (initialDetent in this.detents) initialDetent else this.detents.first()
    )
        private set

    fun snapTo(detent: LiquidSheetDetent) {
        if (detent in detents) {
            currentDetent = detent
        }
    }

    fun expand() {
        val highest =
            detents.maxByOrNull { it.heightFraction() ?: 0f } ?: return
        currentDetent = highest
    }

    fun collapse() {
        val lowest =
            detents.minByOrNull { it.heightFraction() ?: 0f } ?: return
        currentDetent = lowest
    }
}

@Composable
fun rememberLiquidSheetState(
    initialDetent: LiquidSheetDetent = LiquidSheetDetent.Half,
    detents: List<LiquidSheetDetent> = listOf(LiquidSheetDetent.Half, LiquidSheetDetent.Expanded),
): LiquidSheetState =
    remember(initialDetent, detents) {
        LiquidSheetState(initialDetent = initialDetent, detents = detents)
    }

/** Presentation mode for unified [LiquidSheet]. */
enum class LiquidSheetMode {
    /** Floating modal bottom sheet with backdrop scrim and dismiss gesture. */
    Modal,

    /** Non-modal persistent bottom sheet anchored without blocking background interaction. */
    Persistent,
}

/** Visual emphasis tone for declarative actions inside action-list [LiquidSheet]. */
enum class LiquidSheetActionTone {
    Default,
    Primary,
    Destructive,
}

/** Declarative action row item rendered by action-list [LiquidSheet]. */
@Immutable
data class LiquidSheetAction(
    val label: String,
    val icon: ImageVector? = null,
    val tone: LiquidSheetActionTone = LiquidSheetActionTone.Default,
    val enabled: Boolean = true,
    val onClick: () -> Unit,
)

/**
 * Unified refractive bottom sheet supporting both [LiquidSheetMode.Modal] (floating scrim modal)
 * and [LiquidSheetMode.Persistent] (non-modal anchored detent sheet).
 */
@Composable
fun LiquidSheet(
    onDismissRequest: () -> Unit = {},
    modifier: Modifier = Modifier,
    mode: LiquidSheetMode = LiquidSheetMode.Modal,
    title: String? = null,
    subtitle: String? = null,
    peekHeight: Dp = 112.dp,
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
    backdropPolicy: LiquidGlassBackdropPolicy = LiquidGlassBackdropPolicy.SceneFirst,
    legibility: LiquidGlassLegibility = LocalLiquidGlassLegibility.current,
    containerColor: Color? = null,
    appearance: LiquidGlassAppearance = LiquidGlassAppearance.Default,
    sheetState: LiquidSheetState? = null,
    content: @Composable () -> Unit,
) {
    if (mode == LiquidSheetMode.Persistent) {
        val resolvedState =
            sheetState
                ?: rememberLiquidSheetState(
                    initialDetent = LiquidSheetDetent.Fraction(0.24f),
                    detents =
                        listOf(
                            LiquidSheetDetent.Fraction(0.24f),
                            LiquidSheetDetent.Half,
                            LiquidSheetDetent.Expanded,
                        ),
                )
        LiquidPersistentSheetImpl(
            modifier = modifier,
            sheetState = resolvedState,
            title = title,
            subtitle = subtitle,
            peekHeight = peekHeight,
            backdrop = backdrop,
            backdropPolicy = backdropPolicy,
            legibility = legibility,
            containerColor = containerColor,
            appearance = appearance,
            content = content,
        )
        return
    }

    val modalOverlayState = LocalLiquidGlassModalOverlayState.current
    val hostedContent: @Composable () -> Unit = {
        CompositionLocalProvider(LocalLiquidGlassLegibility provides legibility) {
            LiquidSheetLayer(
                onDismissRequest = onDismissRequest,
                modifier = modifier,
                title = title,
                subtitle = subtitle,
                backdrop = backdrop,
                backdropPolicy = backdropPolicy,
                legibility = legibility,
                containerColor = containerColor,
                appearance = appearance,
                sheetState = sheetState,
                content = content,
            )
        }
    }

    if (modalOverlayState == null) {
        hostedContent()
        return
    }

    val overlayKey = remember { Any() }
    val latestHostedContent by rememberUpdatedState(hostedContent)
    DisposableEffect(modalOverlayState, overlayKey) {
        modalOverlayState.show(overlayKey) { latestHostedContent() }
        onDispose { modalOverlayState.remove(overlayKey) }
    }
}

/**
 * Unified [LiquidSheet] overload rendering an iOS-inspired grouped refractive action sheet with a
 * detached Cancel pill and predictive back dismissal.
 */
@Composable
fun LiquidSheet(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    actions: List<LiquidSheetAction>,
    modifier: Modifier = Modifier,
    title: String? = null,
    message: String? = null,
    cancelLabel: String = "Cancel",
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
    backdropPolicy: LiquidGlassBackdropPolicy = LiquidGlassBackdropPolicy.SceneFirst,
) {
    if (!visible) return
    val modalOverlayState = LocalLiquidGlassModalOverlayState.current
    val hostedContent: @Composable () -> Unit = {
        LiquidActionSheetLayer(
            onDismissRequest = onDismissRequest,
            actions = actions,
            modifier = modifier,
            title = title,
            message = message,
            cancelLabel = cancelLabel,
            backdrop = backdrop,
            backdropPolicy = backdropPolicy,
        )
    }

    if (modalOverlayState == null) {
        hostedContent()
        return
    }

    val overlayKey = remember { Any() }
    val latestHosted by rememberUpdatedState(hostedContent)
    DisposableEffect(modalOverlayState, overlayKey) {
        modalOverlayState.show(overlayKey) { latestHosted() }
        onDispose { modalOverlayState.remove(overlayKey) }
    }
}

@Composable
private fun LiquidActionSheetLayer(
    onDismissRequest: () -> Unit,
    actions: List<LiquidSheetAction>,
    modifier: Modifier,
    title: String?,
    message: String?,
    cancelLabel: String,
    backdrop: Backdrop,
    backdropPolicy: LiquidGlassBackdropPolicy,
) {
    val performance = LocalLiquidGlassPerformance.current
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop, policy = backdropPolicy)
    val colorScheme = MaterialTheme.colorScheme
    val glassColors = LiquidGlassTheme.colors
    val isLight = colorScheme.surface.luminance() > 0.5f
    val haptic = LocalHapticFeedback.current
    val groupShape = remember { RoundedRectangle(28.dp) }
    val cancelShape = remember { RoundedRectangle(24.dp) }
    val glassRim =
        BorderStroke(
            width = 1.dp,
            color = Color.White.copy(alpha = if (isLight) 0.55f else 0.18f),
        )

    val visibilityState = remember { MutableTransitionState(false).apply { targetState = true } }
    var isDismissing by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    val animateDismiss: () -> Unit = dismiss@{
        if (isDismissing) return@dismiss
        isDismissing = true
        visibilityState.targetState = false
        coroutineScope.launch {
            snapshotFlow { visibilityState.isIdle && !visibilityState.currentState }.first { it }
            onDismissRequest()
        }
    }

    val predictiveBack =
        rememberLiquidPredictiveBackState(
            onPredictiveBack = animateDismiss,
            enabled = visibilityState.targetState,
        )

    AnimatedVisibility(
        visibleState = visibilityState,
        enter = remember(performance) { LiquidSheetMotion.enter(performance) },
        exit = remember(performance) { LiquidSheetMotion.exit(performance) },
    ) {
        Box(
            modifier =
                Modifier.fillMaxSize()
                    .background(
                        glassColors.scrim.copy(
                            alpha = glassColors.scrim.alpha * (1f - predictiveBack.progress * 0.3f)
                        )
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = animateDismiss,
                    ),
            contentAlignment = Alignment.BottomCenter,
        ) {
            CompositionLocalProvider(
                LocalLiquidGlassContainerMode provides LiquidGlassContainerMode.Layered,
            ) {
                Column(
                    modifier =
                        modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .graphicsLayer {
                                val p = predictiveBack.progress
                                translationY = p * 96.dp.toPx()
                                transformOrigin = TransformOrigin(0.5f, 1f)
                                scaleX = 1f - p * 0.06f
                                scaleY = 1f - p * 0.06f
                                alpha = 1f - p * 0.25f
                            }
                            .animateEnterExit(
                                enter = remember(performance) { LiquidSheetMotion.surfaceEnter(performance) },
                                exit = remember(performance) { LiquidSheetMotion.surfaceExit(performance) },
                            ),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    LiquidCard(
                        modifier = Modifier.fillMaxWidth(),
                        backdrop = effectiveBackdrop,
                        backdropPolicy = backdropPolicy,
                        legibility = LiquidGlassLegibility.Frosted,
                        shape = groupShape,
                        border = glassRim,
                        contentPadding = PaddingValues(0.dp),
                    ) {
                        Column(
                            modifier =
                                Modifier.fillMaxWidth().clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = {},
                                ),
                        ) {
                            if (!title.isNullOrBlank() || !message.isNullOrBlank()) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    if (!title.isNullOrBlank()) {
                                        Text(
                                            text = title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = colorScheme.onSurface,
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                    if (!message.isNullOrBlank()) {
                                        Text(
                                            text = message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                }
                                LiquidDivider()
                            }

                            actions.forEachIndexed { index, item ->
                                val tint =
                                    when {
                                        !item.enabled -> glassColors.disabledContent
                                        item.tone == LiquidSheetActionTone.Destructive -> glassColors.error
                                        item.tone == LiquidSheetActionTone.Primary -> colorScheme.primary
                                        else -> colorScheme.onSurface
                                    }
                                Row(
                                    modifier =
                                        Modifier.fillMaxWidth()
                                            .heightIn(min = 56.dp)
                                            .liquidClickable(
                                                shape = androidx.compose.ui.graphics.RectangleShape,
                                                enabled = item.enabled,
                                                onClick = {
                                                    haptic.performLiquidHaptic(LiquidHapticCue.Action)
                                                    item.onClick()
                                                    animateDismiss()
                                                },
                                            )
                                            .padding(horizontal = 18.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    if (item.icon != null) {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = null,
                                            tint = tint,
                                            modifier =
                                                Modifier.liquidIconContainer(
                                                    containerSize = 34.dp,
                                                    iconSize = 18.dp,
                                                    containerColor = tint.copy(alpha = 0.13f),
                                                    shape = RoundedRectangle(11.dp),
                                                ),
                                        )
                                    }
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight =
                                            if (item.tone == LiquidSheetActionTone.Default) FontWeight.SemiBold
                                            else FontWeight.Bold,
                                        color = tint,
                                    )
                                }
                                if (index < actions.lastIndex) {
                                    LiquidDivider(modifier = Modifier.padding(horizontal = 16.dp))
                                }
                            }
                        }
                    }

                    LiquidCard(
                        modifier = Modifier.fillMaxWidth(),
                        backdrop = effectiveBackdrop,
                        backdropPolicy = backdropPolicy,
                        legibility = LiquidGlassLegibility.Frosted,
                        shape = cancelShape,
                        border = glassRim,
                        contentPadding = PaddingValues(vertical = 15.dp, horizontal = 20.dp),
                        contentAlignment = Alignment.Center,
                        onClick = {
                            haptic.performLiquidHaptic(LiquidHapticCue.Selection)
                            animateDismiss()
                        },
                    ) {
                        Text(
                            text = cancelLabel,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LiquidPersistentSheetImpl(
    modifier: Modifier,
    sheetState: LiquidSheetState,
    title: String?,
    subtitle: String?,
    peekHeight: Dp,
    backdrop: Backdrop,
    backdropPolicy: LiquidGlassBackdropPolicy,
    legibility: LiquidGlassLegibility,
    containerColor: Color?,
    appearance: LiquidGlassAppearance,
    content: @Composable () -> Unit,
) {
    val performance = LocalLiquidGlassPerformance.current
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop, policy = backdropPolicy)
    val colorScheme = MaterialTheme.colorScheme
    val contentColor = LiquidGlassDefaults.contentColorFor(containerColor, colorScheme)
    val shape = remember { RoundedRectangle(32.dp) }
    val density = LocalDensity.current
    val hapticFeedback = LocalHapticFeedback.current
    val dismissDistancePx = with(density) { 120.dp.toPx() }
    val dismissVelocityPx = with(density) { 800.dp.toPx() }
    val coroutineScope = rememberCoroutineScope()
    var dragOffsetY by remember { mutableFloatStateOf(0f) }

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth().clipToBounds(),
        contentAlignment = Alignment.BottomCenter,
    ) {
        val availableHeightDp = if (maxHeight.value.isFinite()) maxHeight else 640.dp
        val availableHeightPx = with(density) { availableHeightDp.toPx() }
        val fraction = sheetState.currentDetent.heightFraction()
        val targetHeightDp =
            if (fraction != null) {
                (availableHeightDp * fraction).coerceAtLeast(peekHeight)
            } else {
                peekHeight
            }
        val animatedHeight by
            animateLiquidDpAsState(
                targetValue = targetHeightDp,
                animationSpec = LiquidSheetMotion.returnSpring(performance),
                label = "persistentSheetHeight",
            )
        val liveHeightDp =
            (animatedHeight - with(density) { dragOffsetY.toDp() }).coerceIn(
                peekHeight.coerceAtMost(availableHeightDp),
                availableHeightDp,
            )

        CompositionLocalProvider(
            LocalLiquidGlassContainerMode provides LiquidGlassContainerMode.Layered,
        ) {
        Column(
            modifier =
                Modifier.fillMaxWidth()
                    .height(liveHeightDp)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .draggable(
                        orientation = Orientation.Vertical,
                        state =
                            rememberDraggableState { delta ->
                                dragOffsetY += delta
                            },
                        onDragStopped = { velocity ->
                            val resolution =
                                resolveLiquidSheetDetent(
                                    detents = sheetState.detents,
                                    currentDetent = sheetState.currentDetent,
                                    dragOffsetPx = dragOffsetY,
                                    velocityPx = velocity,
                                    availableHeightPx = availableHeightPx,
                                    dismissDistancePx = dismissDistancePx,
                                    dismissVelocityPx = dismissVelocityPx,
                                    allowDismiss = false,
                                )
                            if (resolution is LiquidSheetDragResolution.SnapTo) {
                                if (resolution.detent != sheetState.currentDetent) {
                                    hapticFeedback.performLiquidHaptic(LiquidHapticCue.Threshold)
                                    sheetState.snapTo(resolution.detent)
                                }
                            }
                            coroutineScope.launch {
                                animateLiquidFloat(
                                    initialValue = dragOffsetY,
                                    targetValue = 0f,
                                    animationSpec = LiquidSheetMotion.returnSpring(performance),
                                ) { value, _ ->
                                    dragOffsetY = value
                                }
                            }
                        },
                    )
                    .liquidGlass(
                        backdrop = effectiveBackdrop,
                        shape = shape,
                        role = LiquidGlassRole.Sheet,
                        containerColor = containerColor,
                        backdropPolicy = backdropPolicy,
                        legibility = LiquidGlassLegibility.Frosted,
                        appearance = appearance,
                    )
                    .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            CompositionLocalProvider(
                LocalLiquidGlassContentBackdrop provides effectiveBackdrop,
                LocalContentColor provides contentColor,
                LocalLiquidGlassContainerMode provides LiquidGlassContainerMode.Shared,
            ) {
                Box(
                    modifier =
                        Modifier.align(Alignment.CenterHorizontally)
                            .padding(bottom = 10.dp)
                            .width(40.dp)
                            .height(5.dp)
                            .liquidGlass(
                                backdrop = effectiveBackdrop,
                                shape = Capsule(),
                                role = LiquidGlassRole.Control,
                                containerColor = contentColor.copy(alpha = 0.22f),
                            )
                )
                if (!title.isNullOrBlank()) {
                    BasicText(
                        text = title,
                        style =
                            TextStyle(
                                color = contentColor,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                    )
                }
                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    BasicText(
                        text = subtitle,
                        style =
                            TextStyle(
                                color = contentColor.copy(alpha = 0.78f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                            ),
                    )
                }
                if (!title.isNullOrBlank() || !subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                }
                content()
            }
        }
        }
    }
}

@Composable
private fun LiquidSheetLayer(
    onDismissRequest: () -> Unit,
    modifier: Modifier,
    title: String?,
    subtitle: String?,
    backdrop: Backdrop,
    backdropPolicy: LiquidGlassBackdropPolicy,
    legibility: LiquidGlassLegibility,
    containerColor: Color? = null,
    appearance: LiquidGlassAppearance = LiquidGlassAppearance.Default,
    sheetState: LiquidSheetState? = null,
    content: @Composable () -> Unit,
) {
    val performance = LocalLiquidGlassPerformance.current
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop, policy = backdropPolicy)
    val colorScheme = MaterialTheme.colorScheme
    val glassColors = LiquidGlassTheme.colors
    val contentColor = LiquidGlassDefaults.contentColorFor(containerColor, colorScheme)
    val dimColor = glassColors.scrim
    val shape = remember { RoundedRectangle(32.dp) }
    val density = LocalDensity.current
    val hapticFeedback = LocalHapticFeedback.current
    val dismissDistancePx = with(density) { 120.dp.toPx() }
    val dismissVelocityPx = with(density) { 800.dp.toPx() }
    val upwardResistanceLimitPx = with(density) { 24.dp.toPx() }

    val visibilityState = remember {
        MutableTransitionState(false).apply { targetState = true }
    }
    var isDismissing by remember { mutableStateOf(false) }
    var dismissThresholdReached by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()
    val animateDismiss: () -> Unit = dismiss@{
        if (isDismissing) return@dismiss
        isDismissing = true
        visibilityState.targetState = false
        coroutineScope.launch {
            snapshotFlow { visibilityState.isIdle && !visibilityState.currentState }.first { it }
            onDismissRequest()
        }
    }

    val predictiveBack =
        rememberLiquidPredictiveBackState(
            onPredictiveBack = animateDismiss,
            enabled = visibilityState.targetState,
        )
    val predictiveBackProgress = predictiveBack.progress
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    val predictiveScale = 1f - predictiveBackProgress * 0.08f

    AnimatedVisibility(
        visibleState = visibilityState,
        enter = remember(performance) { LiquidSheetMotion.enter(performance) },
        exit = remember(performance) { LiquidSheetMotion.exit(performance) },
    ) {
        BoxWithConstraints(
            modifier =
                Modifier.fillMaxSize()
                    .background(
                        dimColor.copy(alpha = dimColor.alpha * (1f - predictiveBackProgress * 0.3f))
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = animateDismiss,
                    ),
            contentAlignment = Alignment.BottomCenter,
        ) {
            val availableHeightDp = if (maxHeight.value.isFinite()) maxHeight else 720.dp
            val availableHeightPx = with(density) { availableHeightDp.toPx() }
            val activeFraction = sheetState?.currentDetent?.heightFraction()
            val hasMultiDetents = (sheetState?.detents?.size ?: 0) > 1
            val detentHeightDp: Dp? =
                activeFraction?.let { fraction ->
                    val target = (availableHeightDp * fraction).coerceAtLeast(180.dp)
                    val animated by
                        animateLiquidDpAsState(
                            targetValue = target,
                            animationSpec = LiquidSheetMotion.returnSpring(performance),
                            label = "modalSheetDetentHeight",
                        )
                    animated
                }

            Box(
                modifier =
                    Modifier.graphicsLayer {
                            val predictiveOffset = predictiveBackProgress * 120.dp.toPx()
                            val dragProgress =
                                (dragOffsetY / dismissDistancePx).coerceIn(-0.20f, 1.20f)
                            val deformation = abs(dragProgress)
                            translationY = dragOffsetY + predictiveOffset
                            transformOrigin = TransformOrigin(0.5f, 1f)
                            scaleX = predictiveScale * (1f + deformation * 0.025f)
                            scaleY =
                                predictiveScale * (1f - dragProgress.coerceAtLeast(0f) * 0.018f)
                            alpha = 1f - predictiveBackProgress * 0.25f
                        }
                        .animateEnterExit(
                            enter =
                                remember(performance) {
                                    LiquidSheetMotion.surfaceEnter(performance)
                                },
                            exit =
                                remember(performance) {
                                    LiquidSheetMotion.surfaceExit(performance)
                                },
                        )
            ) {
                Column(
                    modifier =
                        modifier
                            .fillMaxWidth()
                            .then(
                                if (detentHeightDp != null) {
                                    Modifier.heightIn(min = detentHeightDp, max = availableHeightDp * 0.94f)
                                } else {
                                    Modifier
                                }
                            )
                            .navigationBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .draggable(
                                orientation = Orientation.Vertical,
                                state =
                                    rememberDraggableState { delta ->
                                        val rawOffset = dragOffsetY + delta
                                        val canExpandUp =
                                            hasMultiDetents &&
                                                sheetState != null &&
                                                (sheetState.currentDetent.heightFraction() ?: 1f) <
                                                    (sheetState.detents.maxOfOrNull {
                                                        it.heightFraction() ?: 0f
                                                    } ?: 0f)
                                        val resistedOffset =
                                            when {
                                                rawOffset < 0f && canExpandUp ->
                                                    rawOffset.coerceAtLeast(-availableHeightPx * 0.45f)
                                                rawOffset < 0f ->
                                                    (rawOffset * 0.12f).coerceAtLeast(
                                                        -upwardResistanceLimitPx
                                                    )
                                                rawOffset > dismissDistancePx ->
                                                    dismissDistancePx +
                                                        (rawOffset - dismissDistancePx) * 0.28f
                                                else -> rawOffset
                                            }
                                        val reached = resistedOffset >= dismissDistancePx
                                        if (reached && !dismissThresholdReached) {
                                            hapticFeedback.performLiquidHaptic(
                                                LiquidHapticCue.Threshold
                                            )
                                        }
                                        dismissThresholdReached = reached
                                        dragOffsetY = resistedOffset
                                    },
                                onDragStopped = { velocity ->
                                    if (sheetState != null && hasMultiDetents) {
                                        val resolution =
                                            resolveLiquidSheetDetent(
                                                detents = sheetState.detents,
                                                currentDetent = sheetState.currentDetent,
                                                dragOffsetPx = dragOffsetY,
                                                velocityPx = velocity,
                                                availableHeightPx = availableHeightPx,
                                                dismissDistancePx = dismissDistancePx,
                                                dismissVelocityPx = dismissVelocityPx,
                                                allowDismiss = true,
                                            )
                                        when (resolution) {
                                            LiquidSheetDragResolution.Dismiss -> animateDismiss()
                                            is LiquidSheetDragResolution.SnapTo -> {
                                                if (resolution.detent != sheetState.currentDetent) {
                                                    hapticFeedback.performLiquidHaptic(
                                                        LiquidHapticCue.Threshold
                                                    )
                                                    sheetState.snapTo(resolution.detent)
                                                }
                                                dismissThresholdReached = false
                                                coroutineScope.launch {
                                                    animateLiquidFloat(
                                                        initialValue = dragOffsetY,
                                                        targetValue = 0f,
                                                        animationSpec =
                                                            LiquidSheetMotion.returnSpring(
                                                                performance
                                                            ),
                                                    ) { value, _ ->
                                                        dragOffsetY = value
                                                    }
                                                }
                                            }
                                        }
                                    } else if (
                                        dragOffsetY > dismissDistancePx ||
                                            velocity > dismissVelocityPx
                                    ) {
                                        animateDismiss()
                                    } else {
                                        dismissThresholdReached = false
                                        coroutineScope.launch {
                                            animateLiquidFloat(
                                                initialValue = dragOffsetY,
                                                targetValue = 0f,
                                                animationSpec =
                                                    LiquidSheetMotion.returnSpring(performance),
                                            ) { value, _ ->
                                                dragOffsetY = value
                                            }
                                        }
                                    }
                                },
                            )
                            .liquidGlass(
                                backdrop = effectiveBackdrop,
                                shape = shape,
                                role = LiquidGlassRole.Sheet,
                                containerColor = containerColor,
                                backdropPolicy = backdropPolicy,
                                legibility = legibility,
                                appearance = appearance,
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {},
                            )
                            .padding(horizontal = 24.dp, vertical = 16.dp)
                ) {
                    CompositionLocalProvider(
                        LocalLiquidGlassContentBackdrop provides effectiveBackdrop,
                        LocalContentColor provides contentColor,
                        LocalLiquidGlassContainerMode provides LiquidGlassContainerMode.Shared,
                    ) {
                        Box(
                            modifier =
                                Modifier.align(Alignment.CenterHorizontally)
                                    .padding(bottom = 12.dp)
                                    .width(40.dp)
                                    .height(5.dp)
                                    .liquidGlass(
                                        backdrop = effectiveBackdrop,
                                        shape = Capsule(),
                                        role = LiquidGlassRole.Control,
                                        containerColor = contentColor.copy(alpha = 0.16f),
                                    )
                        )

                        if (!title.isNullOrBlank()) {
                            BasicText(
                                text = title,
                                style =
                                    TextStyle(
                                        color = contentColor,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                            )
                        }
                        if (!subtitle.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            BasicText(
                                text = subtitle,
                                style =
                                    TextStyle(
                                        color = contentColor.copy(alpha = 0.78f),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                    ),
                            )
                        }
                        if (!title.isNullOrBlank() || !subtitle.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        content()
                    }
                }
            }
        }
    }
}
