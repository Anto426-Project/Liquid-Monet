package com.anto426.liquidmonet.components.selection.chip

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.ScrollAxisRange
import androidx.compose.ui.semantics.horizontalScrollAxisRange
import androidx.compose.ui.semantics.scrollBy
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import com.anto426.liquidmonet.icons.LiquidIcons
import kotlinx.coroutines.launch

/** Layout arrangement supported by [LiquidChipGroup]. */
enum class LiquidChipGroupLayout {
    /** Wraps chips across multiple rows using a `FlowRow`. */
    Flow,

    /** Places chips in a single horizontally scrollable strip with optional edge-to-edge bleed. */
    HorizontalScroll,
}

/**
 * Expands a child's horizontal bounds beyond a padded parent column by [horizontalPadding] on both
 * sides so horizontally scrolling strips reach screen edges without clipping glass shadows.
 */
fun Modifier.fullBleedHorizontal(horizontalPadding: Dp = 18.dp): Modifier =
    layout { measurable, constraints ->
        val extraPx = horizontalPadding.roundToPx()
        val expandedConstraints =
            if (constraints.hasBoundedWidth) {
                constraints.offset(horizontal = extraPx * 2)
            } else {
                constraints
            }
        val placeable = measurable.measure(expandedConstraints)
        val reportedWidth = (placeable.width - extraPx * 2).coerceAtLeast(constraints.minWidth)
        layout(reportedWidth, placeable.height) {
            placeable.placeRelative(x = -extraPx, y = 0)
        }
    }

/**
 * Structured [LiquidChipGroup] that provides built-in [LiquidChipGroupLayout.Flow] or
 * [LiquidChipGroupLayout.HorizontalScroll] layout while coordinating the shared liquid droplet.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LiquidChipGroup(
    layout: LiquidChipGroupLayout,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
    horizontalPadding: Dp = 18.dp,
    itemSpacing: Dp = 8.dp,
    verticalSpacing: Dp = 8.dp,
    maxItemsInEachRow: Int = Int.MAX_VALUE,
    clipToBounds: Boolean = false,
    fullBleed: Boolean = !clipToBounds,
    scrollState: ScrollState = rememberScrollState(),
    content: @Composable () -> Unit,
) {
    when (layout) {
        LiquidChipGroupLayout.Flow -> {
            require(maxItemsInEachRow > 0) { "maxItemsInEachRow must be greater than zero" }
            LiquidChipGroup(modifier = modifier, tint = tint) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(itemSpacing),
                    verticalArrangement = Arrangement.spacedBy(verticalSpacing),
                    maxItemsInEachRow = maxItemsInEachRow,
                ) {
                    content()
                }
            }
        }
        LiquidChipGroupLayout.HorizontalScroll -> {
            val coroutineScope = rememberCoroutineScope()
            val containerModifier =
                modifier
                    .fillMaxWidth()
                    .then(if (fullBleed) Modifier.fullBleedHorizontal(horizontalPadding) else Modifier)
                    .then(if (clipToBounds) Modifier.clipToBounds() else Modifier.graphicsLayer(clip = false))

            Box(modifier = containerModifier) {
                Row(
                    modifier =
                        Modifier.fillMaxWidth()
                            .semantics {
                                horizontalScrollAxisRange =
                                    ScrollAxisRange(
                                        value = { scrollState.value.toFloat() },
                                        maxValue = { scrollState.maxValue.toFloat() },
                                    )
                                scrollBy { x, _ ->
                                    coroutineScope.launch {
                                        val target =
                                            (scrollState.value + x.toInt()).coerceIn(0, scrollState.maxValue)
                                        scrollState.animateScrollTo(target)
                                    }
                                    true
                                }
                            }
                            .horizontalScroll(scrollState)
                            .padding(
                                horizontal = if (fullBleed) horizontalPadding else 0.dp,
                                vertical = 4.dp,
                            ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LiquidChipGroup(tint = tint) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(itemSpacing),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            content()
                        }
                    }
                }
            }
        }
    }
}

/**
 * Data-driven multi-selection overload of [LiquidChipGroup] built from [LiquidChip].
 *
 * The optional [allLabel] control selects or clears every enabled item owned by this group.
 * Values in [selectedItems] not present in [items] are preserved.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> LiquidChipGroup(
    items: List<T>,
    selectedItems: Set<T>,
    onSelectionChange: (Set<T>) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    itemEnabled: (T) -> Boolean = { true },
    leadingIcon: (T) -> ImageVector? = { null },
    trailingIcon: (T) -> ImageVector? = { null },
    badge: (T) -> String? = { null },
    tint: Color = Color.Unspecified,
    allLabel: String? = null,
    layout: LiquidChipGroupLayout = LiquidChipGroupLayout.Flow,
    maxItemsInEachRow: Int = Int.MAX_VALUE,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.spacedBy(8.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(8.dp),
    horizontalPadding: Dp = 18.dp,
    clipToBounds: Boolean = false,
    fullBleed: Boolean = !clipToBounds,
) {
    require(maxItemsInEachRow > 0) { "maxItemsInEachRow must be greater than zero" }

    val distinctItems = items.distinct()
    val enabledItems = if (enabled) distinctItems.filter(itemEnabled) else emptyList()
    val allSelected = enabledItems.isNotEmpty() && enabledItems.all(selectedItems::contains)

    val renderChips: @Composable () -> Unit = {
        if (allLabel != null) {
            LiquidChip(
                label = allLabel,
                selected = allSelected,
                enabled = enabledItems.isNotEmpty(),
                leadingIcon = LiquidIcons.Check,
                tint = tint,
                modifier = Modifier.semantics { selected = allSelected },
                onClick = {
                    val nextSelection = selectedItems.toMutableSet()
                    if (allSelected) {
                        nextSelection.removeAll(enabledItems.toSet())
                    } else {
                        nextSelection.addAll(enabledItems)
                    }
                    onSelectionChange(nextSelection.toSet())
                },
            )
        }

        distinctItems.forEach { item ->
            key(item) {
                val itemSelected = item in selectedItems
                val isItemEnabled = enabled && itemEnabled(item)

                LiquidChip(
                    label = label(item),
                    selected = itemSelected,
                    enabled = isItemEnabled,
                    leadingIcon = leadingIcon(item),
                    trailingIcon = trailingIcon(item),
                    badge = badge(item),
                    tint = tint,
                    modifier = Modifier.semantics { selected = itemSelected },
                    onClick = {
                        val nextSelection = selectedItems.toMutableSet()
                        if (itemSelected) {
                            nextSelection.remove(item)
                        } else {
                            nextSelection.add(item)
                        }
                        onSelectionChange(nextSelection.toSet())
                    },
                )
            }
        }
    }

    when (layout) {
        LiquidChipGroupLayout.Flow -> {
            LiquidChipGroup(modifier = modifier, tint = tint) {
                FlowRow(
                    horizontalArrangement = horizontalArrangement,
                    verticalArrangement = verticalArrangement,
                    maxItemsInEachRow = maxItemsInEachRow,
                ) {
                    renderChips()
                }
            }
        }
        LiquidChipGroupLayout.HorizontalScroll -> {
            LiquidChipGroup(
                layout = LiquidChipGroupLayout.HorizontalScroll,
                modifier = modifier,
                tint = tint,
                horizontalPadding = horizontalPadding,
                clipToBounds = clipToBounds,
                fullBleed = fullBleed,
            ) {
                renderChips()
            }
        }
    }
}
