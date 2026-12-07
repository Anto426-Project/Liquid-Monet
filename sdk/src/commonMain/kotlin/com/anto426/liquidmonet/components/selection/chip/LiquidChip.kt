package com.anto426.liquidmonet.components.selection.chip

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anto426.liquidmonet.components.buttons.iconbutton.LiquidIconButton
import com.anto426.liquidmonet.components.buttons.iconbutton.LiquidIconButtonVariant
import com.anto426.liquidmonet.components.internal.liquidControlInteractive
import com.anto426.liquidmonet.components.internal.rememberLiquidControlHighlight
import com.anto426.liquidmonet.components.selection.chip.motion.LiquidChipMotion
import com.anto426.liquidmonet.glass.resolveLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.runtime.LiquidGlassQualityTier
import com.anto426.liquidmonet.glass.runtime.LocalLiquidGlassPerformance
import com.anto426.liquidmonet.icons.LiquidIcons
import com.anto426.liquidmonet.theme.LiquidGlassTheme
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.emptyBackdrop
import com.kyant.shapes.Capsule

/**
 * LiquidChip - Radiant Optical Liquid Glass Chip for filters, tags, suggestions, and categories.
 * Features vibrant Monet illumination, dynamic scale spring transitions, and lively liquid bounce.
 */
@Composable
fun LiquidChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    badge: String? = null,
    onCloseClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    shape: Shape = Capsule(),
    backdrop: Backdrop = emptyBackdrop(),
    tint: Color = Color.Unspecified,
    compact: Boolean = false,
    closeContentDescription: String? = "Rimuovi",
) {
    val interactiveHighlight = rememberLiquidControlHighlight()
    val performance = LocalLiquidGlassPerformance.current
    val colorScheme = MaterialTheme.colorScheme
    val glassColors = LiquidGlassTheme.colors

    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop)
    val fluidHost = LocalLiquidChipFluidHost.current
    val chipKey = remember { Any() }

    val activeMonetColor = if (tint.isSpecified) tint else colorScheme.primary

    // Soft liquid cushion pulse when the chip absorbs selection (zero recomposition per frame).
    val selectionCushion = remember { Animatable(1f) }
    var wasSelected by remember { mutableStateOf(selected) }

    if (fluidHost != null) {
        SideEffect {
            fluidHost.updateChipState(
                key = chipKey,
                selected = selected,
                tint = activeMonetColor,
                highlight = if (enabled) interactiveHighlight else null,
                cushion = selectionCushion,
            )
        }
        DisposableEffect(fluidHost, chipKey) {
            onDispose { fluidHost.unregister(chipKey) }
        }
    }

    val sharedDropletOwnsSelection = fluidHost != null && fluidHost.isSingleSelectionActive
    val dropletDrawsBehind = sharedDropletOwnsSelection && fluidHost.usesBehindDroplet

    val targetContentColor =
        if (selected) {
            if (enabled) glassColors.content else glassColors.disabledContent
        } else if (enabled) {
            glassColors.content
        } else {
            glassColors.disabledContent
        }

    val animatedContentColor by
        LiquidChipMotion.animateColor(
            targetValue = targetContentColor,
            performance = performance,
            label = "chipContentColor",
        )

    val isEssential =
        (performance.opticalQualityTier ?: performance.qualityTier) ==
            LiquidGlassQualityTier.MINIMAL
    // When hosted inside a Shared LiquidChipGroup, the water droplet draws behind the chip so we
    // fade out the chip's static fill. Outside a Shared container, each chip owns an opaque scene
    // backdrop so it keeps a softer Monet tint under its label while the water veil glides above.
    val targetContainerColor =
        when {
            dropletDrawsBehind && selected -> Color.Transparent
            sharedDropletOwnsSelection && selected ->
                activeMonetColor.copy(
                    alpha = (if (isEssential) 0.24f else glassColors.selectedContainer.alpha * 0.65f)
                )
            selected ->
                activeMonetColor.copy(
                    alpha = if (isEssential) 0.30f else glassColors.selectedContainer.alpha
                )
            else -> glassColors.neutralContainer
        }
    val animatedContainerColor by
        LiquidChipMotion.animateColor(
            targetValue = targetContainerColor,
            performance = performance,
            label = "chipContainerColor",
        )

    LaunchedEffect(selected, performance.motionScale) {
        if (selected && !wasSelected && performance.motionScale > 0f) {
            selectionCushion.animateTo(
                targetValue = 1.04f,
                animationSpec = spring(dampingRatio = 0.72f, stiffness = 520f),
            )
            selectionCushion.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.62f, stiffness = 260f),
            )
        } else if (!selected && selectionCushion.value != 1f) {
            selectionCushion.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.85f, stiffness = 360f),
            )
        }
        wasSelected = selected
    }

    Row(
        modifier =
            modifier
                .heightIn(min = if (compact) 36.dp else 48.dp)
                .then(
                    if (fluidHost != null) {
                        Modifier.onGloballyPositioned { coords ->
                            fluidHost.updateChipCoordinates(chipKey, coords)
                        }
                    } else {
                        Modifier
                    }
                )
                .graphicsLayer {
                    val s = selectionCushion.value
                    scaleX = s
                    scaleY = s
                }
                .semantics { this.selected = selected }
                .liquidControlInteractive(
                    enabled = enabled,
                    interactiveHighlight = interactiveHighlight,
                    shape = shape,
                    backdrop = effectiveBackdrop,
                    containerColor = animatedContainerColor,
                    onClick = onClick,
                )
                .padding(
                    top = if (compact) 6.dp else 8.dp,
                    bottom = if (compact) 6.dp else 8.dp,
                    start = if (leadingIcon != null) (if (compact) 10.dp else 12.dp) else (if (compact) 12.dp else 14.dp),
                    end =
                        if (onCloseClick != null || trailingIcon != null || badge != null) 8.dp
                        else (if (compact) 12.dp else 14.dp),
                ),
        horizontalArrangement = Arrangement.spacedBy(if (compact) 5.dp else 6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalContentColor provides animatedContentColor) {
            // Leading Icon
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = animatedContentColor.copy(alpha = if (selected) 1f else 0.90f),
                    modifier = Modifier.size(if (compact) 14.dp else 16.dp),
                )
            }

            BasicText(
                text = label,
                style =
                    TextStyle(
                        color = animatedContentColor,
                        fontSize = if (compact) 12.5.sp else 13.5.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    ),
            )

            // Radiant Count / Badge Bubble
            if (badge != null) {
                Box(
                    modifier =
                        Modifier
                            // The parent chip already owns the optical pass. A badge is a tint
                            // layer,
                            // not another piece of glass sampling the same pixels a second time.
                            .background(
                                color =
                                    if (selected) activeMonetColor.copy(alpha = 0.44f)
                                    else
                                        glassColors.neutralContainer.copy(
                                            alpha =
                                                (glassColors.neutralContainer.alpha * 1.8f)
                                                    .coerceAtMost(1f)
                                        ),
                                shape = Capsule(),
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    BasicText(
                        text = badge,
                        style =
                            TextStyle(
                                color = animatedContentColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                    )
                }
            }

            // Close Action with Tactile Bounce
            if (onCloseClick != null) {
                LiquidIconButton(
                    icon = LiquidIcons.Close,
                    contentDescription = closeContentDescription,
                    onClick = onCloseClick,
                    enabled = enabled,
                    size = 20.dp,
                    iconSize = 14.dp,
                    variant = LiquidIconButtonVariant.Ghost,
                    contentColor = animatedContentColor.copy(alpha = 0.75f),
                )
            } else if (trailingIcon != null) {
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = animatedContentColor.copy(alpha = 0.90f),
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}
