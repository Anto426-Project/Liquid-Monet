package com.anto426.liquidmonet.components.buttons.floatingactionbutton

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.anto426.liquidmonet.components.buttons.floatingactionbutton.motion.LiquidFloatingActionButtonMotion
import com.anto426.liquidmonet.components.internal.LiquidHapticCue
import com.anto426.liquidmonet.components.internal.LiquidInputNormalization
import com.anto426.liquidmonet.components.internal.liquidControlInteractive
import com.anto426.liquidmonet.components.internal.performLiquidHaptic
import com.anto426.liquidmonet.components.internal.rememberLiquidControlHighlight
import com.anto426.liquidmonet.glass.LiquidGlassContainerMode
import com.anto426.liquidmonet.glass.LiquidGlassRole
import com.anto426.liquidmonet.glass.LocalLiquidGlassContainerMode
import com.anto426.liquidmonet.glass.emptyLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.resolveLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.runtime.LocalLiquidGlassPerformance
import com.anto426.liquidmonet.icons.LiquidIcons
import com.anto426.liquidmonet.motion.LiquidMotion
import com.anto426.liquidmonet.motion.animateLiquidDpAsState
import com.anto426.liquidmonet.motion.animateLiquidFloatAsState
import com.anto426.liquidmonet.motion.rememberLiquidPredictiveBackState
import com.anto426.liquidmonet.theme.LiquidGlassDefaults
import com.anto426.liquidmonet.theme.LiquidGlassTheme
import com.anto426.liquidmonet.theme.monet.blend
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.emptyBackdrop
import com.kyant.shapes.Capsule
import com.kyant.shapes.RoundedRectangle

/** Standard size presets for [LiquidFloatingActionButton]. */
enum class LiquidFabSize(
    val containerSize: Dp,
    val cornerRadius: Dp,
    val iconSize: Dp,
) {
    Small(containerSize = 44.dp, cornerRadius = 14.dp, iconSize = 20.dp),
    Medium(containerSize = 56.dp, cornerRadius = 18.dp, iconSize = 24.dp),
    Large(containerSize = 80.dp, cornerRadius = 24.dp, iconSize = 32.dp),
}

/** Action item rendered in the speed-dial menu overload of [LiquidFloatingActionButton]. */
@Immutable
data class LiquidFabMenuItem(
    val label: String,
    val icon: ImageVector,
    val containerColor: Color = Color.Unspecified,
    val onClick: () -> Unit,
)

/**
 * LiquidFloatingActionButton - Floating crystal Liquid Glass FAB with preset sizing.
 */
@Composable
fun LiquidFloatingActionButton(
    onClick: () -> Unit,
    fabSize: LiquidFabSize,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    expanded: Boolean = true,
    label: (@Composable () -> Unit)? = null,
    backdrop: Backdrop = emptyBackdrop(),
    enabled: Boolean = true,
    containerColor: Color? = null,
    shape: Shape = RoundedRectangle(fabSize.cornerRadius),
    content: @Composable () -> Unit,
) {
    LiquidFloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        size = fabSize.containerSize,
        visible = visible,
        expanded = expanded,
        label = label,
        backdrop = backdrop,
        enabled = enabled,
        containerColor = containerColor,
        shape = shape,
        content = content,
    )
}

/**
 * Extended [LiquidFloatingActionButton] overload pairing an icon and collapsible text label.
 */
@Composable
fun LiquidFloatingActionButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    expanded: Boolean = true,
    visible: Boolean = true,
    fabSize: LiquidFabSize = LiquidFabSize.Medium,
    backdrop: Backdrop = emptyBackdrop(),
    enabled: Boolean = true,
    containerColor: Color? = null,
    shape: Shape = RoundedRectangle(fabSize.cornerRadius),
    contentDescription: String? = null,
) {
    LiquidFloatingActionButton(
        onClick = onClick,
        fabSize = fabSize,
        modifier = modifier,
        visible = visible,
        expanded = expanded,
        label = {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
        },
        backdrop = backdrop,
        enabled = enabled,
        containerColor = containerColor,
        shape = shape,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(fabSize.iconSize),
        )
    }
}

/**
 * Expandable speed-dial menu overload of [LiquidFloatingActionButton] with staggered refractive
 * crystal glass pills, expressive circular-orb trigger morphing, optional scrim, and predictive
 * back collapse.
 */
@Composable
fun LiquidFloatingActionButton(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    menuItems: List<LiquidFabMenuItem>,
    modifier: Modifier = Modifier,
    icon: ImageVector = LiquidIcons.Add,
    fabSize: LiquidFabSize = LiquidFabSize.Medium,
    showScrim: Boolean = false,
    collapseOnActionClick: Boolean = true,
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
) {
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop)
    val performance = LocalLiquidGlassPerformance.current
    val haptics = LocalHapticFeedback.current
    val colorScheme = MaterialTheme.colorScheme
    val glassColors = LiquidGlassTheme.colors
    val isLight = colorScheme.surface.luminance() > 0.5f

    rememberLiquidPredictiveBackState(
        onPredictiveBack = { onExpandedChange(false) },
        enabled = expanded,
    )

    val iconRotation by
        animateLiquidFloatAsState(
            targetValue = if (expanded) 45f else 0f,
            animationSpec =
                remember(performance) {
                    LiquidMotion.spring(
                        performance,
                        LiquidMotion.SnappyDampingRatio,
                        LiquidMotion.SnappyStiffness,
                    )
                },
            label = "fabMenuRotation",
        )
    val triggerCornerRadius by
        animateLiquidDpAsState(
            targetValue = if (expanded) fabSize.containerSize / 2f else fabSize.cornerRadius,
            animationSpec =
                remember(performance) {
                    LiquidMotion.spring(
                        performance,
                        LiquidMotion.SnappyDampingRatio,
                        LiquidMotion.SnappyStiffness,
                    )
                },
            label = "fabMenuTriggerRadius",
        )
    val pillRimBrush =
        remember(isLight, colorScheme.primary) {
            Brush.verticalGradient(
                colors =
                    if (isLight) {
                        listOf(
                            Color.White.copy(alpha = 0.90f),
                            colorScheme.primary.copy(alpha = 0.24f),
                        )
                    } else {
                        listOf(
                            Color.White.copy(alpha = 0.28f),
                            colorScheme.primary.copy(alpha = 0.14f),
                        )
                    }
            )
        }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.BottomEnd,
    ) {
        if (showScrim && expanded) {
            Box(
                modifier =
                    Modifier.fillMaxSize()
                        .background(glassColors.scrim.copy(alpha = glassColors.scrim.alpha * 0.55f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onExpandedChange(false) },
                        )
            )
        }

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            CompositionLocalProvider(
                LocalLiquidGlassContainerMode provides LiquidGlassContainerMode.Layered,
            ) {
                menuItems.forEachIndexed { index, item ->
                    val reverseOrder = menuItems.lastIndex - index
                    val delayMs = LiquidMotion.durationMillis(performance, reverseOrder * 32)
                    AnimatedVisibility(
                        visible = expanded,
                        enter =
                            fadeIn(LiquidMotion.tween(performance, 150, delayMillis = delayMs)) +
                                slideInVertically(
                                    animationSpec =
                                        LiquidMotion.spring(
                                            performance,
                                            LiquidMotion.FluidDampingRatio,
                                            LiquidMotion.FluidStiffness,
                                        ),
                                    initialOffsetY = { it / 2 },
                                ) +
                                scaleIn(
                                    initialScale = 0.88f,
                                    transformOrigin = TransformOrigin(1f, 0.5f),
                                    animationSpec = LiquidMotion.spring(performance),
                                ),
                        exit =
                            fadeOut(LiquidMotion.tween(performance, 110)) +
                                slideOutVertically(targetOffsetY = { it / 2 }) +
                                scaleOut(
                                    targetScale = 0.90f,
                                    transformOrigin = TransformOrigin(1f, 0.5f),
                                ),
                    ) {
                        val pillColor =
                            if (item.containerColor.isSpecified) item.containerColor
                            else colorScheme.primary.copy(alpha = if (isLight) 0.14f else 0.22f)
                        val contentColor =
                            if (item.containerColor.isSpecified) {
                                LiquidGlassDefaults.contentColorFor(item.containerColor, colorScheme)
                            } else {
                                glassColors.content
                            }
                        val iconTint =
                            if (item.containerColor.isSpecified) contentColor
                            else if (isLight) blend(colorScheme.onSurface, colorScheme.primary, 0.45f)
                            else colorScheme.primary
                        val highlight = rememberLiquidControlHighlight()
                        val pillShape = Capsule()

                        Row(
                            modifier =
                                Modifier.height(44.dp)
                                    .liquidControlInteractive(
                                        enabled = true,
                                        interactiveHighlight = highlight,
                                        backdrop = effectiveBackdrop,
                                        shape = pillShape,
                                        containerColor = pillColor,
                                        glassRole = LiquidGlassRole.Navigation,
                                        onClick = {
                                            haptics.performLiquidHaptic(LiquidHapticCue.Action)
                                            item.onClick()
                                            if (collapseOnActionClick) onExpandedChange(false)
                                        },
                                    )
                                    .border(0.9.dp, pillRimBrush, pillShape)
                                    .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                tint = iconTint,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = contentColor,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            LiquidFloatingActionButton(
                onClick = { onExpandedChange(!expanded) },
                fabSize = fabSize,
                backdrop = effectiveBackdrop,
                containerColor =
                    if (expanded) colorScheme.primary.copy(alpha = if (isLight) 0.24f else 0.34f)
                    else null,
                shape = RoundedRectangle(triggerCornerRadius),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = if (expanded) "Close menu" else "Open menu",
                    modifier =
                        Modifier.size(fabSize.iconSize).graphicsLayer {
                            rotationZ = iconRotation
                        },
                )
            }
        }
    }
}

/**
 * LiquidFloatingActionButton - Floating Crystal Liquid Glass FAB sharing the exact elevated
 * optical pipeline (`LiquidGlassRole.Navigation`) as `LiquidNavigationBar` and
 * `LiquidFloatingToolbar`: Snell lens refraction, chromatic dispersion, directional specular
 * crystal rim, and Monet-harmonized glass illumination.
 */
@Composable
fun LiquidFloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    visible: Boolean = true,
    expanded: Boolean = true,
    label: (@Composable () -> Unit)? = null,
    backdrop: Backdrop = emptyBackdrop(),
    enabled: Boolean = true,
    containerColor: Color? = null,
    shape: Shape = RoundedRectangle(18.dp),
    content: @Composable () -> Unit,
) {
    LiquidInputNormalization.positive(size, "LiquidFloatingActionButton size")
    val performance = LocalLiquidGlassPerformance.current
    val haptics = LocalHapticFeedback.current
    val interactiveHighlight = rememberLiquidControlHighlight()
    val colorScheme = MaterialTheme.colorScheme
    val glassColors = LiquidGlassTheme.colors
    val isLight = colorScheme.surface.luminance() > 0.5f
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop)

    val fabOffsetY by
        LiquidFloatingActionButtonMotion.animateDpPrimary(
            targetValue = if (visible) 0.dp else 160.dp,
            performance = performance,
            label = "fabOffsetY",
        )
    val fabVisibility by
        LiquidFloatingActionButtonMotion.animateFloat(
            targetValue = if (visible) 1f else 0f,
            performance = performance,
            label = "fabVisibility",
        )
    val horizontalPadding by
        LiquidFloatingActionButtonMotion.animateDpSecondary(
            targetValue = if (label != null && expanded) 18.dp else 0.dp,
            performance = performance,
            label = "fabHorizontalPadding",
        )
    val defaultFabTint =
        colorScheme.primary.copy(alpha = if (isLight) 0.18f else 0.26f)
    val resolvedContainerColor = containerColor ?: defaultFabTint
    val animatedContainerColor by
        LiquidFloatingActionButtonMotion.animateColor(
            targetValue =
                if (enabled) {
                    resolvedContainerColor
                } else {
                    resolvedContainerColor.copy(alpha = resolvedContainerColor.alpha * 0.45f)
                },
            performance = performance,
            label = "fabContainerColor",
        )
    val resolvedContentColor =
        when {
            !enabled -> glassColors.disabledContent
            containerColor != null -> LiquidGlassDefaults.contentColorFor(containerColor, colorScheme)
            isLight -> blend(colorScheme.onSurface, colorScheme.primary, 0.28f)
            else -> colorScheme.onSurface
        }
    val animatedContentColor by
        LiquidFloatingActionButtonMotion.animateColor(
            targetValue = resolvedContentColor,
            performance = performance,
            label = "fabContentColor",
        )

    val crystalRimBrush =
        remember(isLight, enabled, colorScheme.primary) {
            Brush.verticalGradient(
                colors =
                    if (isLight) {
                        listOf(
                            Color.White.copy(alpha = if (enabled) 0.92f else 0.40f),
                            colorScheme.primary.copy(alpha = if (enabled) 0.34f else 0.10f),
                        )
                    } else {
                        listOf(
                            Color.White.copy(alpha = if (enabled) 0.30f else 0.12f),
                            colorScheme.primary.copy(alpha = if (enabled) 0.26f else 0.08f),
                        )
                    }
            )
        }

    Row(
        modifier =
            modifier
                .graphicsLayer {
                    translationY = fabOffsetY.toPx()
                    alpha = fabVisibility
                    scaleX = 0.84f + 0.16f * fabVisibility
                    scaleY = 0.84f + 0.16f * fabVisibility
                }
                .height(size)
                .defaultMinSize(minWidth = size)
                .liquidControlInteractive(
                    enabled = enabled && visible,
                    interactiveHighlight = interactiveHighlight,
                    backdrop = effectiveBackdrop,
                    shape = shape,
                    containerColor = animatedContainerColor,
                    glassRole = LiquidGlassRole.Navigation,
                    onClick = {
                        haptics.performLiquidHaptic(LiquidHapticCue.Action)
                        onClick()
                    },
                )
                .border(0.95.dp, crystalRimBrush, shape)
                .padding(horizontal = horizontalPadding.coerceAtLeast(0.dp)),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalContentColor provides animatedContentColor) {
            ProvideTextStyle(MaterialTheme.typography.labelLarge) {
                content()
                if (label != null) {
                    AnimatedVisibility(
                        visible = expanded,
                        enter =
                            remember(performance) {
                                LiquidFloatingActionButtonMotion.enter(performance)
                            },
                        exit =
                            remember(performance) {
                                LiquidFloatingActionButtonMotion.exit(performance)
                            },
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Spacer(Modifier.width(10.dp))
                            label()
                        }
                    }
                }
            }
        }
    }
}
