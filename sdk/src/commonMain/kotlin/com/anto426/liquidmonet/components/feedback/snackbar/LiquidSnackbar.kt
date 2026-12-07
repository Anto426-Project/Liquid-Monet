package com.anto426.liquidmonet.components.feedback.snackbar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.anto426.liquidmonet.components.buttons.button.LiquidButton
import com.anto426.liquidmonet.components.buttons.button.LiquidButtonSize
import com.anto426.liquidmonet.components.buttons.button.LiquidButtonVariant
import com.anto426.liquidmonet.components.buttons.iconbutton.LiquidIconButton
import com.anto426.liquidmonet.components.buttons.iconbutton.LiquidIconButtonVariant
import com.anto426.liquidmonet.components.cards.card.LiquidCard
import com.anto426.liquidmonet.components.display.iconcontainer.liquidIconContainer
import com.anto426.liquidmonet.components.feedback.snackbar.motion.LiquidSnackbarMotion
import com.anto426.liquidmonet.glass.LiquidGlassBackdropPolicy
import com.anto426.liquidmonet.glass.LiquidGlassContainerMode
import com.anto426.liquidmonet.glass.LiquidGlassLegibility
import com.anto426.liquidmonet.glass.LocalLiquidGlassContainerMode
import com.anto426.liquidmonet.glass.emptyLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.resolveLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.runtime.LocalLiquidGlassPerformance
import com.anto426.liquidmonet.icons.LiquidIcons
import com.anto426.liquidmonet.motion.LiquidFloatMotion
import com.anto426.liquidmonet.theme.LiquidGlassTheme
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.RoundedRectangle
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

enum class LiquidSnackbarType {
    Info,
    Success,
    Warning,
    Error,
}

/**
 * LiquidSnackbar - Floating refractive notification bar built from SDK primitives ([LiquidCard],
 * [liquidIconContainer], [LiquidButton], and [LiquidIconButton]) with swipe-to-dismiss physics.
 */
@Composable
fun LiquidSnackbar(
    message: String,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    type: LiquidSnackbarType = LiquidSnackbarType.Info,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
    backdropPolicy: LiquidGlassBackdropPolicy = LiquidGlassBackdropPolicy.SceneFirst,
    dismissContentDescription: String? = "Chiudi",
    outerPadding: PaddingValues = PaddingValues(0.dp),
) {
    val performance = LocalLiquidGlassPerformance.current
    val offsetX = remember { LiquidFloatMotion(0f) }
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current
    val dismissThresholdPx = with(density) { 96.dp.toPx() }

    val colorScheme = MaterialTheme.colorScheme
    val glassColors = LiquidGlassTheme.colors
    val isLight = colorScheme.surface.luminance() > 0.5f
    val icon: ImageVector =
        when (type) {
            LiquidSnackbarType.Info -> LiquidIcons.Info
            LiquidSnackbarType.Success -> LiquidIcons.Check
            LiquidSnackbarType.Warning -> LiquidIcons.Warning
            LiquidSnackbarType.Error -> LiquidIcons.Close
        }
    val accentColor =
        when (type) {
            LiquidSnackbarType.Info -> colorScheme.primary
            LiquidSnackbarType.Success -> glassColors.success
            LiquidSnackbarType.Warning -> glassColors.warning
            LiquidSnackbarType.Error -> glassColors.error
        }

    val shape = remember { RoundedRectangle(22.dp) }
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop, policy = backdropPolicy)

    AnimatedVisibility(
        visible = visible,
        enter = remember(performance) { LiquidSnackbarMotion.enter(performance) },
        exit = remember(performance) { LiquidSnackbarMotion.exit(performance) },
        modifier = modifier,
    ) {
        Box(
            modifier =
                Modifier.fillMaxWidth()
                    .padding(outerPadding)
                    .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                    .graphicsLayer {
                        rotationZ =
                            (offsetX.value / with(density) { 40.dp.toPx() }).coerceIn(-2.5f, 2.5f)
                        alpha =
                            1f -
                                (abs(offsetX.value) / with(density) { 320.dp.toPx() }).coerceIn(
                                    0f,
                                    0.45f,
                                )
                    }
                    .draggable(
                        orientation = Orientation.Horizontal,
                        state =
                            rememberDraggableState { delta ->
                                coroutineScope.launch {
                                    offsetX.snapTo(offsetX.value + delta)
                                }
                            },
                        enabled = onDismiss != null,
                        onDragStopped = {
                            if (abs(offsetX.value) > dismissThresholdPx) {
                                onDismiss?.invoke()
                            }
                            offsetX.animateTo(
                                targetValue = 0f,
                                animationSpec = LiquidSnackbarMotion.returnSpring(performance),
                            )
                        },
                    ),
        ) {
            CompositionLocalProvider(
                LocalLiquidGlassContainerMode provides LiquidGlassContainerMode.Layered,
            ) {
                LiquidCard(
                    modifier = Modifier.fillMaxWidth(),
                    backdrop = effectiveBackdrop,
                    backdropPolicy = backdropPolicy,
                    legibility = LiquidGlassLegibility.Frosted,
                    shape = shape,
                    border =
                        BorderStroke(
                            width = 1.dp,
                            color = accentColor.copy(alpha = if (isLight) 0.28f else 0.36f),
                        ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier =
                                Modifier.liquidIconContainer(
                                    containerSize = 36.dp,
                                    iconSize = 18.dp,
                                    containerColor = accentColor.copy(alpha = 0.16f),
                                    shape = RoundedRectangle(12.dp),
                                ),
                        )

                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )

                        if (actionLabel != null && onActionClick != null) {
                            LiquidButton(
                                text = actionLabel,
                                onClick = onActionClick,
                                variant = LiquidButtonVariant.Tonal,
                                size = LiquidButtonSize.Small,
                                containerColor = accentColor.copy(alpha = 0.16f),
                                contentColor = accentColor,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                minimumHeight = 34.dp,
                                backdrop = effectiveBackdrop,
                            )
                        }

                        if (onDismiss != null) {
                            LiquidIconButton(
                                icon = LiquidIcons.Close,
                                contentDescription = dismissContentDescription,
                                onClick = onDismiss,
                                size = 32.dp,
                                iconSize = 16.dp,
                                variant = LiquidIconButtonVariant.Ghost,
                                contentColor = colorScheme.onSurfaceVariant,
                                backdrop = effectiveBackdrop,
                            )
                        }
                    }
                }
            }
        }
    }
}
