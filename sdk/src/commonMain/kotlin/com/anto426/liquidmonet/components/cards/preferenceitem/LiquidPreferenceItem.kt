package com.anto426.liquidmonet.components.cards.preferenceitem

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.anto426.liquidmonet.components.cards.insetgroup.LiquidInsetGroup
import com.anto426.liquidmonet.components.cards.insetgroup.LiquidInsetRow
import com.anto426.liquidmonet.components.display.sectionheader.LiquidSectionHeaderSize
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.emptyBackdrop

/** Legacy alias for [LiquidInsetGroup]. */
@Deprecated(
    message = "Use LiquidInsetGroup instead.",
    replaceWith = ReplaceWith(
        "LiquidInsetGroup(modifier = modifier, title = title, subtitle = subtitle, backdrop = backdrop, content = content)",
        "com.anto426.liquidmonet.components.cards.insetgroup.LiquidInsetGroup",
    ),
)
@Composable
fun LiquidPreferenceGroup(
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    size: LiquidSectionHeaderSize = LiquidSectionHeaderSize.Small,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    backdrop: Backdrop = emptyBackdrop(),
    content: @Composable ColumnScope.() -> Unit,
) {
    @Suppress("UNUSED_EXPRESSION") size
    @Suppress("UNUSED_EXPRESSION") titleColor
    LiquidInsetGroup(
        modifier = modifier,
        title = title,
        subtitle = subtitle,
        backdrop = backdrop,
        content = content,
    )
}

/** Legacy alias for [LiquidInsetRow]. */
@Deprecated(
    message = "Use LiquidInsetRow instead.",
    replaceWith = ReplaceWith(
        "LiquidInsetRow(title = title, icon = icon, modifier = modifier, subtitle = subtitle, onClick = onClick, showDivider = false, leadingContent = leadingContent)",
        "com.anto426.liquidmonet.components.cards.insetgroup.LiquidInsetRow",
    ),
)
@Composable
fun LiquidPreferenceItem(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    backdrop: Backdrop = emptyBackdrop(),
    trailingContent: (@Composable RowScope.() -> Unit)? = null,
) {
    @Suppress("UNUSED_EXPRESSION") backdrop
    LiquidInsetRow(
        title = title,
        icon = icon,
        modifier = modifier,
        subtitle = subtitle,
        onClick = onClick,
        showDivider = false,
        leadingContent = leadingContent,
        trailingContent =
            if (trailingContent != null) {
                {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        trailingContent()
                    }
                }
            } else {
                null
            },
    )
}

/** Legacy alias for the dropdown overload of [LiquidInsetRow]. */
@Deprecated(
    message = "Use LiquidInsetRow(title, selectedItem, items, onItemSelected, ...) instead.",
    replaceWith = ReplaceWith(
        "LiquidInsetRow(title = title, selectedItem = selectedItem, items = items, onItemSelected = onItemSelected, modifier = modifier, subtitle = subtitle, icon = icon, enabled = enabled, showDivider = false, itemLabel = itemLabel, itemSubtitle = itemSubtitle, itemIcon = itemIcon, backdrop = backdrop)",
        "com.anto426.liquidmonet.components.cards.insetgroup.LiquidInsetRow",
    ),
)
@Composable
fun <T> LiquidPreferenceDropdown(
    title: String,
    selectedItem: T,
    items: List<T>,
    onItemSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    itemLabel: (T) -> String = { it.toString() },
    itemSubtitle: ((T) -> String?)? = null,
    itemIcon: ((T) -> ImageVector?)? = null,
    backdrop: Backdrop = emptyBackdrop(),
) {
    LiquidInsetRow(
        title = title,
        selectedItem = selectedItem,
        items = items,
        onItemSelected = onItemSelected,
        modifier = modifier,
        subtitle = subtitle,
        icon = icon,
        enabled = enabled,
        showDivider = false,
        itemLabel = itemLabel,
        itemSubtitle = itemSubtitle,
        itemIcon = itemIcon,
        backdrop = backdrop,
    )
}
