package com.anto426.liquidmonet.components.inputs.taginput

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anto426.liquidmonet.components.buttons.iconbutton.LiquidIconButton
import com.anto426.liquidmonet.components.buttons.iconbutton.LiquidIconButtonVariant
import com.anto426.liquidmonet.components.cards.card.LiquidCard
import com.anto426.liquidmonet.components.inputs.taginput.motion.LiquidTagInputMotion
import com.anto426.liquidmonet.components.interaction.liquidClickable
import com.anto426.liquidmonet.components.internal.LiquidHapticCue
import com.anto426.liquidmonet.components.internal.LiquidInputNormalization
import com.anto426.liquidmonet.components.internal.performLiquidHaptic
import com.anto426.liquidmonet.glass.LiquidGlassBackdropPolicy
import com.anto426.liquidmonet.glass.LiquidGlassLegibility
import com.anto426.liquidmonet.glass.LocalLiquidGlassLegibility
import com.anto426.liquidmonet.glass.emptyLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.resolveLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.runtime.LocalLiquidGlassPerformance
import com.anto426.liquidmonet.icons.LiquidIcons
import com.anto426.liquidmonet.theme.LiquidGlassTheme
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.Capsule
import com.kyant.shapes.RoundedRectangle

/** Pure normalization and deduplication helpers for [LiquidTagInput]. */
internal object LiquidTagInputMath {
    fun addTag(
        existing: List<String>,
        rawCandidate: String,
        maxTags: Int?,
        allowDuplicates: Boolean = false,
    ): List<String> {
        val cleaned = rawCandidate.trim()
        if (cleaned.isEmpty()) return existing
        if (maxTags != null && existing.size >= maxTags) return existing
        if (!allowDuplicates && existing.any { it.equals(cleaned, ignoreCase = true) }) {
            return existing
        }
        return existing + cleaned
    }

    fun removeTag(existing: List<String>, tag: String): List<String> =
        existing.filterNot { it == tag }

    fun splitCompletedTokens(draft: String): Pair<List<String>, String> {
        if (!draft.contains(',') && !draft.contains('\n')) return emptyList<String>() to draft
        val parts = draft.split(',', '\n')
        val completed = parts.dropLast(1).map(String::trim).filter(String::isNotEmpty)
        val remainder = parts.last()
        return completed to remainder
    }
}

/**
 * LiquidTagInput - Multi-token Liquid Glass tag input built with [LiquidCard], compact capsule
 * tag pills, comma/enter submission, case-insensitive deduplication, optional max limit, and
 * sleek quick-suggestion pills.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LiquidTagInput(
    tags: List<String>,
    onTagsChange: (List<String>) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String = "Aggiungi tag...",
    suggestions: List<String> = emptyList(),
    maxTags: Int? = null,
    allowDuplicates: Boolean = false,
    enabled: Boolean = true,
    shape: Shape = RoundedRectangle(20.dp),
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
    backdropPolicy: LiquidGlassBackdropPolicy = LiquidGlassBackdropPolicy.SceneFirst,
    legibility: LiquidGlassLegibility = LocalLiquidGlassLegibility.current,
    addTagContentDescription: String? = "Aggiungi tag",
) {
    maxTags?.let { LiquidInputNormalization.positive(it, "LiquidTagInput maxTags") }

    val performance = LocalLiquidGlassPerformance.current
    val colorScheme = MaterialTheme.colorScheme
    val glassColors = LiquidGlassTheme.colors
    val haptic = LocalHapticFeedback.current
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop, policy = backdropPolicy)
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val draftState = rememberTextFieldState()
    val latestTags by rememberUpdatedState(tags)
    val latestOnTagsChange by rememberUpdatedState(onTagsChange)

    val canAddMore = enabled && (maxTags == null || tags.size < maxTags)
    val borderColor by
        LiquidTagInputMotion.animateColor(
            targetValue =
                if (isFocused) glassColors.focusIndicator
                else glassColors.outline.copy(alpha = 0.55f),
            performance = performance,
            label = "tagInputBorderColor",
        )

    fun commitDraft(text: String = draftState.text.toString()) {
        val updated =
            LiquidTagInputMath.addTag(
                existing = latestTags,
                rawCandidate = text,
                maxTags = maxTags,
                allowDuplicates = allowDuplicates,
            )
        if (updated != latestTags) {
            haptic.performLiquidHaptic(LiquidHapticCue.Selection)
            latestOnTagsChange(updated)
        }
        draftState.setTextAndPlaceCursorAtEnd("")
    }

    LaunchedEffect(draftState, maxTags, allowDuplicates) {
        snapshotFlow { draftState.text.toString() }.collect { incoming ->
            val (completed, remainder) = LiquidTagInputMath.splitCompletedTokens(incoming)
            if (completed.isNotEmpty()) {
                var next = latestTags
                completed.forEach { token ->
                    next =
                        LiquidTagInputMath.addTag(
                            existing = next,
                            rawCandidate = token,
                            maxTags = maxTags,
                            allowDuplicates = allowDuplicates,
                        )
                }
                if (next != latestTags) {
                    haptic.performLiquidHaptic(LiquidHapticCue.Selection)
                    latestOnTagsChange(next)
                }
                if (draftState.text.toString() != remainder) {
                    draftState.setTextAndPlaceCursorAtEnd(remainder)
                }
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (!label.isNullOrBlank() || maxTags != null) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!label.isNullOrBlank()) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = glassColors.content,
                    )
                }
                if (maxTags != null) {
                    Text(
                        text = "${tags.size} / $maxTags",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.SemiBold,
                        color = glassColors.secondaryContent,
                    )
                }
            }
        }

        LiquidCard(
            modifier = Modifier.fillMaxWidth(),
            backdrop = effectiveBackdrop,
            backdropPolicy = backdropPolicy,
            legibility = legibility,
            shape = shape,
            border = BorderStroke(if (isFocused) 1.5.dp else 1.dp, borderColor),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (tags.isNotEmpty()) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        tags.forEach { tag ->
                            CompactTagPill(
                                text = tag,
                                enabled = enabled,
                                onRemove =
                                    if (enabled) {
                                        {
                                            haptic.performLiquidHaptic(LiquidHapticCue.Selection)
                                            onTagsChange(LiquidTagInputMath.removeTag(tags, tag))
                                        }
                                    } else {
                                        null
                                    },
                            )
                        }
                    }
                }

                if (canAddMore) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            if (draftState.text.isEmpty()) {
                                Text(
                                    text = placeholder,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = glassColors.secondaryContent.copy(alpha = 0.72f),
                                )
                            }
                            BasicTextField(
                                state = draftState,
                                modifier = Modifier.fillMaxWidth(),
                                enabled = canAddMore,
                                lineLimits = TextFieldLineLimits.SingleLine,
                                interactionSource = interactionSource,
                                textStyle =
                                    TextStyle(
                                        color = glassColors.content,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                    ),
                                cursorBrush = SolidColor(colorScheme.primary),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                onKeyboardAction = KeyboardActionHandler { commitDraft() },
                            )
                        }

                        if (draftState.text.isNotBlank()) {
                            LiquidIconButton(
                                icon = LiquidIcons.Add,
                                contentDescription = addTagContentDescription,
                                onClick = { commitDraft() },
                                size = 30.dp,
                                iconSize = 16.dp,
                                variant = LiquidIconButtonVariant.Standard,
                                backdrop = effectiveBackdrop,
                            )
                        }
                    }
                }
            }
        }

        val availableSuggestions =
            remember(suggestions, tags, allowDuplicates) {
                if (allowDuplicates) suggestions
                else suggestions.filter { candidate ->
                    tags.none { it.equals(candidate, ignoreCase = true) }
                }
            }
        if (availableSuggestions.isNotEmpty() && canAddMore) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                availableSuggestions.forEach { suggestion ->
                    CompactSuggestionPill(
                        text = suggestion,
                        enabled = canAddMore,
                        onClick = { commitDraft(suggestion) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactTagPill(
    text: String,
    enabled: Boolean,
    onRemove: (() -> Unit)?,
) {
    val colorScheme = MaterialTheme.colorScheme
    val pillShape = Capsule()
    Row(
        modifier =
            Modifier.height(30.dp)
                .clip(pillShape)
                .background(colorScheme.primaryContainer.copy(alpha = if (enabled) 0.85f else 0.45f))
                .border(1.dp, colorScheme.primary.copy(alpha = 0.22f), pillShape)
                .padding(start = 11.dp, end = if (onRemove != null) 5.dp else 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = colorScheme.onPrimaryContainer,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (onRemove != null) {
            Box(
                modifier =
                    Modifier.size(20.dp)
                        .clip(CircleShape)
                        .background(colorScheme.primary.copy(alpha = 0.14f))
                        .clickable(role = Role.Button, onClick = onRemove),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = LiquidIcons.Close,
                    contentDescription = "Rimuovi $text",
                    tint = colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(12.dp),
                )
            }
        }
    }
}

@Composable
private fun CompactSuggestionPill(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val pillShape = Capsule()
    Row(
        modifier =
            Modifier.height(30.dp)
                .clip(pillShape)
                .background(colorScheme.surfaceContainerHigh.copy(alpha = 0.72f))
                .border(1.dp, colorScheme.outlineVariant.copy(alpha = 0.65f), pillShape)
                .liquidClickable(shape = pillShape, enabled = enabled, onClick = onClick)
                .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = LiquidIcons.Add,
            contentDescription = null,
            tint = colorScheme.primary,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
