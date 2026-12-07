package com.anto426.liquidmonet.components.cards.bento

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anto426.liquidmonet.components.cards.card.LiquidCard
import com.anto426.liquidmonet.components.cards.card.LiquidCardSize
import com.anto426.liquidmonet.components.cards.card.LiquidCardVariant
import com.anto426.liquidmonet.components.display.badge.LiquidBadge
import com.anto426.liquidmonet.components.display.badge.LiquidBadgedBox
import com.anto426.liquidmonet.components.display.iconcontainer.liquidIconContainer
import com.anto426.liquidmonet.glass.LiquidGlassAppearance
import com.anto426.liquidmonet.glass.emptyLiquidGlassBackdrop
import com.anto426.liquidmonet.icons.LiquidIcons
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.RoundedRectangle

/** Shared geometry tokens for Liquid Monet Bento cards, stat tiles, and inset groups. */
object LiquidBentoDefaults {
    val CornerRadius: Dp = 24.dp
    val HeroCornerRadius: Dp = 28.dp
    val RowMinHeight: Dp = 64.dp
    val RowHorizontalPadding: Dp = 16.dp
    val RowVerticalPadding: Dp = 12.dp
    val TileHeight: Dp = 134.dp
    val MetricTileHeight: Dp = 148.dp
    val TileGap: Dp = 12.dp
    val IconContainerSize: Dp = 36.dp
    val IconSize: Dp = 18.dp
    val IconCornerRadius: Dp = 11.dp
    val DividerStartInset: Dp = 66.dp
    val DividerEndInset: Dp = 16.dp
}

/**
 * LiquidBentoTile - Standardized 2-column Bento glass card with a squircle icon badge, optional
 * headline metric or label badge, and crisp tactile feedback.
 */
@Composable
fun LiquidBentoTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    headlineValue: String? = null,
    headlineValueColor: Color = MaterialTheme.colorScheme.onSurface,
    badgeCount: Int? = null,
    badgeLabel: String? = null,
    subtitleMaxLines: Int = 2,
    tileHeight: Dp =
        if (headlineValue.isNullOrBlank()) LiquidBentoDefaults.TileHeight
        else LiquidBentoDefaults.MetricTileHeight,
    cornerRadius: Dp = LiquidBentoDefaults.CornerRadius,
    border: BorderStroke? = null,
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
    appearance: LiquidGlassAppearance? = null,
    variant: LiquidCardVariant = LiquidCardVariant.Glass,
    onClick: (() -> Unit)? = null,
) {
    val colorScheme = MaterialTheme.colorScheme
    val tileShape = remember(cornerRadius) { RoundedRectangle(cornerRadius) }
    val iconShape = remember { RoundedRectangle(LiquidBentoDefaults.IconCornerRadius) }

    LiquidCard(
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 13.dp),
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = tileHeight)
                .semantics(mergeDescendants = true) {}
                .graphicsLayer(clip = false),
        backdrop = backdrop,
        shape = tileShape,
        border = border,
        appearance = appearance,
        variant = variant,
        size = if (tileHeight <= 140.dp) LiquidCardSize.Compact else LiquidCardSize.Medium,
        accentColor = iconTint,
        onClick = onClick,
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LiquidBadgedBox(badge = { badgeCount?.let { LiquidBadge(count = it) } }) {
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
                if (!badgeLabel.isNullOrBlank()) {
                    LiquidBadge(
                        text = badgeLabel,
                        containerColor = iconTint.copy(alpha = 0.16f),
                        contentColor = iconTint,
                    )
                } else if (onClick != null) {
                    Icon(
                        imageVector = LiquidIcons.ChevronRight,
                        contentDescription = null,
                        tint = colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                if (!headlineValue.isNullOrBlank()) {
                    Text(
                        text = headlineValue,
                        style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.6).sp,
                        color = headlineValueColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = title,
                    style =
                        if (headlineValue.isNullOrBlank()) {
                            MaterialTheme.typography.titleSmall
                        } else {
                            MaterialTheme.typography.labelLarge
                        },
                    fontWeight = if (headlineValue.isNullOrBlank()) FontWeight.Bold else FontWeight.SemiBold,
                    color = colorScheme.onSurface,
                    letterSpacing = (-0.2).sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = subtitleMaxLines,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** Symmetrical 2-column Bento row with matched height and unclipped glass highlights. */
@Composable
fun LiquidBentoRow(
    item1: @Composable () -> Unit,
    item2: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    spacing: Dp = LiquidBentoDefaults.TileGap,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max)
                .graphicsLayer(clip = false),
        horizontalArrangement = Arrangement.spacedBy(spacing),
    ) {
        Box(
            modifier =
                Modifier.weight(1f)
                    .fillMaxHeight()
                    .graphicsLayer(clip = false),
        ) {
            item1()
        }
        Box(
            modifier =
                Modifier.weight(1f)
                    .fillMaxHeight()
                    .graphicsLayer(clip = false),
        ) {
            item2()
        }
    }
}

/**
 * Legacy alias for `LiquidStat(style = LiquidStatStyle.Tile, ...)`.
 */
@Deprecated(
    message = "Use LiquidStat(style = LiquidStatStyle.Tile, ...) instead.",
    replaceWith = ReplaceWith(
        "LiquidStat(label = label, value = value, modifier = modifier, style = LiquidStatStyle.Tile, unit = suffix, icon = icon, accentColor = accentColor, valueColor = valueColor, borderColor = borderColor, cornerRadius = cornerRadius)",
        "com.anto426.liquidmonet.components.display.stat.LiquidStat",
        "com.anto426.liquidmonet.components.display.stat.LiquidStatStyle",
    ),
)
@Composable
fun LiquidStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    suffix: String? = null,
    icon: ImageVector? = null,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    borderColor: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f),
    cornerRadius: Dp = 16.dp,
) {
    com.anto426.liquidmonet.components.display.stat.LiquidStat(
        label = label,
        value = value,
        modifier = modifier,
        style = com.anto426.liquidmonet.components.display.stat.LiquidStatStyle.Tile,
        unit = suffix,
        icon = icon,
        accentColor = accentColor,
        valueColor = valueColor,
        borderColor = borderColor,
        cornerRadius = cornerRadius,
    )
}
