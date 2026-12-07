package com.anto426.liquidmonet.components.buttons.splitbutton

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.anto426.liquidmonet.components.buttons.button.LiquidButtonSize
import com.anto426.liquidmonet.components.buttons.button.LiquidButtonVariant
import com.anto426.liquidmonet.components.internal.LiquidHapticCue
import com.anto426.liquidmonet.components.internal.liquidControlInteractive
import com.anto426.liquidmonet.components.internal.performLiquidHaptic
import com.anto426.liquidmonet.components.internal.rememberLiquidControlHighlight
import com.anto426.liquidmonet.components.menu.dropdownmenu.LiquidDropdownMenu
import com.anto426.liquidmonet.glass.LiquidGlassAppearance
import com.anto426.liquidmonet.glass.emptyLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.overlay.LiquidGlassDropdownPlacement
import com.anto426.liquidmonet.glass.overlay.liquidGlassOverlayAnchor
import com.anto426.liquidmonet.glass.overlay.rememberLiquidGlassOverlayAnchorState
import com.anto426.liquidmonet.glass.resolveLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.runtime.LiquidGlassQualityTier
import com.anto426.liquidmonet.glass.runtime.LocalLiquidGlassPerformance
import com.anto426.liquidmonet.icons.LiquidIcons
import com.anto426.liquidmonet.motion.LiquidMotion
import com.anto426.liquidmonet.motion.animateLiquidColorAsState
import com.anto426.liquidmonet.motion.animateLiquidDpAsState
import com.anto426.liquidmonet.motion.animateLiquidFloatAsState
import com.anto426.liquidmonet.theme.LiquidGlassTheme
import com.kyant.backdrop.Backdrop

/**
 * Liquid Monet split button combining a primary optical glass action with a connected chevron
 * trigger that opens an anchored [LiquidDropdownMenu]. Shares exact variant semantics with
 * `LiquidButton` while blooming its trailing trigger into a circular glass orb when expanded.
 */
@Composable
fun LiquidSplitButton(
    text: String,
    onPrimaryClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    variant: LiquidButtonVariant = LiquidButtonVariant.Primary,
    size: LiquidButtonSize = LiquidButtonSize.Medium,
    enabled: Boolean = true,
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
    menuPlacement: LiquidGlassDropdownPlacement = LiquidGlassDropdownPlacement.BelowEnd,
    appearance: LiquidGlassAppearance = LiquidGlassAppearance.Default,
    dropdownContent: @Composable ColumnScope.(dismiss: () -> Unit) -> Unit,
) {
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop)
    val performance = LocalLiquidGlassPerformance.current
    val haptics = LocalHapticFeedback.current
    val colorScheme = MaterialTheme.colorScheme
    val glassColors = LiquidGlassTheme.colors
    val isLight = colorScheme.surface.luminance() > 0.5f
    val isEssential =
        (performance.opticalQualityTier ?: performance.qualityTier) == LiquidGlassQualityTier.MINIMAL
    var menuExpanded by remember { mutableStateOf(false) }
    val anchorState = rememberLiquidGlassOverlayAnchorState()

    val height =
        when (size) {
            LiquidButtonSize.Small -> 40.dp
            LiquidButtonSize.Medium -> 48.dp
            LiquidButtonSize.Large -> 56.dp
        }
    val outerRadius = height / 2f
    val springSpec =
        remember(performance) {
            LiquidMotion.spring<Float>(
                performance,
                LiquidMotion.SnappyDampingRatio,
                LiquidMotion.SnappyStiffness,
            )
        }
    val leadingInnerRadius by
        animateLiquidDpAsState(
            targetValue = if (menuExpanded) 10.dp else 6.dp,
            animationSpec =
                remember(performance) {
                    LiquidMotion.spring(
                        performance,
                        LiquidMotion.SnappyDampingRatio,
                        LiquidMotion.SnappyStiffness,
                    )
                },
            label = "splitButtonLeadingInnerRadius",
        )
    // Material 3 Expressive: trailing trigger blooms into a full circular glass orb while expanded.
    val trailingInnerRadius by
        animateLiquidDpAsState(
            targetValue = if (menuExpanded) outerRadius else 6.dp,
            animationSpec =
                remember(performance) {
                    LiquidMotion.spring(
                        performance,
                        LiquidMotion.SnappyDampingRatio,
                        LiquidMotion.SnappyStiffness,
                    )
                },
            label = "splitButtonTrailingInnerRadius",
        )
    val chevronRotation by
        animateLiquidFloatAsState(
            targetValue = if (menuExpanded) 180f else 0f,
            animationSpec = springSpec,
            label = "splitButtonChevronRotation",
        )

    // Canonical LiquidButton variant tinting so SplitButton sits seamlessly beside LiquidButton.
    val baseTint =
        when (variant) {
            LiquidButtonVariant.Primary -> glassColors.accentContainer
            LiquidButtonVariant.Secondary ->
                colorScheme.secondary.copy(alpha = glassColors.accentContainer.alpha * 0.72f)
            LiquidButtonVariant.Tonal ->
                colorScheme.tertiary.copy(alpha = glassColors.accentContainer.alpha * 0.80f)
            LiquidButtonVariant.Glass ->
                if (isEssential) glassColors.neutralContainer else Color.Transparent
            LiquidButtonVariant.Outlined,
            LiquidButtonVariant.Text -> Color.Transparent
        }

    val targetPrimaryTint = if (enabled) baseTint else baseTint.copy(alpha = baseTint.alpha * 0.45f)
    val targetTrailingTint =
        when {
            !enabled -> baseTint.copy(alpha = baseTint.alpha * 0.45f)
            menuExpanded -> glassColors.selectedContainer
            else -> baseTint
        }

    val colorSpec =
        remember(performance) {
            LiquidMotion.tween<Color>(
                performance,
                LiquidMotion.FastDurationMillis,
                LiquidMotion.EmphasizedDecelerate,
            )
        }
    val primaryContainerColor by
        animateLiquidColorAsState(
            targetValue = targetPrimaryTint,
            animationSpec = colorSpec,
            label = "splitPrimaryContainer",
        )
    val trailingContainerColor by
        animateLiquidColorAsState(
            targetValue = targetTrailingTint,
            animationSpec = colorSpec,
            label = "splitTrailingContainer",
        )

    val targetContentColor =
        (when (variant) {
                LiquidButtonVariant.Outlined,
                LiquidButtonVariant.Text -> colorScheme.primary
                LiquidButtonVariant.Primary,
                LiquidButtonVariant.Secondary,
                LiquidButtonVariant.Tonal,
                LiquidButtonVariant.Glass -> glassColors.content
            })
            .let { if (enabled) it else glassColors.disabledContent }
    val animatedContentColor by
        animateLiquidColorAsState(
            targetValue = targetContentColor,
            animationSpec = colorSpec,
            label = "splitContentColor",
        )

    val outlinedBorder =
        if (variant == LiquidButtonVariant.Outlined) {
            BorderStroke(
                width = 1.dp,
                color =
                    if (enabled) glassColors.focusIndicator
                    else glassColors.outline.copy(alpha = 0.45f),
            )
        } else {
            null
        }
    val specularRimBrush =
        remember(isLight, enabled, menuExpanded, variant, colorScheme.primary) {
            val accentAlpha = if (menuExpanded) 0.42f else 0.18f
            Brush.verticalGradient(
                colors =
                    if (isLight) {
                        listOf(
                            Color.White.copy(alpha = if (enabled) 0.84f else 0.35f),
                            colorScheme.primary.copy(alpha = if (enabled) accentAlpha else 0.08f),
                        )
                    } else {
                        listOf(
                            Color.White.copy(alpha = if (enabled) 0.24f else 0.10f),
                            colorScheme.primary.copy(alpha = if (enabled) accentAlpha * 0.7f else 0.05f),
                        )
                    }
            )
        }
    val drawCrystalRim = variant != LiquidButtonVariant.Outlined && variant != LiquidButtonVariant.Text

    val primaryShape =
        RoundedCornerShape(
            topStart = outerRadius,
            bottomStart = outerRadius,
            topEnd = leadingInnerRadius,
            bottomEnd = leadingInnerRadius,
        )
    val secondaryShape =
        RoundedCornerShape(
            topStart = trailingInnerRadius,
            bottomStart = trailingInnerRadius,
            topEnd = outerRadius,
            bottomEnd = outerRadius,
        )

    val primaryHighlight = rememberLiquidControlHighlight()
    val secondaryHighlight = rememberLiquidControlHighlight()
    val contentAlpha = if (enabled) 1f else 0.54f

    Box(modifier = modifier.liquidGlassOverlayAnchor(anchorState)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CompositionLocalProvider(LocalContentColor provides animatedContentColor) {
                Row(
                    modifier =
                        Modifier.height(height)
                            .liquidControlInteractive(
                                enabled = enabled,
                                interactiveHighlight = primaryHighlight,
                                backdrop = effectiveBackdrop,
                                shape = primaryShape,
                                containerColor = primaryContainerColor,
                                appearance = appearance,
                                onClick = {
                                    haptics.performLiquidHaptic(LiquidHapticCue.Action)
                                    onPrimaryClick()
                                },
                            )
                            .then(
                                when {
                                    outlinedBorder != null -> Modifier.border(outlinedBorder, primaryShape)
                                    drawCrystalRim -> Modifier.border(0.85.dp, specularRimBrush, primaryShape)
                                    else -> Modifier
                                }
                            )
                            .padding(
                                start = if (size == LiquidButtonSize.Small) 14.dp else 18.dp,
                                end = if (size == LiquidButtonSize.Small) 12.dp else 14.dp,
                            )
                            .graphicsLayer { alpha = contentAlpha },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (leadingIcon != null) {
                        Icon(
                            imageVector = leadingIcon,
                            contentDescription = null,
                            modifier = Modifier.size(if (size == LiquidButtonSize.Small) 16.dp else 18.dp),
                        )
                    }
                    Text(
                        text = text,
                        style =
                            when (size) {
                                LiquidButtonSize.Small -> MaterialTheme.typography.labelMedium
                                LiquidButtonSize.Medium -> MaterialTheme.typography.labelLarge
                                LiquidButtonSize.Large -> MaterialTheme.typography.titleSmall
                            },
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Box(
                    modifier =
                        Modifier.height(height)
                            .defaultMinSize(minWidth = height)
                            .liquidControlInteractive(
                                enabled = enabled,
                                interactiveHighlight = secondaryHighlight,
                                backdrop = effectiveBackdrop,
                                shape = secondaryShape,
                                containerColor = trailingContainerColor,
                                appearance = appearance,
                                onClick = {
                                    haptics.performLiquidHaptic(LiquidHapticCue.Selection)
                                    menuExpanded = !menuExpanded
                                },
                            )
                            .then(
                                when {
                                    outlinedBorder != null -> Modifier.border(outlinedBorder, secondaryShape)
                                    drawCrystalRim -> Modifier.border(0.85.dp, specularRimBrush, secondaryShape)
                                    else -> Modifier
                                }
                            )
                            .padding(horizontal = 10.dp)
                            .graphicsLayer { alpha = contentAlpha },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = LiquidIcons.KeyboardArrowDown,
                        contentDescription = null,
                        modifier =
                            Modifier.size(if (size == LiquidButtonSize.Small) 18.dp else 20.dp)
                                .graphicsLayer {
                                    rotationZ = chevronRotation
                                },
                    )
                }
            }
        }

        LiquidDropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            anchorState = anchorState,
            placement = menuPlacement,
            offset = DpOffset(0.dp, 8.dp),
            backdrop = effectiveBackdrop,
        ) {
            dropdownContent { menuExpanded = false }
        }
    }
}
