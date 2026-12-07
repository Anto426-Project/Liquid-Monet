package com.anto426.liquidmonet.components.buttons.buttongroup

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.anto426.liquidmonet.components.interaction.liquidClickable
import com.anto426.liquidmonet.components.internal.LiquidHapticCue
import com.anto426.liquidmonet.components.internal.liquidControlInteractive
import com.anto426.liquidmonet.components.internal.performLiquidHaptic
import com.anto426.liquidmonet.components.internal.rememberLiquidControlHighlight
import com.anto426.liquidmonet.glass.LiquidGlassContainerMode
import com.anto426.liquidmonet.glass.LiquidGlassRole
import com.anto426.liquidmonet.glass.LocalLiquidGlassContainerMode
import com.anto426.liquidmonet.glass.emptyLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.liquidGlass
import com.anto426.liquidmonet.glass.resolveLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.runtime.LiquidGlassQualityTier
import com.anto426.liquidmonet.glass.runtime.LocalLiquidGlassPerformance
import com.anto426.liquidmonet.motion.LiquidMotion
import com.anto426.liquidmonet.motion.animateLiquidColorAsState
import com.anto426.liquidmonet.motion.animateLiquidDpAsState
import com.anto426.liquidmonet.motion.animateLiquidFloatAsState
import com.anto426.liquidmonet.theme.LiquidGlassTheme
import com.anto426.liquidmonet.theme.monet.blend
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.Capsule
import kotlin.math.abs
import kotlinx.coroutines.launch

/** Selection behavior supported by [LiquidButtonGroup]. */
enum class LiquidButtonGroupMode {
    SingleSelect,
    MultiSelect,
    Action,
}

/** Visual container architecture for [LiquidButtonGroup]. */
enum class LiquidButtonGroupStyle {
    /**
     * Connected optical Liquid Glass segments: full-pill outer ends, clean 3dp architectural seams,
     * translucent Monet-tinted selection glass, and inner corners that bloom smoothly into pills
     * when selected or pressed.
     */
    Connected,

    /**
     * Docked refractive crystal glass capsule (`LiquidGlassRole.Navigation`) matching
     * `LiquidFloatingToolbar` & `LiquidNavigationBar`, with a fluid gliding Monet glass droplet
     * in single-select mode and luminous translucent pills in multi-select mode.
     */
    Docked,
}

/** Item descriptor for [LiquidButtonGroup]. */
@Immutable
data class LiquidButtonGroupItem(
    val label: String,
    val icon: ImageVector? = null,
    val enabled: Boolean = true,
)

/** Pure selection reducer for [LiquidButtonGroup] modes. */
fun updateLiquidButtonGroupSelection(
    currentSelection: Set<Int>,
    clickedIndex: Int,
    mode: LiquidButtonGroupMode,
    allowEmptySingleSelect: Boolean = false,
): Set<Int> =
    when (mode) {
        LiquidButtonGroupMode.Action -> emptySet()
        LiquidButtonGroupMode.SingleSelect -> {
            if (clickedIndex in currentSelection) {
                if (allowEmptySingleSelect) emptySet() else setOf(clickedIndex)
            } else {
                setOf(clickedIndex)
            }
        }
        LiquidButtonGroupMode.MultiSelect -> {
            if (clickedIndex in currentSelection) currentSelection - clickedIndex
            else currentSelection + clickedIndex
        }
    }

/**
 * Liquid Monet expressive optical glass button group.
 *
 * Uses translucent refractive glass surfaces, Monet-harmonized tinting (`selectedContainer`),
 * subtle directional specular crystal bevels, and fluid gliding / corner-morphing spring physics
 * aligned with `LiquidButton`, `LiquidChip`, and `LiquidFloatingToolbar`.
 */
@Composable
fun LiquidButtonGroup(
    items: List<LiquidButtonGroupItem>,
    selectedIndices: Set<Int>,
    onSelectionChange: (Set<Int>) -> Unit,
    modifier: Modifier = Modifier,
    mode: LiquidButtonGroupMode = LiquidButtonGroupMode.MultiSelect,
    allowEmptySingleSelect: Boolean = false,
    onActionClick: ((Int) -> Unit)? = null,
    itemHeight: Dp = 46.dp,
    style: LiquidButtonGroupStyle = LiquidButtonGroupStyle.Connected,
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
) {
    if (items.isEmpty()) return
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop)
    val performance = LocalLiquidGlassPerformance.current
    val haptics = LocalHapticFeedback.current
    val colorScheme = MaterialTheme.colorScheme
    val glassColors = LiquidGlassTheme.colors
    val isLight = colorScheme.surface.luminance() > 0.5f
    val isEssential =
        (performance.opticalQualityTier ?: performance.qualityTier) == LiquidGlassQualityTier.MINIMAL

    val isDocked = style == LiquidButtonGroupStyle.Docked
    val usesGlidingDroplet = isDocked && mode == LiquidButtonGroupMode.SingleSelect
    val selectedSingleIndex =
        if (usesGlidingDroplet) {
            selectedIndices.firstOrNull { it in items.indices }
        } else {
            null
        }

    val segmentHeight = if (isDocked) (itemHeight - 8.dp).coerceAtLeast(36.dp) else itemHeight
    val segmentOuterRadius = segmentHeight / 2f
    val restInnerRadius = 7.dp
    val pressedInnerRadius = 12.dp
    val gap = if (isDocked) 2.dp else 3.dp

    // Translucent Monet glass tints matching LiquidButton, LiquidChip & LiquidFloatingToolbar.
    val selectedGlassTint =
        colorScheme.primary.copy(alpha = if (isLight) 0.20f else 0.28f)
    val unselectedConnectedTint =
        if (isEssential) glassColors.neutralContainer else Color.Transparent
    val disabledTint = colorScheme.onSurface.copy(alpha = 0.05f)

    val selectedContentColor =
        if (isLight) blend(colorScheme.onSurface, colorScheme.primary, 0.36f)
        else colorScheme.onSurface
    val unselectedContentColor =
        glassColors.content.copy(alpha = if (isLight) 0.84f else 0.86f)

    val crystalOuterRimBrush =
        remember(isLight, colorScheme.primary) {
            Brush.verticalGradient(
                colors =
                    if (isLight) {
                        listOf(
                            Color.White.copy(alpha = 0.88f),
                            colorScheme.primary.copy(alpha = 0.20f),
                        )
                    } else {
                        listOf(
                            Color.White.copy(alpha = 0.24f),
                            Color.White.copy(alpha = 0.06f),
                        )
                    }
            )
        }
    val selectedRimBrush =
        remember(isLight, colorScheme.primary) {
            Brush.verticalGradient(
                colors =
                    if (isLight) {
                        listOf(
                            Color.White.copy(alpha = 0.86f),
                            colorScheme.primary.copy(alpha = 0.44f),
                        )
                    } else {
                        listOf(
                            colorScheme.primary.copy(alpha = 0.56f),
                            Color.White.copy(alpha = 0.14f),
                        )
                    }
            )
        }

    val interactionSources = remember(items.size) { List(items.size) { MutableInteractionSource() } }
    val pressedStates = interactionSources.map { it.collectIsPressedAsState().value }
    val anySelectedOrPressed =
        !usesGlidingDroplet &&
            items.indices.any { idx ->
                pressedStates[idx] || (mode != LiquidButtonGroupMode.Action && idx in selectedIndices)
            }

    val compactLayout = items.size >= 3 && items.any { it.icon != null }
    val horizontalPadding = if (compactLayout) 8.dp else 14.dp
    val contentSpacing = if (compactLayout) 5.dp else 7.dp
    val textStyle =
        if (compactLayout) MaterialTheme.typography.labelMedium
        else MaterialTheme.typography.labelLarge

    if (isDocked) {
        val density = LocalDensity.current
        val itemBounds = remember { mutableStateMapOf<Int, Rect>() }
        val indicatorLeft = remember { Animatable(0f) }
        val indicatorWidth = remember { Animatable(0f) }
        val indicatorAlpha = remember { Animatable(0f) }
        val indicatorStretch = remember { Animatable(0f) }

        val activeBounds = selectedSingleIndex?.let { itemBounds[it] }
        LaunchedEffect(selectedSingleIndex, activeBounds, performance) {
            if (!usesGlidingDroplet || selectedSingleIndex == null || activeBounds == null) {
                indicatorAlpha.animateTo(
                    0f,
                    LiquidMotion.tween(performance, LiquidMotion.FastDurationMillis),
                )
                return@LaunchedEffect
            }
            val springSpec =
                LiquidMotion.spring<Float>(
                    performance = performance,
                    dampingRatio = 0.78f,
                    stiffness = 420f,
                )
            if (indicatorAlpha.value < 0.05f || indicatorWidth.value <= 1f) {
                indicatorLeft.snapTo(activeBounds.left)
                indicatorWidth.snapTo(activeBounds.width)
                indicatorAlpha.animateTo(1f, LiquidMotion.tween(performance, 150))
            } else {
                val delta = abs(activeBounds.left - indicatorLeft.value)
                val stretchTarget = (delta / 360f).coerceIn(0f, 0.10f)
                launch {
                    indicatorStretch.animateTo(stretchTarget, LiquidMotion.tween(performance, 80))
                    indicatorStretch.animateTo(0f, springSpec)
                }
                launch { indicatorLeft.animateTo(activeBounds.left, springSpec) }
                launch { indicatorWidth.animateTo(activeBounds.width, springSpec) }
                launch { indicatorAlpha.animateTo(1f, LiquidMotion.tween(performance, 120)) }
            }
        }

        val dockShape = Capsule()
        CompositionLocalProvider(LocalLiquidGlassContainerMode provides LiquidGlassContainerMode.Layered) {
            Box(
                modifier =
                    modifier
                        .liquidGlass(
                            backdrop = effectiveBackdrop,
                            shape = dockShape,
                            role = LiquidGlassRole.Navigation,
                            containerColor = null,
                            interactive = true,
                        )
                        .border(0.9.dp, crystalOuterRimBrush, dockShape)
                        .padding(4.dp),
            ) {
                // Fluid gliding Monet crystal droplet for SingleSelect Docked groups.
                if (usesGlidingDroplet && indicatorAlpha.value > 0.01f && indicatorWidth.value > 1f) {
                    val leftDp = with(density) { indicatorLeft.value.toDp() }
                    val widthDp = with(density) { indicatorWidth.value.toDp() }
                    val stretch = indicatorStretch.value
                    val pillShape = Capsule()
                    Box(
                        modifier =
                            Modifier.offset(x = leftDp)
                                .width(widthDp)
                                .height(segmentHeight)
                                .graphicsLayer {
                                    alpha = indicatorAlpha.value
                                    scaleX = 1f + stretch
                                    scaleY = 1f - stretch * 0.45f
                                }
                                .clip(pillShape)
                                .background(selectedGlassTint, pillShape)
                                .border(0.85.dp, selectedRimBrush, pillShape),
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(gap),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items.forEachIndexed { index, item ->
                        val isSelected = mode != LiquidButtonGroupMode.Action && index in selectedIndices
                        val showLocalPill = !usesGlidingDroplet && isSelected
                        val colorSpec =
                            remember(performance) {
                                LiquidMotion.tween<Color>(
                                    performance,
                                    LiquidMotion.FastDurationMillis,
                                    LiquidMotion.EmphasizedDecelerate,
                                )
                            }
                        val pillColor by
                            animateLiquidColorAsState(
                                targetValue =
                                    when {
                                        !item.enabled -> disabledTint
                                        showLocalPill -> selectedGlassTint
                                        else -> Color.Transparent
                                    },
                                animationSpec = colorSpec,
                                label = "dockedButtonGroupBg_$index",
                            )
                        val contentColor by
                            animateLiquidColorAsState(
                                targetValue =
                                    when {
                                        !item.enabled -> glassColors.disabledContent
                                        isSelected -> selectedContentColor
                                        else -> unselectedContentColor
                                    },
                                animationSpec = colorSpec,
                                label = "dockedButtonGroupContent_$index",
                            )
                        val iconScale =
                            animateLiquidFloatAsState(
                                targetValue = if (isSelected) 1.07f else 1f,
                                animationSpec = LiquidMotion.snappySpring(performance),
                                label = "dockedButtonGroupIconScale_$index",
                            )
                        val pillShape = Capsule()

                        Box(
                            modifier =
                                Modifier.weight(1f)
                                    .height(segmentHeight)
                                    .onGloballyPositioned { coords ->
                                        val pos = coords.positionInParent()
                                        val w = coords.size.width.toFloat()
                                        val h = coords.size.height.toFloat()
                                        if (w > 0f && h > 0f) {
                                            itemBounds[index] = Rect(pos.x, pos.y, pos.x + w, pos.y + h)
                                        }
                                    }
                                    .semantics { selected = isSelected }
                                    .clip(pillShape)
                                    .background(pillColor, pillShape)
                                    .then(
                                        if (showLocalPill && item.enabled) {
                                            Modifier.border(0.85.dp, selectedRimBrush, pillShape)
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .liquidClickable(
                                        shape = pillShape,
                                        enabled = item.enabled,
                                        interactionSource = interactionSources[index],
                                        onClick = {
                                            haptics.performLiquidHaptic(LiquidHapticCue.Selection)
                                            if (mode == LiquidButtonGroupMode.Action) {
                                                onActionClick?.invoke(index)
                                            } else {
                                                onSelectionChange(
                                                    updateLiquidButtonGroupSelection(
                                                        currentSelection = selectedIndices,
                                                        clickedIndex = index,
                                                        mode = mode,
                                                        allowEmptySingleSelect = allowEmptySingleSelect,
                                                    )
                                                )
                                            }
                                        },
                                    ),
                            contentAlignment = Alignment.Center,
                        ) {
                            LiquidButtonGroupItemContent(
                                item = item,
                                isSelected = isSelected,
                                compactLayout = compactLayout,
                                horizontalPadding = horizontalPadding,
                                contentSpacing = contentSpacing,
                                textStyle = textStyle,
                                contentColor = contentColor,
                                iconScale = iconScale.value,
                            )
                        }
                    }
                }
            }
        }
        return
    }

    // Connected style: sculpted refractive crystal glass segments with expressive corner morphing.
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEachIndexed { index, item ->
            val isSelected = mode != LiquidButtonGroupMode.Action && index in selectedIndices
            val isPressed = pressedStates[index] && item.enabled
            val isFirst = index == 0
            val isLast = index == items.lastIndex

            val targetWeight =
                when {
                    items.size <= 1 -> 1f
                    isPressed -> 1.09f
                    isSelected -> 1.07f
                    anySelectedOrPressed -> 0.96f
                    else -> 1f
                }
            val animatedWeight by
                animateLiquidFloatAsState(
                    targetValue = targetWeight,
                    animationSpec =
                        remember(performance) {
                            LiquidMotion.spring(
                                performance = performance,
                                dampingRatio = 0.86f,
                                stiffness = 460f,
                            )
                        },
                    label = "buttonGroupWeight_$index",
                )

            val targetInnerRadius =
                when {
                    isSelected -> segmentOuterRadius
                    isPressed -> pressedInnerRadius
                    else -> restInnerRadius
                }
            val innerRadius by
                animateLiquidDpAsState(
                    targetValue = targetInnerRadius,
                    animationSpec =
                        remember(performance) {
                            LiquidMotion.spring(
                                performance,
                                LiquidMotion.SnappyDampingRatio,
                                LiquidMotion.SnappyStiffness,
                            )
                        },
                    label = "buttonGroupRadius_$index",
                )

            val shape =
                RoundedCornerShape(
                    topStart = if (isFirst) segmentOuterRadius else innerRadius,
                    bottomStart = if (isFirst) segmentOuterRadius else innerRadius,
                    topEnd = if (isLast) segmentOuterRadius else innerRadius,
                    bottomEnd = if (isLast) segmentOuterRadius else innerRadius,
                )

            val colorSpec =
                remember(performance) {
                    LiquidMotion.tween<Color>(
                        performance,
                        LiquidMotion.FastDurationMillis,
                        LiquidMotion.EmphasizedDecelerate,
                    )
                }
            val containerColor by
                animateLiquidColorAsState(
                    targetValue =
                        when {
                            !item.enabled -> disabledTint
                            isSelected -> selectedGlassTint
                            else -> unselectedConnectedTint
                        },
                    animationSpec = colorSpec,
                    label = "buttonGroupContainer_$index",
                )
            val contentColor by
                animateLiquidColorAsState(
                    targetValue =
                        when {
                            !item.enabled -> glassColors.disabledContent
                            isSelected -> selectedContentColor
                            else -> unselectedContentColor
                        },
                    animationSpec = colorSpec,
                    label = "buttonGroupContent_$index",
                )
            val iconScale =
                animateLiquidFloatAsState(
                    targetValue = if (isSelected) 1.07f else 1f,
                    animationSpec = LiquidMotion.snappySpring(performance),
                    label = "buttonGroupIconScale_$index",
                )

            val rimBrush =
                when {
                    !item.enabled ->
                        Brush.verticalGradient(
                            listOf(
                                colorScheme.onSurface.copy(alpha = 0.08f),
                                colorScheme.onSurface.copy(alpha = 0.04f),
                            )
                        )
                    isSelected -> selectedRimBrush
                    else -> crystalOuterRimBrush
                }

            val highlight = rememberLiquidControlHighlight()

            Box(
                modifier =
                    Modifier.weight(animatedWeight.coerceAtLeast(0.5f))
                        .height(segmentHeight)
                        .semantics { selected = isSelected }
                        .liquidControlInteractive(
                            enabled = item.enabled,
                            interactiveHighlight = highlight,
                            interactionSource = interactionSources[index],
                            backdrop = effectiveBackdrop,
                            shape = shape,
                            containerColor = containerColor,
                            stretchFactor = 0.03f,
                            translationFactor = 0.02f,
                            onClick = {
                                haptics.performLiquidHaptic(LiquidHapticCue.Selection)
                                if (mode == LiquidButtonGroupMode.Action) {
                                    onActionClick?.invoke(index)
                                } else {
                                    onSelectionChange(
                                        updateLiquidButtonGroupSelection(
                                            currentSelection = selectedIndices,
                                            clickedIndex = index,
                                            mode = mode,
                                            allowEmptySingleSelect = allowEmptySingleSelect,
                                        )
                                    )
                                }
                            },
                        )
                        .border(width = 0.85.dp, brush = rimBrush, shape = shape),
                contentAlignment = Alignment.Center,
            ) {
                LiquidButtonGroupItemContent(
                    item = item,
                    isSelected = isSelected,
                    compactLayout = compactLayout,
                    horizontalPadding = horizontalPadding,
                    contentSpacing = contentSpacing,
                    textStyle = textStyle,
                    contentColor = contentColor,
                    iconScale = iconScale.value,
                )
            }
        }
    }
}

@Composable
private fun LiquidButtonGroupItemContent(
    item: LiquidButtonGroupItem,
    isSelected: Boolean,
    compactLayout: Boolean,
    horizontalPadding: Dp,
    contentSpacing: Dp,
    textStyle: androidx.compose.ui.text.TextStyle,
    contentColor: Color,
    iconScale: Float,
) {
    Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = horizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(contentSpacing, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (item.icon != null) {
            Icon(
                imageVector = item.icon,
                contentDescription = null,
                tint = contentColor,
                modifier =
                    Modifier.size(if (compactLayout) 16.dp else 18.dp)
                        .graphicsLayer {
                            scaleX = iconScale
                            scaleY = iconScale
                        },
            )
        }
        if (item.label.isNotEmpty()) {
            Text(
                text = item.label,
                style = textStyle,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                color = contentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Single-select convenience overload of [LiquidButtonGroup]. */
@Composable
fun LiquidButtonGroup(
    items: List<LiquidButtonGroupItem>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
    modifier: Modifier = Modifier,
    itemHeight: Dp = 46.dp,
    style: LiquidButtonGroupStyle = LiquidButtonGroupStyle.Connected,
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
) {
    LiquidButtonGroup(
        items = items,
        selectedIndices = setOf(selectedIndex.coerceIn(0, (items.size - 1).coerceAtLeast(0))),
        onSelectionChange = { next -> next.firstOrNull()?.let(onSelectIndex) },
        modifier = modifier,
        mode = LiquidButtonGroupMode.SingleSelect,
        itemHeight = itemHeight,
        style = style,
        backdrop = backdrop,
    )
}
