package com.anto426.liquidmonet.components.display.stat

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anto426.liquidmonet.glass.LiquidGlassRole
import com.anto426.liquidmonet.glass.emptyLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.liquidGlass
import com.anto426.liquidmonet.glass.resolveLiquidGlassBackdrop
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.RoundedRectangle

/** Visual presentation style for [LiquidStat]. */
enum class LiquidStatStyle {
    /** Centered frosted glass KPI card with optional unit, supporting text, and prominent tint. */
    Metric,

    /** Compact left-aligned bordered telemetry tile with optional icon and uppercase eyebrow. */
    Tile,

    /** Single-line horizontal key/value statistic row for dense summary cards. */
    Inline,
}

/**
 * Canonical tabular-numeral (`tnum`) statistic display component unifying KPI metric cards
 * ([LiquidStatStyle.Metric]), compact bordered hero tiles ([LiquidStatStyle.Tile]), and
 * single-line key/value rows ([LiquidStatStyle.Inline]).
 */
@Composable
fun LiquidStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    style: LiquidStatStyle = LiquidStatStyle.Metric,
    unit: String? = null,
    icon: ImageVector? = null,
    supportingText: String? = null,
    prominent: Boolean = false,
    accentColor: Color? = null,
    valueColor: Color = Color.Unspecified,
    borderColor: Color = Color.Unspecified,
    cornerRadius: Dp = if (style == LiquidStatStyle.Tile) 16.dp else 20.dp,
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
) {
    val colorScheme = MaterialTheme.colorScheme
    val resolvedAccent = accentColor ?: colorScheme.primary

    when (style) {
        LiquidStatStyle.Metric -> {
            val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop)
            val shape = remember(cornerRadius) { RoundedRectangle(cornerRadius) }
            val containerColor = if (prominent) resolvedAccent.copy(alpha = 0.16f) else null
            val resolvedValueColor =
                when {
                    valueColor.isSpecified -> valueColor
                    prominent -> resolvedAccent
                    else -> colorScheme.onSurface
                }

            Column(
                modifier =
                    modifier
                        .liquidGlass(
                            backdrop = effectiveBackdrop,
                            shape = shape,
                            role = LiquidGlassRole.Surface,
                            containerColor = containerColor,
                        )
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = resolvedAccent,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
                ) {
                    Text(
                        text = value,
                        style =
                            (if (prominent) MaterialTheme.typography.headlineSmall
                                else MaterialTheme.typography.titleLarge)
                                .copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.ExtraBold,
                        color = resolvedValueColor,
                        maxLines = 1,
                    )
                    if (!unit.isNullOrBlank()) {
                        Text(
                            text = unit,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 2.dp),
                            maxLines = 1,
                        )
                    }
                }
                if (!supportingText.isNullOrBlank()) {
                    Text(
                        text = supportingText,
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        LiquidStatStyle.Tile -> {
            val shape = remember(cornerRadius) { RoundedRectangle(cornerRadius) }
            val resolvedBorder =
                if (borderColor.isSpecified) borderColor else colorScheme.onSurface.copy(alpha = 0.10f)
            val resolvedValueColor =
                if (valueColor.isSpecified) valueColor else colorScheme.onSurface

            Column(
                modifier =
                    modifier
                        .clip(shape)
                        .border(width = 1.dp, color = resolvedBorder, shape = shape)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = resolvedAccent,
                            modifier = Modifier.size(13.dp),
                        )
                    }
                    Text(
                        text = label.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 0.5.sp,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = value,
                        style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.ExtraBold,
                        color = resolvedValueColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (!unit.isNullOrBlank()) {
                        Text(
                            text = unit,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 2.dp),
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        LiquidStatStyle.Inline -> {
            val resolvedValueColor =
                if (valueColor.isSpecified) valueColor else colorScheme.onSurface

            Row(
                modifier = modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = resolvedAccent,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = value,
                        style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                        color = resolvedValueColor,
                        maxLines = 1,
                    )
                    if (!unit.isNullOrBlank()) {
                        Text(
                            text = unit,
                            style = MaterialTheme.typography.labelSmall,
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
