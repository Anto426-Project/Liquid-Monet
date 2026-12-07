package com.anto426.liquidmonet.components.navigation.floatingtoolbar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anto426.liquidmonet.components.interaction.liquidClickable
import com.anto426.liquidmonet.components.internal.LiquidHapticCue
import com.anto426.liquidmonet.components.internal.performLiquidHaptic
import com.anto426.liquidmonet.components.navigation.floatingtoolbar.motion.LiquidFloatingToolbarMotion
import com.anto426.liquidmonet.glass.LiquidGlassBackdropPolicy
import com.anto426.liquidmonet.glass.LiquidGlassContainerMode
import com.anto426.liquidmonet.glass.LiquidGlassLegibility
import com.anto426.liquidmonet.glass.LiquidGlassRole
import com.anto426.liquidmonet.glass.LocalLiquidGlassContainerMode
import com.anto426.liquidmonet.glass.LocalLiquidGlassLegibility
import com.anto426.liquidmonet.glass.emptyLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.liquidGlass
import com.anto426.liquidmonet.glass.overlay.LocalLiquidGlassContentBackdrop
import com.anto426.liquidmonet.glass.resolveLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.runtime.LocalLiquidGlassPerformance
import com.anto426.liquidmonet.glass.runtime.asBalancedFrostedIfEssential
import com.anto426.liquidmonet.theme.LiquidGlassTheme
import com.anto426.liquidmonet.theme.monet.blend
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.Capsule
import kotlin.math.abs
import kotlinx.coroutines.launch

/** One action button hosted inside a [LiquidFloatingToolbar]. */
@Immutable
data class LiquidToolbarAction(
    val icon: ImageVector,
    val contentDescription: String,
    val onClick: () -> Unit,
    val label: String? = null,
    val selected: Boolean = false,
    val enabled: Boolean = true,
    val badge: String? = null,
    val destructive: Boolean = false,
)

/** Axis along which [LiquidFloatingToolbar] lays out its actions and optional companion FAB. */
enum class LiquidFloatingToolbarOrientation {
    Horizontal,
    Vertical,
}

/** Visual tone of a [LiquidFloatingToolbar]. */
enum class LiquidFloatingToolbarStyle {
    /** Neutral crystal liquid glass surface. */
    Standard,

    /** Monet-accented vibrant liquid glass surface. */
    Vibrant,
}

/** Pure formatting helpers for [LiquidFloatingToolbar]. */
internal object LiquidFloatingToolbarMath {
    fun compactBadge(raw: String?): String? {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isEmpty()) return null
        val numeric = trimmed.toIntOrNull()
        if (numeric != null && numeric > 999) return "999+"
        return if (trimmed.length > 4) "${trimmed.take(3)}…" else trimmed
    }
}

/**
 * LiquidFloatingToolbar - Floating refractive liquid glass action capsule (Horizontal or Vertical)
 * with a fluid gliding Monet jewel selection droplet, specular crystal bevels, and optional
 * companion [floatingAction] slot.
 */
@Composable
fun LiquidFloatingToolbar(
    actions: List<LiquidToolbarAction>,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    orientation: LiquidFloatingToolbarOrientation = LiquidFloatingToolbarOrientation.Horizontal,
    style: LiquidFloatingToolbarStyle = LiquidFloatingToolbarStyle.Standard,
    shape: Shape = Capsule(),
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
    backdropPolicy: LiquidGlassBackdropPolicy = LiquidGlassBackdropPolicy.SceneFirst,
    legibility: LiquidGlassLegibility = LocalLiquidGlassLegibility.current,
    floatingAction: (@Composable () -> Unit)? = null,
) {
    if (actions.isEmpty() && floatingAction == null) return

    val performance = LocalLiquidGlassPerformance.current
    val toolbarPerformance = remember(performance) { performance.asBalancedFrostedIfEssential() }
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop, policy = backdropPolicy)
    val colorScheme = MaterialTheme.colorScheme
    val glassColors = LiquidGlassTheme.colors
    val isLight = colorScheme.surface.luminance() > 0.5f

    val containerColor =
        when (style) {
            LiquidFloatingToolbarStyle.Standard -> null
            LiquidFloatingToolbarStyle.Vibrant ->
                colorScheme.primary.copy(alpha = if (isLight) 0.16f else 0.24f)
        }
    val outerRimBrush =
        remember(isLight, style, colorScheme.primary) {
            Brush.verticalGradient(
                colors =
                    if (isLight) {
                        listOf(
                            Color.White.copy(alpha = 0.90f),
                            colorScheme.primary.copy(alpha = if (style == LiquidFloatingToolbarStyle.Vibrant) 0.30f else 0.20f),
                        )
                    } else {
                        listOf(
                            Color.White.copy(alpha = 0.30f),
                            Color.White.copy(alpha = 0.08f),
                        )
                    }
            )
        }

    AnimatedVisibility(
        visible = visible,
        modifier = modifier.graphicsLayer(clip = false),
        enter = remember(performance, orientation) {
            LiquidFloatingToolbarMotion.enter(performance, orientation)
        },
        exit = remember(performance, orientation) {
            LiquidFloatingToolbarMotion.exit(performance, orientation)
        },
    ) {
        val toolbarPill: @Composable () -> Unit = {
            if (actions.isNotEmpty()) {
                val pillPadding = PaddingValues(5.dp)
                val selectedIndices =
                    remember(actions) {
                        actions.mapIndexedNotNull { index, action -> if (action.selected) index else null }
                    }
                val singleSelectedIndex = if (selectedIndices.size == 1) selectedIndices[0] else -1
                val useGlidingDroplet = singleSelectedIndex >= 0

                val itemBounds = remember { mutableStateMapOf<Int, Rect>() }
                val activeRect = if (useGlidingDroplet) itemBounds[singleSelectedIndex] else null
                val dropletX = LiquidFloatingToolbarMotion.rememberFloatAnimatable(0f)
                val dropletY = LiquidFloatingToolbarMotion.rememberFloatAnimatable(0f)
                val dropletW = LiquidFloatingToolbarMotion.rememberFloatAnimatable(0f)
                val dropletH = LiquidFloatingToolbarMotion.rememberFloatAnimatable(0f)
                val dropletInitialized = remember { mutableListOf(false) }

                LaunchedEffect(activeRect, performance) {
                    if (activeRect == null) return@LaunchedEffect
                    if (!dropletInitialized[0] || (performance.motionScale.isFinite() && performance.motionScale <= 0f)) {
                        dropletX.snapTo(activeRect.left)
                        dropletY.snapTo(activeRect.top)
                        dropletW.snapTo(activeRect.width)
                        dropletH.snapTo(activeRect.height)
                        dropletInitialized[0] = true
                    } else {
                        val spec = LiquidFloatingToolbarMotion.dropletSpring(performance)
                        launch { dropletX.animateTo(activeRect.left, spec) }
                        launch { dropletY.animateTo(activeRect.top, spec) }
                        launch { dropletW.animateTo(activeRect.width, spec) }
                        launch { dropletH.animateTo(activeRect.height, spec) }
                    }
                }

                val selectedAction = if (singleSelectedIndex in actions.indices) actions[singleSelectedIndex] else null
                val targetDropletFill =
                    when {
                        selectedAction == null -> Color.Transparent
                        selectedAction.destructive -> colorScheme.error.copy(alpha = 0.90f)
                        else ->
                            blend(colorScheme.primary, colorScheme.primaryContainer, 0.08f)
                                .copy(alpha = if (isLight) 0.90f else 0.88f)
                    }
                val dropletFill by
                    LiquidFloatingToolbarMotion.animateColor(
                        targetValue = targetDropletFill,
                        performance = performance,
                        label = "toolbarDropletFill",
                    )

                val dropletShape = remember { Capsule() }
                val dropletRimBrush =
                    remember(isLight) {
                        Brush.verticalGradient(
                            colors =
                                listOf(
                                    Color.White.copy(alpha = if (isLight) 0.56f else 0.44f),
                                    Color.White.copy(alpha = if (isLight) 0.14f else 0.10f),
                                )
                        )
                    }
                val dividerColor =
                    if (isLight) colorScheme.onSurface.copy(alpha = 0.12f)
                    else Color.White.copy(alpha = 0.14f)

                Box(
                    modifier =
                        Modifier.liquidGlass(
                                backdrop = effectiveBackdrop,
                                shape = shape,
                                role = LiquidGlassRole.Navigation,
                                containerColor = containerColor,
                                performance = toolbarPerformance,
                                backdropPolicy = backdropPolicy,
                                legibility = legibility,
                            )
                            .clip(shape)
                            .drawWithContent {
                                drawContent()
                                drawRect(
                                    brush =
                                        Brush.verticalGradient(
                                            0f to Color.White.copy(alpha = if (isLight) 0.24f else 0.08f),
                                            0.45f to Color.Transparent,
                                            1f to Color.Transparent,
                                        )
                                )
                            }
                            .border(width = 1.dp, brush = outerRimBrush, shape = shape)
                            .padding(pillPadding)
                ) {
                    val density = LocalDensity.current
                    Box(modifier = Modifier.graphicsLayer(clip = false)) {
                        // Fluid gliding Monet jewel droplet with subtle liquid stretch during travel.
                        if (useGlidingDroplet && activeRect != null && dropletW.value > 0f && dropletH.value > 0f) {
                            val widthDp = with(density) { dropletW.value.toDp() }
                            val heightDp = with(density) { dropletH.value.toDp() }
                            Box(
                                modifier =
                                    Modifier.graphicsLayer {
                                            translationX = dropletX.value
                                            translationY = dropletY.value
                                            val delta =
                                                if (orientation == LiquidFloatingToolbarOrientation.Horizontal) {
                                                    abs(activeRect.left - dropletX.value)
                                                } else {
                                                    abs(activeRect.top - dropletY.value)
                                                }
                                            val stretch = (delta / 180f).coerceIn(0f, 0.16f)
                                            if (orientation == LiquidFloatingToolbarOrientation.Horizontal) {
                                                scaleX = 1f + stretch
                                                scaleY = 1f - stretch * 0.42f
                                            } else {
                                                scaleX = 1f - stretch * 0.42f
                                                scaleY = 1f + stretch
                                            }
                                        }
                                        .size(width = widthDp, height = heightDp)
                                        .clip(dropletShape)
                                        .background(dropletFill, dropletShape)
                                        .drawWithContent {
                                            drawContent()
                                            drawRect(
                                                brush =
                                                    Brush.verticalGradient(
                                                        0f to Color.White.copy(alpha = if (isLight) 0.30f else 0.22f),
                                                        0.55f to Color.Transparent,
                                                        1f to Color.Transparent,
                                                    )
                                            )
                                        }
                                        .border(width = 1.dp, brush = dropletRimBrush, shape = dropletShape)
                            )
                        }

                        CompositionLocalProvider(
                            LocalContentColor provides glassColors.content,
                            LocalLiquidGlassContentBackdrop provides effectiveBackdrop,
                            LocalLiquidGlassContainerMode provides LiquidGlassContainerMode.Shared,
                            LocalLiquidGlassLegibility provides legibility,
                        ) {
                            when (orientation) {
                                LiquidFloatingToolbarOrientation.Horizontal ->
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        actions.forEachIndexed { index, action ->
                                            val showDividerBefore =
                                                action.destructive &&
                                                    index > 0 &&
                                                    !actions[index - 1].destructive
                                            if (showDividerBefore) {
                                                Box(
                                                    modifier =
                                                        Modifier.padding(horizontal = 2.dp)
                                                            .width(1.dp)
                                                            .height(22.dp)
                                                            .clip(Capsule())
                                                            .background(dividerColor)
                                                )
                                            }
                                            LiquidToolbarActionItem(
                                                action = action,
                                                drawOwnSelectionPill = !useGlidingDroplet,
                                                modifier =
                                                    Modifier.onGloballyPositioned { coords ->
                                                        val pos = coords.positionInParent()
                                                        itemBounds[index] =
                                                            Rect(
                                                                left = pos.x,
                                                                top = pos.y,
                                                                right = pos.x + coords.size.width,
                                                                bottom = pos.y + coords.size.height,
                                                            )
                                                    },
                                            )
                                        }
                                    }
                                LiquidFloatingToolbarOrientation.Vertical ->
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        actions.forEachIndexed { index, action ->
                                            val showDividerBefore =
                                                action.destructive &&
                                                    index > 0 &&
                                                    !actions[index - 1].destructive
                                            if (showDividerBefore) {
                                                Box(
                                                    modifier =
                                                        Modifier.padding(vertical = 2.dp)
                                                            .width(22.dp)
                                                            .height(1.dp)
                                                            .clip(Capsule())
                                                            .background(dividerColor)
                                                )
                                            }
                                            LiquidToolbarActionItem(
                                                action = action,
                                                drawOwnSelectionPill = !useGlidingDroplet,
                                                modifier =
                                                    Modifier.onGloballyPositioned { coords ->
                                                        val pos = coords.positionInParent()
                                                        itemBounds[index] =
                                                            Rect(
                                                                left = pos.x,
                                                                top = pos.y,
                                                                right = pos.x + coords.size.width,
                                                                bottom = pos.y + coords.size.height,
                                                            )
                                                    },
                                            )
                                        }
                                    }
                            }
                        }
                    }
                }
            }
        }

        if (floatingAction != null) {
            when (orientation) {
                LiquidFloatingToolbarOrientation.Horizontal ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        toolbarPill()
                        floatingAction()
                    }
                LiquidFloatingToolbarOrientation.Vertical ->
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        toolbarPill()
                        floatingAction()
                    }
            }
        } else {
            toolbarPill()
        }
    }
}

/**
 * Custom-content overload of [LiquidFloatingToolbar] for toolbars that mix labels, counters,
 * dividers, or bespoke controls inside the same floating refractive capsule.
 */
@Composable
fun LiquidFloatingToolbar(
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    style: LiquidFloatingToolbarStyle = LiquidFloatingToolbarStyle.Standard,
    shape: Shape = Capsule(),
    contentPadding: PaddingValues = PaddingValues(horizontal = 8.dp, vertical = 5.dp),
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
    backdropPolicy: LiquidGlassBackdropPolicy = LiquidGlassBackdropPolicy.SceneFirst,
    legibility: LiquidGlassLegibility = LocalLiquidGlassLegibility.current,
    content: @Composable RowScope.() -> Unit,
) {
    val performance = LocalLiquidGlassPerformance.current
    val toolbarPerformance = remember(performance) { performance.asBalancedFrostedIfEssential() }
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop, policy = backdropPolicy)
    val colorScheme = MaterialTheme.colorScheme
    val glassColors = LiquidGlassTheme.colors
    val isLight = colorScheme.surface.luminance() > 0.5f
    val containerColor =
        when (style) {
            LiquidFloatingToolbarStyle.Standard -> null
            LiquidFloatingToolbarStyle.Vibrant ->
                colorScheme.primary.copy(alpha = if (isLight) 0.16f else 0.24f)
        }
    val outerRimBrush =
        remember(isLight, style, colorScheme.primary) {
            Brush.verticalGradient(
                colors =
                    if (isLight) {
                        listOf(
                            Color.White.copy(alpha = 0.90f),
                            colorScheme.primary.copy(alpha = if (style == LiquidFloatingToolbarStyle.Vibrant) 0.30f else 0.20f),
                        )
                    } else {
                        listOf(
                            Color.White.copy(alpha = 0.30f),
                            Color.White.copy(alpha = 0.08f),
                        )
                    }
            )
        }

    AnimatedVisibility(
        visible = visible,
        modifier = modifier.graphicsLayer(clip = false),
        enter = remember(performance) {
            LiquidFloatingToolbarMotion.enter(
                performance,
                LiquidFloatingToolbarOrientation.Horizontal,
            )
        },
        exit = remember(performance) {
            LiquidFloatingToolbarMotion.exit(
                performance,
                LiquidFloatingToolbarOrientation.Horizontal,
            )
        },
    ) {
        Row(
            modifier =
                Modifier.liquidGlass(
                        backdrop = effectiveBackdrop,
                        shape = shape,
                        role = LiquidGlassRole.Navigation,
                        containerColor = containerColor,
                        performance = toolbarPerformance,
                        backdropPolicy = backdropPolicy,
                        legibility = legibility,
                    )
                    .clip(shape)
                    .border(width = 1.dp, brush = outerRimBrush, shape = shape)
                    .padding(contentPadding),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CompositionLocalProvider(
                LocalContentColor provides glassColors.content,
                LocalLiquidGlassContentBackdrop provides effectiveBackdrop,
                LocalLiquidGlassContainerMode provides LiquidGlassContainerMode.Shared,
                LocalLiquidGlassLegibility provides legibility,
            ) {
                content()
            }
        }
    }
}

@Composable
private fun LiquidToolbarActionItem(
    action: LiquidToolbarAction,
    drawOwnSelectionPill: Boolean,
    modifier: Modifier = Modifier,
) {
    val performance = LocalLiquidGlassPerformance.current
    val hapticFeedback = LocalHapticFeedback.current
    val colorScheme = MaterialTheme.colorScheme
    val glassColors = LiquidGlassTheme.colors
    val isLight = colorScheme.surface.luminance() > 0.5f
    val itemShape = remember { Capsule() }
    val compactBadge = remember(action.badge) { LiquidFloatingToolbarMath.compactBadge(action.badge) }

    val targetContainer =
        when {
            !drawOwnSelectionPill || !action.enabled || !action.selected -> Color.Transparent
            action.destructive -> colorScheme.error.copy(alpha = 0.90f)
            else ->
                blend(colorScheme.primary, colorScheme.primaryContainer, 0.08f)
                    .copy(alpha = if (isLight) 0.90f else 0.88f)
        }
    val targetContent =
        when {
            !action.enabled -> glassColors.disabledContent
            action.destructive && action.selected -> colorScheme.onError
            action.destructive -> glassColors.error
            action.selected -> colorScheme.onPrimary
            else -> glassColors.content.copy(alpha = 0.86f)
        }

    val containerColor by
        LiquidFloatingToolbarMotion.animateColor(
            targetValue = targetContainer,
            performance = performance,
            label = "toolbarActionContainer",
        )
    val contentColor by
        LiquidFloatingToolbarMotion.animateColor(
            targetValue = targetContent,
            performance = performance,
            label = "toolbarActionContent",
        )
    val iconScale =
        LiquidFloatingToolbarMotion.animateIconScale(
            selected = action.selected,
            performance = performance,
            label = "toolbarActionScale",
        )

    val hasLabel = !action.label.isNullOrBlank()
    val ownRimBrush =
        remember(isLight) {
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = if (isLight) 0.54f else 0.42f),
                    Color.White.copy(alpha = if (isLight) 0.14f else 0.10f),
                )
            )
        }

    Box(
        modifier =
            modifier
                .defaultMinSize(minWidth = 46.dp, minHeight = 46.dp)
                .semantics {
                    role = Role.Button
                    selected = action.selected
                    contentDescription = action.contentDescription
                }
                .liquidClickable(
                    shape = itemShape,
                    enabled = action.enabled,
                    onClick = {
                        hapticFeedback.performLiquidHaptic(LiquidHapticCue.Selection)
                        action.onClick()
                    },
                )
                .clip(itemShape)
                .background(containerColor, itemShape)
                .then(
                    if (drawOwnSelectionPill && action.selected && action.enabled) {
                        Modifier.border(width = 1.dp, brush = ownRimBrush, shape = itemShape)
                    } else {
                        Modifier
                    }
                )
                .padding(horizontal = if (hasLabel) 14.dp else 11.dp, vertical = 11.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = action.icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier =
                        Modifier.size(21.dp).graphicsLayer {
                            val s = iconScale.value
                            scaleX = s
                            scaleY = s
                        },
                )
                if (compactBadge != null) {
                    Box(
                        modifier =
                            Modifier.align(Alignment.TopEnd)
                                .offset(x = 8.dp, y = (-6).dp)
                                .clip(Capsule())
                                .background(if (action.selected) colorScheme.onPrimary else colorScheme.primary)
                                .padding(horizontal = 4.dp, vertical = 1.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        BasicText(
                            text = compactBadge,
                            maxLines = 1,
                            softWrap = false,
                            style =
                                TextStyle(
                                    color = if (action.selected) colorScheme.primary else colorScheme.onPrimary,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                        )
                    }
                }
            }
            if (hasLabel) {
                BasicText(
                    text = action.label.orEmpty(),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    style =
                        TextStyle(
                            color = contentColor,
                            fontSize = 13.sp,
                            fontWeight =
                                if (action.selected) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                )
            }
        }
    }
}
