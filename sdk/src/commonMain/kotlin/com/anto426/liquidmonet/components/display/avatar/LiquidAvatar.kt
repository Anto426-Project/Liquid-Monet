package com.anto426.liquidmonet.components.display.avatar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.anto426.liquidmonet.components.interaction.liquidClickable
import com.anto426.liquidmonet.components.internal.LiquidInputNormalization
import com.anto426.liquidmonet.components.internal.liquidControlPressFeedback
import com.anto426.liquidmonet.components.internal.motion.liquidControlLayer
import com.anto426.liquidmonet.components.internal.rememberLiquidControlHighlight
import com.anto426.liquidmonet.glass.LiquidGlassRole
import com.anto426.liquidmonet.glass.emptyLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.liquidGlass
import com.anto426.liquidmonet.glass.resolveLiquidGlassBackdrop
import com.anto426.liquidmonet.icons.LiquidIcons
import com.anto426.liquidmonet.theme.LiquidGlassDefaults
import com.anto426.liquidmonet.theme.LiquidGlassTheme
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.Capsule

enum class LiquidAvatarPresence {
    None,
    Online,
    Away,
    Busy,
    Offline,
}

/** Rich descriptor for an avatar inside [LiquidAvatarGroup]. */
@Immutable
data class LiquidAvatarItem(
    val initials: String? = null,
    val icon: ImageVector? = null,
    val presence: LiquidAvatarPresence = LiquidAvatarPresence.None,
    val containerColor: Color? = null,
)

/** Pure helper calculating the hidden overflow badge count `+N`. */
fun computeLiquidAvatarOverflow(totalCount: Int, maxVisible: Int): Int {
    if (totalCount <= 0 || maxVisible <= 0) return 0
    return (totalCount - maxVisible).coerceAtLeast(0)
}

/**
 * Canonical optical avatar with customizable shape, typography, content slot and presence indicator.
 * Set either border to null to remove its outline.
 */
@Composable
fun LiquidAvatar(
    modifier: Modifier = Modifier,
    initials: String? = null,
    icon: ImageVector? = if (initials == null) LiquidIcons.AccountCircle else null,
    presence: LiquidAvatarPresence = LiquidAvatarPresence.None,
    size: Dp = 44.dp,
    shape: Shape = CircleShape,
    containerColor: Color? = null,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
    contentColor: Color = Color.Unspecified,
    border: BorderStroke? = BorderStroke(1.dp, LiquidGlassTheme.colors.outline),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    initialsTextStyle: TextStyle = TextStyle.Default,
    iconSize: Dp = size * 0.55f,
    presenceColor: Color = Color.Unspecified,
    presenceSize: Dp = (size.value * 0.30f).coerceAtLeast(10f).dp,
    presenceShape: Shape = CircleShape,
    presenceBorder: BorderStroke? = BorderStroke(2.dp, MaterialTheme.colorScheme.surface),
    presenceAlignment: Alignment = Alignment.BottomEnd,
    presenceOffset: DpOffset = DpOffset(1.dp, 1.dp),
    presenceContent: (@Composable BoxScope.() -> Unit)? = null,
    content: (@Composable BoxScope.() -> Unit)? = null,
) {
    LiquidInputNormalization.positive(size, "LiquidAvatar size")
    LiquidInputNormalization.positive(iconSize, "LiquidAvatar iconSize")
    LiquidInputNormalization.positive(presenceSize, "LiquidAvatar presenceSize")
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop)
    val colorScheme = MaterialTheme.colorScheme
    val colors = LiquidGlassTheme.colors
    val fill = containerColor ?: colors.accentContainer
    val foreground = if (contentColor.isSpecified) contentColor else LiquidGlassDefaults.contentColorFor(fill, colorScheme)
    val statusColor = if (presenceColor.isSpecified) presenceColor else when (presence) {
        LiquidAvatarPresence.Online -> colors.success
        LiquidAvatarPresence.Away -> colors.warning
        LiquidAvatarPresence.Busy -> colors.error
        LiquidAvatarPresence.Offline -> colors.secondaryContent
        LiquidAvatarPresence.None -> Color.Transparent
    }
    Box(
        modifier = modifier.size(size)
            .liquidClickable(shape = shape, enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.fillMaxSize()
                .liquidGlass(backdrop = effectiveBackdrop, shape = shape, role = LiquidGlassRole.Control, containerColor = fill)
                .then(if (border != null) Modifier.border(border, shape) else Modifier)
                .padding(contentPadding),
            contentAlignment = Alignment.Center,
        ) {
            CompositionLocalProvider(LocalContentColor provides foreground) {
                if (content != null) content()
                else if (initials != null) Text(
                    initials.take(2).uppercase(), color = foreground,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold, fontSize = (size.value * 0.38f).sp,
                    ).merge(initialsTextStyle),
                )
                else if (icon != null) Icon(icon, null, Modifier.size(iconSize), tint = foreground)
            }
        }
        if (presence != LiquidAvatarPresence.None || presenceContent != null) {
            Box(
                Modifier.size(presenceSize).align(presenceAlignment)
                    .offset(presenceOffset.x, presenceOffset.y).clip(presenceShape).background(statusColor)
                    .then(if (presenceBorder != null) Modifier.border(presenceBorder, presenceShape) else Modifier),
                contentAlignment = Alignment.Center,
            ) { presenceContent?.invoke(this) }
        }
    }
}

/**
 * Rich overlapping avatar stack supporting per-item [LiquidAvatarItem] colors, icons, presence
 * indicators, crisp surface separation rings, and an interactive `+N` overflow capsule.
 */
@Composable
fun LiquidAvatarGroup(
    items: List<LiquidAvatarItem>,
    modifier: Modifier = Modifier,
    maxVisible: Int = 4,
    size: Dp = 40.dp,
    ringColor: Color = MaterialTheme.colorScheme.surface,
    ringWidth: Dp = 2.dp,
    onAvatarClick: ((Int) -> Unit)? = null,
    onOverflowClick: (() -> Unit)? = null,
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
) {
    val safeMaxVisible = LiquidInputNormalization.positive(maxVisible, "LiquidAvatarGroup maxVisible")
    LiquidInputNormalization.positive(size, "LiquidAvatarGroup size")
    val glassColors = LiquidGlassTheme.colors
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop)

    val visibleItems = items.take(safeMaxVisible)
    val overflowCount = computeLiquidAvatarOverflow(items.size, safeMaxVisible)
    val overlapSpacing = -(size * 0.28f)

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(overlapSpacing),
    ) {
        visibleItems.forEachIndexed { index, item ->
            LiquidAvatar(
                initials = item.initials,
                icon = item.icon,
                presence = item.presence,
                containerColor = item.containerColor,
                size = size,
                border = BorderStroke(ringWidth, ringColor),
                onClick = if (onAvatarClick != null) ({ onAvatarClick(index) }) else null,
                backdrop = effectiveBackdrop,
                modifier = Modifier.zIndex((visibleItems.size - index + 1).toFloat()),
            )
        }

        if (overflowCount > 0) {
            val overflowHighlight = rememberLiquidControlHighlight()
            Box(
                modifier =
                    Modifier.size(size)
                        .liquidControlLayer(true, overflowHighlight)
                        .liquidControlPressFeedback(
                            enabled = onOverflowClick != null,
                            interactiveHighlight = overflowHighlight,
                            shape = CircleShape,
                            drawHighlightOverlay = true,
                        )
                        .clickable(
                            enabled = onOverflowClick != null,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Button,
                            onClick = { onOverflowClick?.invoke() },
                        )
                        .border(ringWidth, ringColor, CircleShape)
                        .liquidGlass(
                            backdrop = effectiveBackdrop,
                            shape = Capsule(),
                            role = LiquidGlassRole.Navigation,
                            containerColor = glassColors.selectedContainer,
                        ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "+$overflowCount",
                    style =
                        MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = (size.value * 0.34f).sp,
                            fontFeatureSettings = "tnum",
                        ),
                    color = glassColors.content,
                )
            }
        }
    }
}

/** Convenience overload of [LiquidAvatarGroup] taking a list of initials strings. */
@Composable
fun LiquidAvatarGroup(
    avatars: List<String>,
    modifier: Modifier = Modifier,
    maxDisplay: Int = 4,
    size: Dp = 40.dp,
    onAvatarClick: ((Int) -> Unit)? = null,
    onOverflowClick: (() -> Unit)? = null,
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
) {
    val items = remember(avatars) { avatars.map { LiquidAvatarItem(initials = it) } }
    LiquidAvatarGroup(
        items = items,
        modifier = modifier,
        maxVisible = maxDisplay,
        size = size,
        onAvatarClick = onAvatarClick,
        onOverflowClick = onOverflowClick,
        backdrop = backdrop,
    )
}
