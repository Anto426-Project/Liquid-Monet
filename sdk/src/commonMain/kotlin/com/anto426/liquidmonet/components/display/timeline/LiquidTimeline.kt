package com.anto426.liquidmonet.components.display.timeline

import com.anto426.liquidmonet.components.display.timeline.motion.LiquidTimelineMotion

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.anto426.liquidmonet.glass.LiquidGlassRole
import com.anto426.liquidmonet.glass.emptyLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.liquidGlass
import com.anto426.liquidmonet.glass.resolveLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.runtime.LocalLiquidGlassPerformance
import com.anto426.liquidmonet.icons.LiquidIcons
import com.anto426.liquidmonet.motion.LiquidMotion
import com.anto426.liquidmonet.motion.animateLiquidColorAsState
import com.anto426.liquidmonet.motion.animateLiquidFloatAsState
import com.anto426.liquidmonet.theme.LiquidGlassTheme
import com.kyant.backdrop.Backdrop

/** Lifecycle status of a single node inside [LiquidTimeline]. */
enum class LiquidTimelineNodeState {
    Completed,
    Active,
    Pending,
    Error,
}

/** Item descriptor rendered by [LiquidTimeline]. */
@Immutable
data class LiquidTimelineItem(
    val title: String,
    val subtitle: String? = null,
    val timestamp: String? = null,
    val state: LiquidTimelineNodeState = LiquidTimelineNodeState.Pending,
    val icon: ImageVector? = null,
)

/** Step descriptor rendered by [LiquidProgressStepper]. */
@Immutable
data class LiquidProgressStep(
    val label: String,
    val subtitle: String? = null,
)

/** Computes normalized wizard completion progress (`0f..1f`) for [LiquidProgressStepper]. */
fun computeLiquidStepperProgress(currentStep: Int, totalSteps: Int): Float {
    if (totalSteps <= 1) return if (totalSteps == 1) 1f else 0f
    return (currentStep.coerceIn(0, totalSteps - 1).toFloat() / (totalSteps - 1).toFloat()).coerceIn(0f, 1f)
}

/**
 * Vertical refractive timeline with state-colored nodes (Completed, Active, Pending, Error),
 * animated connector rails, timestamps, and optional trailing content slot.
 */
@Composable
fun LiquidTimeline(
    items: List<LiquidTimelineItem>,
    modifier: Modifier = Modifier,
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
    trailingContent: (@Composable (LiquidTimelineItem, Int) -> Unit)? = null,
) {
    if (items.isEmpty()) return
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop)
    val colorScheme = MaterialTheme.colorScheme
    val glassColors = LiquidGlassTheme.colors

    Column(modifier = modifier.fillMaxWidth()) {
        items.forEachIndexed { index, item ->
            val isLast = index == items.lastIndex
            val nodeColor =
                when (item.state) {
                    LiquidTimelineNodeState.Completed -> glassColors.success
                    LiquidTimelineNodeState.Active -> colorScheme.primary
                    LiquidTimelineNodeState.Error -> glassColors.error
                    LiquidTimelineNodeState.Pending -> colorScheme.outlineVariant
                }
            val nodeIcon =
                item.icon
                    ?: when (item.state) {
                        LiquidTimelineNodeState.Completed -> LiquidIcons.Check
                        LiquidTimelineNodeState.Error -> LiquidIcons.Close
                        else -> null
                    }

            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Rail + Node column
                Column(
                    modifier = Modifier.width(28.dp).fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier =
                            Modifier.size(26.dp)
                                .clip(CircleShape)
                                .liquidGlass(
                                    backdrop = effectiveBackdrop,
                                    shape = CircleShape,
                                    role = LiquidGlassRole.Control,
                                    containerColor =
                                        if (item.state == LiquidTimelineNodeState.Pending) {
                                            colorScheme.surfaceContainerHigh
                                        } else {
                                            nodeColor.copy(alpha = 0.90f)
                                        },
                                )
                                .then(
                                    if (item.state == LiquidTimelineNodeState.Active) {
                                        Modifier.border(2.5.dp, colorScheme.primary.copy(alpha = 0.35f), CircleShape)
                                    } else {
                                        Modifier
                                    }
                                ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (nodeIcon != null) {
                            Icon(
                                imageVector = nodeIcon,
                                contentDescription = null,
                                tint =
                                    if (item.state == LiquidTimelineNodeState.Pending) colorScheme.onSurfaceVariant
                                    else Color.White,
                                modifier = Modifier.size(14.dp),
                            )
                        } else if (item.state == LiquidTimelineNodeState.Active) {
                            Box(
                                modifier =
                                    Modifier.size(8.dp).clip(CircleShape).background(Color.White)
                            )
                        }
                    }

                    if (!isLast) {
                        Box(
                            modifier =
                                Modifier.weight(1f)
                                    .padding(vertical = 4.dp)
                                    .width(2.5.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (item.state == LiquidTimelineNodeState.Completed) {
                                            glassColors.success.copy(alpha = 0.55f)
                                        } else {
                                            colorScheme.outlineVariant.copy(alpha = 0.55f)
                                        }
                                    )
                        )
                    }
                }

                // Content column
                Column(
                    modifier =
                        Modifier.weight(1f).padding(bottom = if (isLast) 2.dp else 18.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight =
                                if (item.state == LiquidTimelineNodeState.Active) FontWeight.Bold
                                else FontWeight.SemiBold,
                            color =
                                if (item.state == LiquidTimelineNodeState.Pending) {
                                    colorScheme.onSurfaceVariant
                                } else {
                                    colorScheme.onSurface
                                },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        if (!item.timestamp.isNullOrBlank()) {
                            Text(
                                text = item.timestamp,
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 8.dp),
                            )
                        }
                    }
                    if (!item.subtitle.isNullOrBlank()) {
                        Text(
                            text = item.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                        )
                    }
                    trailingContent?.invoke(item, index)
                }
            }
        }
    }
}

/**
 * Horizontal multi-step progress wizard stepper with animated connector progress bar and clickable
 * step badges.
 */
@Composable
fun LiquidProgressStepper(
    steps: List<LiquidProgressStep>,
    currentStep: Int,
    modifier: Modifier = Modifier,
    onStepClick: ((Int) -> Unit)? = null,
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
) {
    if (steps.isEmpty()) return
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop)
    val performance = LocalLiquidGlassPerformance.current
    val colorScheme = MaterialTheme.colorScheme
    val glassColors = LiquidGlassTheme.colors
    val safeStep = currentStep.coerceIn(0, steps.lastIndex)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Row 1: Evenly spaced circular step nodes connected by animated progress rails
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            steps.forEachIndexed { index, _ ->
                val isCompleted = index < safeStep
                val isCurrent = index == safeStep
                val fill by
                    animateLiquidColorAsState(
                        targetValue =
                            when {
                                isCompleted -> glassColors.success
                                isCurrent -> colorScheme.primary
                                else -> colorScheme.surfaceContainerHigh
                            },
                        animationSpec = LiquidTimelineMotion.nodeColorSpec(performance),
                        label = "stepperNodeColor_$index",
                    )

                Box(
                    modifier =
                        Modifier.size(30.dp)
                            .clip(CircleShape)
                            .then(
                                if (onStepClick != null) Modifier.clickable { onStepClick(index) }
                                else Modifier
                            )
                            .liquidGlass(
                                backdrop = effectiveBackdrop,
                                shape = CircleShape,
                                role = LiquidGlassRole.Control,
                                containerColor = fill,
                            ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isCompleted) {
                        Icon(
                            imageVector = LiquidIcons.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                    } else {
                        Text(
                            text = "${index + 1}",
                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.Bold,
                            color = if (isCurrent) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
                        )
                    }
                }

                if (index < steps.lastIndex) {
                    val connectorProgress by
                        animateLiquidFloatAsState(
                            targetValue = if (index < safeStep) 1f else 0f,
                            animationSpec = LiquidTimelineMotion.connectorSpring(performance),
                            label = "stepperConnector_$index",
                        )
                    Box(
                        modifier =
                            Modifier.weight(1f)
                                .padding(horizontal = 6.dp)
                                .height(3.dp)
                                .clip(CircleShape)
                                .background(colorScheme.outlineVariant.copy(alpha = 0.45f)),
                    ) {
                        Box(
                            modifier =
                                Modifier.fillMaxWidth(connectorProgress)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(glassColors.success)
                        )
                    }
                }
            }
        }

        // Row 2: Evenly weighted labels so they never compress connectors or overlap neighbors
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            steps.forEachIndexed { index, step ->
                val isCompleted = index < safeStep
                val isCurrent = index == safeStep
                Text(
                    text = step.label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                    color = if (isCurrent || isCompleted) colorScheme.onSurface else colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier =
                        Modifier.weight(1f)
                            .then(
                                if (onStepClick != null) Modifier.clickable { onStepClick(index) }
                                else Modifier
                            )
                            .padding(horizontal = 2.dp),
                )
            }
        }
    }
}
