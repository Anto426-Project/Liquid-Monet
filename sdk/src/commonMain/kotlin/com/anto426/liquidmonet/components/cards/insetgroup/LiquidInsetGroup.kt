package com.anto426.liquidmonet.components.cards.insetgroup

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anto426.liquidmonet.components.cards.bento.LiquidBentoDefaults
import com.anto426.liquidmonet.components.cards.card.LiquidCard
import com.anto426.liquidmonet.components.cards.card.LiquidCardVariant
import com.anto426.liquidmonet.components.cards.preferenceitem.motion.LiquidPreferenceItemMotion
import com.anto426.liquidmonet.components.display.divider.LiquidDivider
import com.anto426.liquidmonet.components.display.iconcontainer.liquidIconContainer
import com.anto426.liquidmonet.components.interaction.liquidClickable
import com.anto426.liquidmonet.components.menu.dropdownmenu.LiquidDropdownMenu
import com.anto426.liquidmonet.components.menu.menuitem.LiquidMenuItem
import com.anto426.liquidmonet.glass.LiquidGlassAppearance
import com.anto426.liquidmonet.glass.emptyLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.overlay.liquidGlassOverlayAnchor
import com.anto426.liquidmonet.glass.overlay.rememberLiquidGlassOverlayAnchorState
import com.anto426.liquidmonet.glass.runtime.LocalLiquidGlassPerformance
import com.anto426.liquidmonet.icons.LiquidIcons
import com.anto426.liquidmonet.theme.LiquidGlassTheme
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.RoundedRectangle

/**
 * LiquidInsetGroup - Apple Inset Grouped glass card container with an optional uppercase eyebrow
 * title and subtitle.
 */
@Composable
fun LiquidInsetGroup(
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    cornerRadius: Dp = LiquidBentoDefaults.CornerRadius,
    border: BorderStroke? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
    appearance: LiquidGlassAppearance? = null,
    variant: LiquidCardVariant = LiquidCardVariant.Glass,
    accentColor: Color = Color.Unspecified,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val shape = remember(cornerRadius) { RoundedRectangle(cornerRadius) }

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .graphicsLayer(clip = false),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (!title.isNullOrBlank()) {
            Column(
                modifier = Modifier.padding(horizontal = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.75.sp,
                    color = colorScheme.onSurfaceVariant,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant.copy(alpha = 0.82f),
                    )
                }
            }
        }

        LiquidCard(
            modifier =
                Modifier.fillMaxWidth()
                    .graphicsLayer(clip = false),
            backdrop = backdrop,
            shape = shape,
            border = border,
            contentPadding = contentPadding,
            clipContent = false,
            appearance = appearance,
            variant = variant,
            accentColor = accentColor,
            onClick = onClick,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().graphicsLayer(clip = false),
                content = content,
            )
        }
    }
}

/**
 * LiquidInsetRow - Standardized Apple Inset Grouped row with 64.dp minimum height, 36.dp squircle
 * icon container (or custom leading slot), rich subtitle support, trailing slot/chevron, and
 * hairline inset divider.
 */
@Composable
fun LiquidInsetRow(
    title: String,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    onClick: (() -> Unit)? = null,
    clickRole: Role? = null,
    showDivider: Boolean = true,
    showTrailingChevron: Boolean = false,
    titleMaxLines: Int = 1,
    subtitleMaxLines: Int = 2,
    minHeight: Dp = LiquidBentoDefaults.RowMinHeight,
    dividerStartPadding: Dp = LiquidBentoDefaults.DividerStartInset,
    leadingContent: (@Composable () -> Unit)? = null,
    subtitleContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val colorScheme = MaterialTheme.colorScheme
    val rowShape = remember { RoundedRectangle(14.dp) }
    val iconShape = remember { RoundedRectangle(LiquidBentoDefaults.IconCornerRadius) }
    val hasLeading = leadingContent != null || icon != null
    val effectiveDividerStart =
        if (hasLeading) dividerStartPadding else LiquidBentoDefaults.RowHorizontalPadding

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .graphicsLayer(clip = false)
                .liquidClickable(
                    shape = rowShape,
                    role = clickRole ?: Role.Button,
                    onClick = onClick,
                ),
    ) {
        Row(
            modifier =
                Modifier.fillMaxWidth()
                    .graphicsLayer(clip = false)
                    .defaultMinSize(minHeight = minHeight)
                    .semantics(mergeDescendants = true) {}
                    .padding(
                        horizontal = LiquidBentoDefaults.RowHorizontalPadding,
                        vertical = LiquidBentoDefaults.RowVerticalPadding,
                    ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            when {
                leadingContent != null -> leadingContent()
                icon != null ->
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier =
                            Modifier.liquidIconContainer(
                                containerSize = LiquidBentoDefaults.IconContainerSize,
                                iconSize = LiquidBentoDefaults.IconSize,
                                containerColor = iconTint.copy(alpha = 0.14f),
                                shape = iconShape,
                            ),
                    )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.15).sp,
                    color = titleColor,
                    maxLines = titleMaxLines,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        lineHeight = 16.sp,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = subtitleMaxLines,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                subtitleContent?.invoke()
            }

            when {
                trailingContent != null && showTrailingChevron ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        trailingContent()
                        Icon(
                            imageVector = LiquidIcons.ChevronRight,
                            contentDescription = null,
                            tint = colorScheme.onSurfaceVariant.copy(alpha = 0.48f),
                            modifier = Modifier.size(16.dp),
                        )
                    }
                trailingContent != null -> trailingContent()
                onClick != null ->
                    Icon(
                        imageVector = LiquidIcons.ChevronRight,
                        contentDescription = null,
                        tint = colorScheme.onSurfaceVariant.copy(alpha = 0.48f),
                        modifier = Modifier.size(16.dp),
                    )
            }
        }

        if (showDivider) {
            LiquidDivider(
                modifier =
                    Modifier.padding(
                        start = effectiveDividerStart,
                        end = LiquidBentoDefaults.DividerEndInset,
                    ),
            )
        }
    }
}

/**
 * Dropdown-picker overload of [LiquidInsetRow] backed by [LiquidDropdownMenu].
 */
@Composable
fun <T> LiquidInsetRow(
    title: String,
    selectedItem: T,
    items: List<T>,
    onItemSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    enabled: Boolean = true,
    showDivider: Boolean = true,
    itemLabel: (T) -> String = { it.toString() },
    itemSubtitle: ((T) -> String?)? = null,
    itemIcon: ((T) -> ImageVector?)? = null,
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
) {
    val performance = LocalLiquidGlassPerformance.current
    var isExpanded by remember { mutableStateOf(false) }
    val anchorState = rememberLiquidGlassOverlayAnchorState()
    val chevronRotation by
        LiquidPreferenceItemMotion.animateFloat(
            targetValue = if (isExpanded) 180f else 0f,
            performance = performance,
            label = "insetDropdownChevronRotation",
        )

    val activeLabel = itemLabel(selectedItem)
    val displaySubtitle = subtitle ?: activeLabel

    Box(modifier = modifier.fillMaxWidth().liquidGlassOverlayAnchor(anchorState)) {
        LiquidInsetRow(
            title = title,
            subtitle = displaySubtitle,
            icon = icon ?: itemIcon?.invoke(selectedItem),
            iconTint = iconTint,
            showDivider = showDivider,
            onClick = if (enabled) ({ isExpanded = !isExpanded }) else null,
            trailingContent = {
                Icon(
                    imageVector = LiquidIcons.KeyboardArrowDown,
                    contentDescription = if (isExpanded) "Chiudi" else "Espandi",
                    tint = LiquidGlassTheme.colors.secondaryContent,
                    modifier = Modifier.size(20.dp).graphicsLayer { rotationZ = chevronRotation },
                )
            },
        )

        LiquidDropdownMenu(
            expanded = isExpanded,
            onDismissRequest = { isExpanded = false },
            anchorState = anchorState,
            offset = DpOffset(0.dp, 4.dp),
            backdrop = backdrop,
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
