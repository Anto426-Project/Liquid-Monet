package com.anto426.app.ui.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.anto426.liquidmonet.components.layout.screen.LiquidScreenColumn
import com.anto426.liquidmonet.components.layout.screen.LocalLiquidScreenPadding
import com.anto426.liquidmonet.components.layout.screen.LocalLiquidScrollToTopTick
import com.anto426.liquidmonet.components.pickers.colorpicker.LiquidHsvColor
import com.anto426.liquidmonet.components.pickers.colorpicker.liquidContrastRatio
import com.anto426.liquidmonet.components.pickers.colorpicker.liquidHsvToColor
import com.anto426.liquidmonet.components.pickers.colorpicker.toLiquidHexString
import com.anto426.liquidmonet.components.pickers.colorpicker.toLiquidHsv
import com.anto426.liquidmonet.components.selection.slider.LiquidSlider

/** Re-exported SDK screen padding local so existing demo screens stay concise. */
val LocalDemoScreenPadding get() = LocalLiquidScreenPadding

/** Re-exported SDK scroll-to-top tick local. */
val LocalDemoScrollToTopTick get() = LocalLiquidScrollToTopTick

/** Delegates directly to [LiquidScreenColumn] in `:sdk`. */
@Composable
fun DemoScreenColumn(
    modifier: Modifier = Modifier,
    verticalSpacing: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    LiquidScreenColumn(
        modifier = modifier,
        verticalSpacing = verticalSpacing,
        content = content,
    )
}

/** Delegates directly to [LiquidSlider] in `:sdk`. */
@Composable
fun DemoSliderRow(
    title: String,
    valueLabel: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    enabled: Boolean = true,
) {
    LiquidSlider(
        title = title,
        valueLabel = valueLabel,
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        valueRange = valueRange,
        enabled = enabled,
    )
}

typealias DemoHsv = LiquidHsvColor

fun Color.toDemoHsv(fallbackHue: Float = 0f): LiquidHsvColor = toLiquidHsv(fallbackHue)

fun demoHsvToColor(hue: Float, saturation: Float, value: Float): Color =
    liquidHsvToColor(hue, saturation, value)

fun Color.toHexString(): String = toLiquidHexString()

fun contrastRatioBetween(a: Color, b: Color): Float = liquidContrastRatio(a, b)
