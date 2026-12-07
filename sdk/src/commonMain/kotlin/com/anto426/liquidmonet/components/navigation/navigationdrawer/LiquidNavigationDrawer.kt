package com.anto426.liquidmonet.components.navigation.navigationdrawer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.anto426.liquidmonet.components.display.badge.LiquidBadge
import com.anto426.liquidmonet.components.internal.LiquidHapticCue
import com.anto426.liquidmonet.components.internal.performLiquidHaptic
import com.anto426.liquidmonet.glass.LiquidGlassBackdropPolicy
import com.anto426.liquidmonet.glass.LiquidGlassContainerMode
import com.anto426.liquidmonet.glass.LiquidGlassLegibility
import com.anto426.liquidmonet.glass.LiquidGlassRole
import com.anto426.liquidmonet.glass.LocalLiquidGlassContainerMode
import com.anto426.liquidmonet.glass.emptyLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.liquidGlass
import com.anto426.liquidmonet.glass.overlay.LocalLiquidGlassContentBackdrop
import com.anto426.liquidmonet.glass.resolveLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.runtime.LocalLiquidGlassPerformance
import com.anto426.liquidmonet.motion.LiquidMotion
import com.anto426.liquidmonet.motion.animateLiquidColorAsState
import com.anto426.liquidmonet.motion.animateLiquidFloat
import com.anto426.liquidmonet.motion.animateLiquidFloatAsState
import com.anto426.liquidmonet.motion.rememberLiquidPredictiveBackState
import com.anto426.liquidmonet.theme.LiquidGlassTheme
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.RoundedRectangle
import kotlinx.coroutines.launch

/** Presentation style for [LiquidNavigationDrawer]. */
enum class LiquidNavigationDrawerStyle {
    /** Floating overlay drawer with dim scrim, drag-to-close, and predictive back. */
    Modal,

    /** Side-by-side permanent drawer rail for tablet, foldable, and desktop layouts. */
    Permanent,
}

/** Open/closed state for modal [LiquidNavigationDrawer]. */
enum class LiquidDrawerValue {
    Closed,
    Open,
}

/** Optional data model for declarative drawer item lists. */
@Immutable
data class LiquidDrawerItem(
    val label: String,
    val icon: ImageVector? = null,
    val badge: String? = null,
    val section: String? = null,
)

/** Resolves whether a dragged modal drawer should settle open or closed. */
fun resolveLiquidDrawerSettle(
    openFraction: Float,
    velocityPx: Float,
    flingVelocityThresholdPx: Float = 700f,
): LiquidDrawerValue =
    when {
        velocityPx < -flingVelocityThresholdPx -> LiquidDrawerValue.Closed
        velocityPx > flingVelocityThresholdPx -> LiquidDrawerValue.Open
        openFraction >= 0.45f -> LiquidDrawerValue.Open
        else -> LiquidDrawerValue.Closed
    }

/** State holder controlling modal [LiquidNavigationDrawer]. */
@Stable
class LiquidDrawerState(
    initialValue: LiquidDrawerValue = LiquidDrawerValue.Closed,
) {
    var currentValue: LiquidDrawerValue by mutableStateOf(initialValue)
        private set

    val isOpen: Boolean
        get() = currentValue == LiquidDrawerValue.Open

    fun open() {
        currentValue = LiquidDrawerValue.Open
    }

    fun close() {
        currentValue = LiquidDrawerValue.Closed
    }

    fun toggle() {
        currentValue = if (isOpen) LiquidDrawerValue.Closed else LiquidDrawerValue.Open
    }
}

@Composable
fun rememberLiquidDrawerState(
    initialValue: LiquidDrawerValue = LiquidDrawerValue.Closed,
): LiquidDrawerState = remember(initialValue) { LiquidDrawerState(initialValue) }

/**
 * Unified refractive navigation drawer supporting both [LiquidNavigationDrawerStyle.Modal]
 * (overlay with drag-to-close, dim scrim, and predictive back) and
 * [LiquidNavigationDrawerStyle.Permanent] (side-by-side adaptive layout for tablets & desktop).
 */
@Composable
fun LiquidNavigationDrawer(
    drawerContent: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
    style: LiquidNavigationDrawerStyle = LiquidNavigationDrawerStyle.Modal,
    drawerState: LiquidDrawerState = rememberLiquidDrawerState(),
    drawerWidth: Dp = if (style == LiquidNavigationDrawerStyle.Modal) 304.dp else 272.dp,
    gesturesEnabled: Boolean = true,
    applyWindowInsets: Boolean = true,
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
    backdropPolicy: LiquidGlassBackdropPolicy = LiquidGlassBackdropPolicy.SceneFirst,
    content: @Composable () -> Unit,
) {
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop, policy = backdropPolicy)
    when (style) {
        LiquidNavigationDrawerStyle.Permanent -> {
            val shape = remember { RoundedRectangle(24.dp) }
            Row(
                modifier = modifier.fillMaxSize().clipToBounds(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CompositionLocalProvider(
                    LocalLiquidGlassContainerMode provides LiquidGlassContainerMode.Layered,
                ) {
                    Column(
                        modifier =
                            Modifier.fillMaxHeight()
                                .width(drawerWidth)
                                .then(if (applyWindowInsets) Modifier.safeDrawingPadding() else Modifier)
                                .liquidGlass(
                                    backdrop = effectiveBackdrop,
                                    shape = shape,
                                    role = LiquidGlassRole.Navigation,
                                    backdropPolicy = backdropPolicy,
                                )
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 10.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        CompositionLocalProvider(
                            LocalLiquidGlassContentBackdrop provides effectiveBackdrop,
                            LocalLiquidGlassContainerMode provides LiquidGlassContainerMode.Shared,
                        ) {
                            drawerContent()
                        }
                    }
                }
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    content()
                }
            }
        }
        LiquidNavigationDrawerStyle.Modal -> {
            val performance = LocalLiquidGlassPerformance.current
            val glassColors = LiquidGlassTheme.colors
            val density = LocalDensity.current
            val coroutineScope = rememberCoroutineScope()
            val drawerWidthPx = with(density) { drawerWidth.toPx() }.coerceAtLeast(1f)
            val flingThresholdPx = with(density) { 420.dp.toPx() }
            val shape = remember { RoundedRectangle(28.dp) }

            val predictiveBack =
                rememberLiquidPredictiveBackState(
                    onPredictiveBack = { drawerState.close() },
                    enabled = drawerState.isOpen,
                )

            var dragDeltaPx by remember { mutableFloatStateOf(0f) }
            val targetFraction = if (drawerState.isOpen) 1f else 0f
            val animatedFraction by
                animateLiquidFloatAsState(
                    targetValue = targetFraction,
                    animationSpec =
                        LiquidMotion.spring(
                            performance = performance,
                            dampingRatio = LiquidMotion.SpatialDampingRatio,
                            stiffness = LiquidMotion.SpatialStiffness,
                        ),
                    label = "modalDrawerFraction",
                )

            val effectiveOpenFraction =
                (animatedFraction + (dragDeltaPx / drawerWidthPx) - predictiveBack.progress * 0.45f)
                    .coerceIn(0f, 1f)

            Box(modifier = modifier.fillMaxSize().clipToBounds()) {
                content()

                if (effectiveOpenFraction > 0.005f) {
                    Box(
                        modifier =
                            Modifier.fillMaxSize()
                                .background(
                                    glassColors.scrim.copy(
                                        alpha = glassColors.scrim.alpha * effectiveOpenFraction
                                    )
                                )
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = { drawerState.close() },
                                ),
                    )

                    CompositionLocalProvider(
                        LocalLiquidGlassContainerMode provides LiquidGlassContainerMode.Layered,
                    ) {
                        Box(
                            modifier =
                                Modifier.fillMaxHeight()
                                    .width(drawerWidth)
                                    .graphicsLayer {
                                        translationX =
                                            -(1f - effectiveOpenFraction) * (drawerWidthPx + 24.dp.toPx())
                                    }
                                    .then(if (applyWindowInsets) Modifier.safeDrawingPadding() else Modifier)
                                    .padding(start = 10.dp, top = 10.dp, bottom = 10.dp)
                                    .draggable(
                                        orientation = Orientation.Horizontal,
                                        enabled = gesturesEnabled,
                                        state =
                                            rememberDraggableState { delta ->
                                                val next = dragDeltaPx + delta
                                                dragDeltaPx = next.coerceIn(-drawerWidthPx, 0f)
                                            },
                                        onDragStopped = { velocity ->
                                            val nextValue =
                                                resolveLiquidDrawerSettle(
                                                    openFraction = effectiveOpenFraction,
                                                    velocityPx = velocity,
                                                    flingVelocityThresholdPx = flingThresholdPx,
                                                )
                                            if (nextValue == LiquidDrawerValue.Closed) {
                                                drawerState.close()
                                            } else {
                                                drawerState.open()
                                            }
                                            coroutineScope.launch {
                                                animateLiquidFloat(
                                                    initialValue = dragDeltaPx,
                                                    targetValue = 0f,
                                                    animationSpec = LiquidMotion.spring(performance),
                                                ) { value, _ ->
                                                    dragDeltaPx = value
                                                }
                                            }
                                        },
                                    )
                                    .liquidGlass(
                                        backdrop = effectiveBackdrop,
                                        shape = shape,
                                        role = LiquidGlassRole.Sheet,
                                        backdropPolicy = backdropPolicy,
                                        legibility = LiquidGlassLegibility.Frosted,
                                    )
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = {},
                                    ),
                        ) {
                            CompositionLocalProvider(
                                LocalLiquidGlassContentBackdrop provides effectiveBackdrop,
                                LocalLiquidGlassContainerMode provides LiquidGlassContainerMode.Shared,
                            ) {
                                Column(
                                    modifier =
                                        Modifier.fillMaxSize()
                                            .verticalScroll(rememberScrollState())
                                            .padding(horizontal = 12.dp, vertical = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    content = drawerContent,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Section header label inside [LiquidNavigationDrawer]. */
@Composable
fun LiquidDrawerSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

/** Standard selectable navigation item row for [LiquidNavigationDrawer]. */
@Composable
fun LiquidDrawerItemRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    badge: String? = null,
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
) {
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop)
    val performance = LocalLiquidGlassPerformance.current
    val colorScheme = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    val shape = remember { RoundedRectangle(16.dp) }

    val tint by
        animateLiquidColorAsState(
            targetValue = if (selected) colorScheme.primary else colorScheme.onSurfaceVariant,
            animationSpec = LiquidMotion.tween(performance, LiquidMotion.FastDurationMillis),
            label = "drawerRowTint",
        )
    val containerColor by
        animateLiquidColorAsState(
            targetValue = if (selected) colorScheme.primary.copy(alpha = 0.16f) else Color.Transparent,
            animationSpec = LiquidMotion.tween(performance, LiquidMotion.FastDurationMillis),
            label = "drawerRowContainer",
        )

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(shape)
                .then(
                    if (selected) {
                        Modifier.liquidGlass(
                            backdrop = effectiveBackdrop,
                            shape = shape,
                            role = LiquidGlassRole.Control,
                            containerColor = containerColor,
                        )
                    } else {
                        Modifier.background(containerColor)
                    }
                )
                .semantics { this.selected = selected }
                .clickable(
                    role = Role.Tab,
                    onClick = {
                        haptic.performLiquidHaptic(LiquidHapticCue.Selection)
                        onClick()
                    },
                )
                .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(20.dp),
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) colorScheme.onSurface else colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (!badge.isNullOrBlank()) {
            LiquidBadge(
                text = badge,
                containerColor =
                    if (selected) colorScheme.primary else colorScheme.surfaceContainerHighest,
                contentColor =
                    if (selected) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
            )
        }
    }
}
