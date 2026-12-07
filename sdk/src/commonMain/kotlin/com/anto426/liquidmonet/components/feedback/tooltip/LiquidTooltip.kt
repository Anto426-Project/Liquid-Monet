package com.anto426.liquidmonet.components.feedback.tooltip

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.anto426.liquidmonet.components.buttons.button.LiquidButton
import com.anto426.liquidmonet.components.buttons.button.LiquidButtonSize
import com.anto426.liquidmonet.components.buttons.button.LiquidButtonVariant
import com.anto426.liquidmonet.components.feedback.tooltip.motion.LiquidTooltipMotion
import com.anto426.liquidmonet.components.menu.contextmenu.LiquidPopover
import com.anto426.liquidmonet.glass.LiquidGlassContainerMode
import com.anto426.liquidmonet.glass.LiquidGlassLegibility
import com.anto426.liquidmonet.glass.LiquidGlassRole
import com.anto426.liquidmonet.glass.LocalLiquidGlassContainerMode
import com.anto426.liquidmonet.glass.emptyLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.liquidGlass
import com.anto426.liquidmonet.glass.overlay.LiquidGlassDropdownPlacement
import com.anto426.liquidmonet.glass.overlay.liquidGlassOverlayAnchor
import com.anto426.liquidmonet.glass.overlay.rememberLiquidGlassOverlayAnchorState
import com.anto426.liquidmonet.glass.resolveLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.runtime.LocalLiquidGlassPerformance
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.Capsule
import kotlinx.coroutines.delay

/**
 * Unified Liquid Glass tooltip.
 *
 * Compact overload: triggers a brief frosted capsule pill on long-press.
 */
@Composable
fun LiquidTooltip(
    tooltip: String,
    modifier: Modifier = Modifier,
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
    content: @Composable () -> Unit,
) {
    val performance = LocalLiquidGlassPerformance.current
    var showTooltip by remember { mutableStateOf(false) }

    val colorScheme = MaterialTheme.colorScheme
    val contentColor = colorScheme.onSurface
    val shape = Capsule()
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop)

    Box(
        modifier =
            modifier.pointerInput(Unit) {
                detectTapGestures(onLongPress = { showTooltip = true })
            }
    ) {
        content()

        if (showTooltip) {
            LaunchedEffect(Unit) {
                delay(2200)
                showTooltip = false
            }

            Popup(
                alignment = Alignment.TopCenter,
                offset = IntOffset(0, -60),
                onDismissRequest = { showTooltip = false },
                properties = PopupProperties(focusable = false),
            ) {
                AnimatedVisibility(
                    visible = showTooltip,
                    enter = remember(performance) { LiquidTooltipMotion.enter(performance) },
                    exit = remember(performance) { LiquidTooltipMotion.exit(performance) },
                ) {
                    CompositionLocalProvider(
                        LocalLiquidGlassContainerMode provides LiquidGlassContainerMode.Layered,
                    ) {
                        Box(
                            modifier =
                                Modifier.liquidGlass(
                                        backdrop = effectiveBackdrop,
                                        shape = shape,
                                        role = LiquidGlassRole.Control,
                                        legibility = LiquidGlassLegibility.Frosted,
                                    )
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            BasicText(
                                text = tooltip,
                                style =
                                    TextStyle(
                                        color = contentColor,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                    ),
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Unified Liquid Glass tooltip — Rich overload anchored over the live scene via [LiquidPopover]
 * with title, multi-line description, and optional contextual action button.
 */
@Composable
fun LiquidTooltip(
    title: String,
    description: String,
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    placement: LiquidGlassDropdownPlacement = LiquidGlassDropdownPlacement.AboveStart,
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
    content: @Composable () -> Unit,
) {
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop)
    val colorScheme = MaterialTheme.colorScheme
    val anchorState = rememberLiquidGlassOverlayAnchorState()

    Box(modifier = modifier.liquidGlassOverlayAnchor(anchorState)) {
        content()

        LiquidPopover(
            expanded = expanded,
            onDismissRequest = onDismissRequest,
            anchorState = anchorState,
            placement = placement,
            offset = DpOffset(0.dp, 8.dp),
            minWidth = 220.dp,
            maxWidth = 300.dp,
            backdrop = effectiveBackdrop,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
            )
            if (!actionLabel.isNullOrBlank() && onActionClick != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LiquidButton(
                        text = actionLabel,
                        onClick = {
                            onActionClick()
                            onDismissRequest()
                        },
                        variant = LiquidButtonVariant.Tonal,
                        size = LiquidButtonSize.Small,
                        backdrop = effectiveBackdrop,
                    )
                }
            }
        }
    }
}

@Deprecated(
    message = "Use unified LiquidTooltip(tooltip = ...) instead.",
    replaceWith = ReplaceWith("LiquidTooltip(tooltip, modifier, backdrop, content)"),
)
@Composable
fun LiquidTooltipBox(
    tooltip: String,
    modifier: Modifier = Modifier,
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
    content: @Composable () -> Unit,
) {
    LiquidTooltip(
        tooltip = tooltip,
        modifier = modifier,
        backdrop = backdrop,
        content = content,
    )
}
