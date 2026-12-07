package com.anto426.liquidmonet.components.selection.chipselectiongroup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.anto426.liquidmonet.components.selection.chip.LiquidChipGroup

/**
 * Legacy alias for the data-driven multi-selection overload of [LiquidChipGroup].
 */
@Deprecated(
    message = "Use LiquidChipGroup(items = ..., selectedItems = ..., onSelectionChange = ..., label = ...) instead.",
    replaceWith = ReplaceWith(
        "LiquidChipGroup(items, selectedItems, onSelectionChange, label, modifier, enabled, itemEnabled, leadingIcon, trailingIcon, badge, tint, allLabel, maxItemsInEachRow = maxItemsInEachRow, horizontalArrangement = horizontalArrangement, verticalArrangement = verticalArrangement)",
        "com.anto426.liquidmonet.components.selection.chip.LiquidChipGroup",
    ),
)
@Composable
fun <T> LiquidChipSelectionGroup(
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
    maxItemsInEachRow: Int = Int.MAX_VALUE,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.spacedBy(8.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(8.dp),
) {
    LiquidChipGroup(
        items = items,
        selectedItems = selectedItems,
        onSelectionChange = onSelectionChange,
        label = label,
        modifier = modifier,
        enabled = enabled,
        itemEnabled = itemEnabled,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        badge = badge,
        tint = tint,
        allLabel = allLabel,
        maxItemsInEachRow = maxItemsInEachRow,
        horizontalArrangement = horizontalArrangement,
        verticalArrangement = verticalArrangement,
    )
}
