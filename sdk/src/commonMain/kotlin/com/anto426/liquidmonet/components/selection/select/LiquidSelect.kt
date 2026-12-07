package com.anto426.liquidmonet.components.selection.select

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anto426.liquidmonet.components.buttons.button.LiquidButton
import com.anto426.liquidmonet.components.buttons.button.LiquidButtonSize
import com.anto426.liquidmonet.components.buttons.button.LiquidButtonVariant
import com.anto426.liquidmonet.components.cards.card.LiquidCard
import com.anto426.liquidmonet.components.display.badge.LiquidBadge
import com.anto426.liquidmonet.components.display.divider.LiquidDivider
import com.anto426.liquidmonet.components.feedback.sheet.LiquidSheet
import com.anto426.liquidmonet.components.inputs.textfield.LiquidTextField
import com.anto426.liquidmonet.components.internal.liquidControlPressFeedback
import com.anto426.liquidmonet.components.internal.motion.liquidControlLayerBlock
import com.anto426.liquidmonet.components.internal.rememberLiquidControlHighlight
import com.anto426.liquidmonet.components.menu.dropdownmenu.LiquidDropdownMenu
import com.anto426.liquidmonet.components.menu.menuitem.LiquidMenuItem
import com.anto426.liquidmonet.components.selection.checkbox.LiquidCheckbox
import com.anto426.liquidmonet.components.selection.select.motion.LiquidSelectMotion
import com.anto426.liquidmonet.glass.LiquidGlassRole
import com.anto426.liquidmonet.glass.emptyLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.liquidGlass
import com.anto426.liquidmonet.glass.overlay.liquidGlassOverlayAnchor
import com.anto426.liquidmonet.glass.overlay.rememberLiquidGlassOverlayAnchorState
import com.anto426.liquidmonet.glass.resolveLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.runtime.LocalLiquidGlassPerformance
import com.anto426.liquidmonet.icons.LiquidIcons
import com.anto426.liquidmonet.theme.LiquidGlassTheme
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.emptyBackdrop
import com.kyant.shapes.RoundedRectangle

/** Option descriptor for the multi-select overload of [LiquidSelect]. */
@Immutable
data class LiquidSelectOption<T>(
    val value: T,
    val label: String,
    val subtitle: String? = null,
    val enabled: Boolean = true,
)

/** Toggles a single option in a multi-select set. */
fun <T> toggleLiquidSelectValue(selected: Set<T>, value: T): Set<T> =
    if (value in selected) selected - value else selected + value

/** Selects all enabled options if any are unselected, otherwise clears all enabled options. */
fun <T> toggleLiquidSelectAll(selected: Set<T>, allEnabled: Set<T>): Set<T> =
    if (allEnabled.isNotEmpty() && allEnabled.all { it in selected }) {
        selected - allEnabled
    } else {
        selected + allEnabled
    }

/**
 * Canonical liquid-glass selection field for single choice. Opens a refractive
 * [LiquidDropdownMenu] anchored to the field.
 */
@Composable
fun <T> LiquidSelect(
    items: List<T>,
    selectedItem: T?,
    onItemSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Seleziona",
    itemLabel: (T) -> String = { it.toString() },
    itemSubtitle: ((T) -> String?)? = null,
    itemIcon: ((T) -> ImageVector?)? = null,
    leadingIcon: ImageVector? = null,
    shape: Shape = RoundedRectangle(18.dp),
    enabled: Boolean = true,
    backdrop: Backdrop = emptyBackdrop(),
) {
    val performance = LocalLiquidGlassPerformance.current
    var isExpanded by remember { mutableStateOf(false) }
    val anchorState = rememberLiquidGlassOverlayAnchorState()
    val interactiveHighlight = rememberLiquidControlHighlight()
    val colorScheme = MaterialTheme.colorScheme
    val glassColors = LiquidGlassTheme.colors
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop)
    val selectBorderColor =
        when {
            isExpanded -> glassColors.focusIndicator
            enabled -> glassColors.outline
            else -> glassColors.outline.copy(alpha = glassColors.outline.alpha * 0.55f)
        }
    val selectBorderWidth = if (isExpanded) 1.5.dp else 1.dp

    val chevronRotation by
        LiquidSelectMotion.animateFloat(
            targetValue = if (isExpanded) 180f else 0f,
            performance = performance,
            label = "dropdownChevron",
        )

    Box(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier =
                Modifier.fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .liquidGlassOverlayAnchor(anchorState)
                    .liquidGlass(
                        backdrop = effectiveBackdrop,
                        shape = shape,
                        role = LiquidGlassRole.Control,
                        containerColor =
                            if (isExpanded) colorScheme.primary.copy(alpha = 0.08f) else null,
                        layerBlock = liquidControlLayerBlock(enabled, interactiveHighlight),
                    )
                    .border(width = selectBorderWidth, color = selectBorderColor, shape = shape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.Button,
                        enabled = enabled,
                        onClick = { isExpanded = !isExpanded },
                    )
                    .liquidControlPressFeedback(enabled, interactiveHighlight)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                val selectedIcon = selectedItem?.let { itemIcon?.invoke(it) }
                val icon = leadingIcon ?: selectedIcon
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                }

                Column {
                    if (selectedItem != null) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = LiquidGlassTheme.colors.secondaryContent,
                            fontSize = 11.sp,
                        )
                        Text(
                            text = itemLabel(selectedItem),
                            style =
                                MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                            color = colorScheme.onSurface,
                            fontSize = 14.sp,
                        )
                    } else {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = LiquidGlassTheme.colors.secondaryContent,
                        )
                    }
                }
            }

            Icon(
                imageVector = LiquidIcons.KeyboardArrowDown,
                contentDescription = if (isExpanded) "Chiudi" else "Espandi",
                tint = LiquidGlassTheme.colors.secondaryContent,
                modifier = Modifier.size(20.dp).graphicsLayer { rotationZ = chevronRotation },
            )
        }

        LiquidDropdownMenu(
            expanded = isExpanded,
            onDismissRequest = { isExpanded = false },
            anchorState = anchorState,
            offset = DpOffset(0.dp, 6.dp),
            backdrop = effectiveBackdrop,
        ) {
            items.forEach { item ->
                LiquidMenuItem(
                    text = itemLabel(item),
                    supportingText = itemSubtitle?.invoke(item),
                    icon = itemIcon?.invoke(item),
                    selected = item == selectedItem,
                    onClick = {
                        onItemSelected(item)
                        isExpanded = false
                    },
                )
            }
        }
    }
}

/**
 * Multi-choice overload of [LiquidSelect] displaying a compact badge summary and opening a
 * searchable [LiquidSheet] with select-all / clear controls and animated checkboxes.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> LiquidSelect(
    options: List<LiquidSelectOption<T>>,
    selectedValues: Set<T>,
    onSelectionChange: (Set<T>) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String = "Select options",
    searchable: Boolean = true,
    searchPlaceholder: String = "Filter options...",
    selectAllLabel: String = "Select all",
    clearAllLabel: String = "Clear",
    doneLabel: String = "Done",
    maxSummaryChips: Int = 3,
    enabled: Boolean = true,
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
) {
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop)
    val colorScheme = MaterialTheme.colorScheme
    val glassColors = LiquidGlassTheme.colors
    var sheetOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    val shape = remember { RoundedRectangle(18.dp) }

    val selectedOptions = remember(options, selectedValues) { options.filter { it.value in selectedValues } }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurfaceVariant,
            )
        }

        LiquidCard(
            modifier = Modifier.fillMaxWidth(),
            backdrop = effectiveBackdrop,
            shape = shape,
            border = BorderStroke(1.dp, glassColors.outline.copy(alpha = 0.65f)),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            enabled = enabled,
            onClick = { sheetOpen = true },
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (selectedOptions.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    FlowRow(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        selectedOptions.take(maxSummaryChips).forEach { opt ->
                            LiquidBadge(
                                text = opt.label,
                                containerColor = colorScheme.primaryContainer,
                                contentColor = colorScheme.onPrimaryContainer,
                            )
                        }
                        val overflow = selectedOptions.size - maxSummaryChips
                        if (overflow > 0) {
                            LiquidBadge(
                                text = "+$overflow",
                                containerColor = colorScheme.secondaryContainer,
                                contentColor = colorScheme.onSecondaryContainer,
                            )
                        }
                    }
                }
                Icon(
                    imageVector = LiquidIcons.KeyboardArrowDown,
                    contentDescription = null,
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }

    if (sheetOpen) {
        val enabledValues = remember(options) { options.filter { it.enabled }.map { it.value }.toSet() }
        val allSelected = enabledValues.isNotEmpty() && enabledValues.all { it in selectedValues }
        val filteredOptions =
            remember(options, searchQuery) {
                val q = searchQuery.trim()
                if (q.isEmpty()) options
                else options.filter {
                    it.label.contains(q, ignoreCase = true) ||
                        (it.subtitle?.contains(q, ignoreCase = true) == true)
                }
            }

        LiquidSheet(
            onDismissRequest = {
                sheetOpen = false
                searchQuery = ""
            },
            title = label ?: placeholder,
            subtitle = "${selectedOptions.size} / ${options.size}",
            backdrop = effectiveBackdrop,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (searchable) {
                    LiquidTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = searchPlaceholder,
                        singleLine = true,
                        leadingIcon = LiquidIcons.Search,
                        backdrop = effectiveBackdrop,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LiquidButton(
                        text = if (allSelected) clearAllLabel else selectAllLabel,
                        onClick = {
                            onSelectionChange(toggleLiquidSelectAll(selectedValues, enabledValues))
                        },
                        variant = LiquidButtonVariant.Tonal,
                        size = LiquidButtonSize.Small,
                        backdrop = effectiveBackdrop,
                    )
                    if (selectedValues.isNotEmpty() && !allSelected) {
                        LiquidButton(
                            text = clearAllLabel,
                            onClick = { onSelectionChange(emptySet()) },
                            variant = LiquidButtonVariant.Text,
                            size = LiquidButtonSize.Small,
                            backdrop = effectiveBackdrop,
                        )
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 280.dp).verticalScroll(rememberScrollState()),
                ) {
                    filteredOptions.forEachIndexed { idx, opt ->
                        val isChecked = opt.value in selectedValues
                        Row(
                            modifier =
                                Modifier.fillMaxWidth()
                                    .clickable(enabled = opt.enabled) {
                                        onSelectionChange(toggleLiquidSelectValue(selectedValues, opt.value))
                                    }
                                    .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            LiquidCheckbox(
                                checked = isChecked,
                                onCheckedChange = {
                                    onSelectionChange(toggleLiquidSelectValue(selectedValues, opt.value))
                                },
                                enabled = opt.enabled,
                                backdrop = effectiveBackdrop,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = opt.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isChecked) FontWeight.SemiBold else FontWeight.Normal,
                                    color =
                                        if (opt.enabled) colorScheme.onSurface
                                        else colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (!opt.subtitle.isNullOrBlank()) {
                                    Text(
                                        text = opt.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                        if (idx < filteredOptions.lastIndex) {
                            LiquidDivider()
                        }
                    }
                }

                LiquidButton(
                    text = doneLabel,
                    onClick = {
                        sheetOpen = false
                        searchQuery = ""
                    },
                    variant = LiquidButtonVariant.Primary,
                    size = LiquidButtonSize.Medium,
                    backdrop = effectiveBackdrop,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
