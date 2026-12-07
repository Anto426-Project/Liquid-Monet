package com.anto426.liquidmonet.components.display.divider

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.anto426.liquidmonet.components.internal.LiquidInputNormalization

/** Orientation for [LiquidDivider]. */
enum class LiquidDividerOrientation {
    Horizontal,
    Vertical,
}

@Composable
private fun defaultLiquidDividerColor(): Color {
    val colorScheme = MaterialTheme.colorScheme
    val isLight = colorScheme.surface.luminance() > 0.5f
    return colorScheme.onSurface.copy(alpha = if (isLight) 0.08f else 0.12f)
}

/**
 * Canonical subtle Liquid Glass hairline divider with tapered specular gradient, supporting both
 * [LiquidDividerOrientation.Horizontal] and [LiquidDividerOrientation.Vertical].
 */
@Composable
fun LiquidDivider(
    modifier: Modifier = Modifier,
    orientation: LiquidDividerOrientation = LiquidDividerOrientation.Horizontal,
    thickness: Dp = 1.dp,
    color: Color? = null,
) {
    LiquidInputNormalization.positive(thickness, "LiquidDivider thickness")
    val baseColor = color ?: defaultLiquidDividerColor()
    val colors =
        listOf(
            baseColor.copy(alpha = 0f),
            baseColor,
            baseColor,
            baseColor.copy(alpha = 0f),
        )

    when (orientation) {
        LiquidDividerOrientation.Horizontal ->
            Box(
                modifier =
                    modifier
                        .fillMaxWidth()
                        .height(thickness)
                        .background(brush = Brush.horizontalGradient(colors = colors))
            )
        LiquidDividerOrientation.Vertical ->
            Box(
                modifier =
                    modifier
                        .fillMaxHeight()
                        .width(thickness)
                        .background(brush = Brush.verticalGradient(colors = colors))
            )
    }
}

/** Legacy alias for `LiquidDivider(orientation = LiquidDividerOrientation.Horizontal, ...)`. */
@Deprecated(
    message = "Use LiquidDivider(orientation = LiquidDividerOrientation.Horizontal, ...) instead.",
    replaceWith = ReplaceWith(
        "LiquidDivider(modifier = modifier, orientation = LiquidDividerOrientation.Horizontal, thickness = thickness, color = color)",
        "com.anto426.liquidmonet.components.display.divider.LiquidDivider",
        "com.anto426.liquidmonet.components.display.divider.LiquidDividerOrientation",
    ),
)
@Composable
fun LiquidHorizontalDivider(
    modifier: Modifier = Modifier,
    thickness: Dp = 1.dp,
    color: Color? = null,
) {
    LiquidDivider(
        modifier = modifier,
        orientation = LiquidDividerOrientation.Horizontal,
        thickness = thickness,
        color = color,
    )
}

/** Legacy alias for `LiquidDivider(orientation = LiquidDividerOrientation.Vertical, ...)`. */
@Deprecated(
    message = "Use LiquidDivider(orientation = LiquidDividerOrientation.Vertical, ...) instead.",
    replaceWith = ReplaceWith(
        "LiquidDivider(modifier = modifier, orientation = LiquidDividerOrientation.Vertical, thickness = thickness, color = color)",
        "com.anto426.liquidmonet.components.display.divider.LiquidDivider",
        "com.anto426.liquidmonet.components.display.divider.LiquidDividerOrientation",
    ),
)
@Composable
fun LiquidVerticalDivider(
    modifier: Modifier = Modifier,
    thickness: Dp = 1.dp,
    color: Color? = null,
) {
    LiquidDivider(
        modifier = modifier,
        orientation = LiquidDividerOrientation.Vertical,
        thickness = thickness,
        color = color,
    )
}
