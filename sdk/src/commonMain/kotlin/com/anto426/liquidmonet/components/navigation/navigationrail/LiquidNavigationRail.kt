package com.anto426.liquidmonet.components.navigation.navigationrail

import com.anto426.liquidmonet.components.navigation.navigationrail.motion.LiquidNavigationRailMotion

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anto426.liquidmonet.components.internal.LiquidHapticCue
import com.anto426.liquidmonet.components.internal.performLiquidHaptic
import com.anto426.liquidmonet.components.navigation.navigationbar.LiquidNavigationItem
import com.anto426.liquidmonet.glass.LiquidGlassBackdropPolicy
import com.anto426.liquidmonet.glass.LiquidGlassContainerMode
import com.anto426.liquidmonet.glass.LiquidGlassRole
import com.anto426.liquidmonet.glass.LocalLiquidGlassContainerMode
import com.anto426.liquidmonet.glass.emptyLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.liquidGlass
import com.anto426.liquidmonet.glass.overlay.LocalLiquidGlassContentBackdrop
import com.anto426.liquidmonet.glass.resolveLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.runtime.LocalLiquidGlassPerformance
import com.anto426.liquidmonet.motion.LiquidMotion
import com.anto426.liquidmonet.motion.animateLiquidColorAsState
import com.anto426.liquidmonet.motion.animateLiquidDpAsState
import com.anto426.liquidmonet.theme.LiquidGlassTheme
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.Capsule
import com.kyant.shapes.RoundedRectangle

/** Computes the vertical top offset for the active droplet indicator in [LiquidNavigationRail]. */
fun computeLiquidRailIndicatorOffset(
    selectedIndex: Int,
    itemCount: Int,
    itemHeightDp: Float,
    itemSpacingDp: Float,
): Float {
    if (itemCount <= 0) return 0f
    val clamped = selectedIndex.coerceIn(0, itemCount - 1)
    return clamped * (itemHeightDp + itemSpacingDp)
}

/**
 * Floating refractive vertical navigation rail for tablets, foldables, and desktop layouts.
 * Features a spring-driven vertical selection droplet, optional [header] (e.g. FAB/logo) and
 * [footer] slots, and animated compact vs [expanded] width transitions.
 */
@Composable
fun LiquidNavigationRail(
    items: List<LiquidNavigationItem>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    expanded: Boolean = false,
    compactWidth: Dp = 80.dp,
    expandedWidth: Dp = 216.dp,
    header: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
    backdropPolicy: LiquidGlassBackdropPolicy = LiquidGlassBackdropPolicy.SceneFirst,
) {
    if (items.isEmpty()) return
    val normalizedSelectedIndex = selectedIndex.coerceIn(items.indices)
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop, policy = backdropPolicy)
    val performance = LocalLiquidGlassPerformance.current
    val colorScheme = MaterialTheme.colorScheme
    val glassColors = LiquidGlassTheme.colors
    val haptic = LocalHapticFeedback.current

    val railWidth by
        animateLiquidDpAsState(
            targetValue = if (expanded) expandedWidth else compactWidth,
            animationSpec = LiquidNavigationRailMotion.widthSpring(performance),
            label = "railWidth",
        )
    val itemHeight = if (expanded) 48.dp else 56.dp
    val itemSpacing = 6.dp
    val indicatorTop by
        animateLiquidDpAsState(
            targetValue =
                computeLiquidRailIndicatorOffset(
                        selectedIndex = normalizedSelectedIndex,
                        itemCount = items.size,
                        itemHeightDp = itemHeight.value,
                        itemSpacingDp = itemSpacing.value,
                    )
                    .dp,
            animationSpec = LiquidNavigationRailMotion.indicatorSpring(performance),
            label = "railIndicatorTop",
        )
    val railShape = remember { RoundedRectangle(28.dp) }
    val pillShape = remember { RoundedRectangle(18.dp) }

    Column(
        modifier =
            modifier
                .width(railWidth)
                .liquidGlass(
                    backdrop = effectiveBackdrop,
                    shape = railShape,
                    role = LiquidGlassRole.Navigation,
                    backdropPolicy = backdropPolicy,
                )
                .padding(horizontal = 10.dp, vertical = 14.dp),
        horizontalAlignment = if (expanded) Alignment.Start else Alignment.CenterHorizontally,
    ) {
        CompositionLocalProvider(
            LocalLiquidGlassContentBackdrop provides effectiveBackdrop,
            LocalLiquidGlassContainerMode provides LiquidGlassContainerMode.Shared,
        ) {
            if (header != null) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
                    contentAlignment = if (expanded) Alignment.CenterStart else Alignment.Center,
                ) {
                    header()
                }
            }

            Box(modifier = Modifier.fillMaxWidth()) {
                // Animated vertical liquid selection droplet
                Box(
                    modifier =
                        Modifier.offset(y = indicatorTop)
                            .fillMaxWidth()
                            .height(itemHeight)
                            .liquidGlass(
                                backdrop = effectiveBackdrop,
                                shape = pillShape,
                                role = LiquidGlassRole.Control,
                                containerColor = colorScheme.primary.copy(alpha = 0.22f),
                            )
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(itemSpacing),
                ) {
                    items.forEachIndexed { index, item ->
                        val isSelected = index == normalizedSelectedIndex
                        val tint by
                            animateLiquidColorAsState(
                                targetValue =
                                    if (isSelected) colorScheme.primary
                                    else glassColors.content.copy(alpha = 0.72f),
                                animationSpec = LiquidNavigationRailMotion.itemTintSpec(performance),
                                label = "railItemTint_$index",
                            )
                        val interactionSource = remember { MutableInteractionSource() }

                        Box(
                            modifier =
                                Modifier.fillMaxWidth()
                                    .height(itemHeight)
                                    .clip(pillShape)
                                    .semantics { selected = isSelected }
                                    .clickable(
                                        interactionSource = interactionSource,
                                        indication = null,
                                        role = Role.Tab,
                                        onClick = {
                                            if (index != normalizedSelectedIndex) {
                                                haptic.performLiquidHaptic(LiquidHapticCue.Selection)
                                            }
                                            onItemSelected(index)
                                        },
                                    )
                                    .padding(horizontal = if (expanded) 14.dp else 4.dp),
                            contentAlignment = if (expanded) Alignment.CenterStart else Alignment.Center,
                        ) {
                            if (expanded) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    if (item.icon != null) {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = item.label,
                                            tint = tint,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = tint,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (!item.badge.isNullOrBlank()) {
                                        RailBadgePill(badge = item.badge)
                                    }
                                }
                            } else {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically),
                                ) {
                                    Box {
                                        if (item.icon != null) {
                                            Icon(
                                                imageVector = item.icon,
                                                contentDescription = item.label,
                                                tint = tint,
                                                modifier = Modifier.size(22.dp),
                                            )
                                        }
                                        if (!item.badge.isNullOrBlank()) {
                                            Box(
                                                modifier =
                                                    Modifier.align(Alignment.TopEnd)
                                                        .offset(x = 8.dp, y = (-4).dp)
                                            ) {
                                                RailBadgePill(badge = item.badge)
                                            }
                                        }
                                    }
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 10.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = tint,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (footer != null) {
                Spacer(modifier = Modifier.weight(1f, fill = false))
                Spacer(modifier = Modifier.height(14.dp))
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (expanded) Alignment.CenterStart else Alignment.Center,
                ) {
                    footer()
                }
            }
        }
    }
}

@Composable
private fun RailBadgePill(badge: String) {
    val colorScheme = MaterialTheme.colorScheme
    Box(
        modifier =
            Modifier.clip(Capsule())
                .background(colorScheme.error)
                .padding(horizontal = 5.dp, vertical = 1.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = badge,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onError,
            maxLines = 1,
        )
    }
}
