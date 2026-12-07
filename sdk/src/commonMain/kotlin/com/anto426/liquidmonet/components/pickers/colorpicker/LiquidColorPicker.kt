package com.anto426.liquidmonet.components.pickers.colorpicker

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.anto426.liquidmonet.components.buttons.button.LiquidButton
import com.anto426.liquidmonet.components.buttons.button.LiquidButtonSize
import com.anto426.liquidmonet.components.buttons.button.LiquidButtonVariant
import com.anto426.liquidmonet.components.display.badge.LiquidBadge
import com.anto426.liquidmonet.components.feedback.dialog.LiquidDialog
import com.anto426.liquidmonet.components.inputs.textfield.LiquidTextField
import com.anto426.liquidmonet.components.selection.slider.LiquidSlider
import com.anto426.liquidmonet.glass.emptyLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.resolveLiquidGlassBackdrop
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.RoundedRectangle
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Multiplatform HSV representation used by [LiquidColorPicker] and [LiquidColorPickerDialog].
 */
@Immutable
data class LiquidHsvColor(
    val hue: Float,
    val saturation: Float,
    val value: Float,
    val alpha: Float = 1f,
) {
    fun toColor(): Color = liquidHsvToColor(hue, saturation, value, alpha)
}

/** Converts a Compose [Color] into [LiquidHsvColor], preserving [fallbackHue] for grayscale tones. */
fun Color.toLiquidHsv(fallbackHue: Float = 0f): LiquidHsvColor {
    val r = red
    val g = green
    val b = blue
    val maxC = max(r, max(g, b))
    val minC = min(r, min(g, b))
    val delta = maxC - minC

    val hue =
        when {
            delta < 1e-4f -> fallbackHue
            maxC == r -> 60f * (((g - b) / delta) % 6f)
            maxC == g -> 60f * (((b - r) / delta) + 2f)
            else -> 60f * (((r - g) / delta) + 4f)
        }.let { h -> ((h % 360f) + 360f) % 360f }

    val saturation = if (maxC <= 1e-4f) 0f else (delta / maxC).coerceIn(0f, 1f)
    return LiquidHsvColor(
        hue = hue,
        saturation = saturation,
        value = maxC.coerceIn(0f, 1f),
        alpha = alpha.coerceIn(0f, 1f),
    )
}

/** Converts HSV(A) components into a Compose [Color]. */
fun liquidHsvToColor(
    hue: Float,
    saturation: Float,
    value: Float,
    alpha: Float = 1f,
): Color {
    val h = ((hue % 360f) + 360f) % 360f
    val s = saturation.coerceIn(0f, 1f)
    val v = value.coerceIn(0f, 1f)
    val a = alpha.coerceIn(0f, 1f)
    val c = v * s
    val x = c * (1f - abs((h / 60f) % 2f - 1f))
    val m = v - c
    val (r1, g1, b1) =
        when {
            h < 60f -> Triple(c, x, 0f)
            h < 120f -> Triple(x, c, 0f)
            h < 180f -> Triple(0f, c, x)
            h < 240f -> Triple(0f, x, c)
            h < 300f -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }
    return Color(
        red = (r1 + m).coerceIn(0f, 1f),
        green = (g1 + m).coerceIn(0f, 1f),
        blue = (b1 + m).coerceIn(0f, 1f),
        alpha = a,
    )
}

/** Formats a [Color] as `#RRGGBB` or `#AARRGGBB` without JVM-only formatters. */
fun Color.toLiquidHexString(includeAlpha: Boolean = false): String {
    val a = (alpha * 255f).roundToInt().coerceIn(0, 255)
    val r = (red * 255f).roundToInt().coerceIn(0, 255)
    val g = (green * 255f).roundToInt().coerceIn(0, 255)
    val b = (blue * 255f).roundToInt().coerceIn(0, 255)
    return buildString {
        append('#')
        if (includeAlpha) append(byteToHex(a))
        append(byteToHex(r))
        append(byteToHex(g))
        append(byteToHex(b))
    }
}

/** Parses `#RGB`, `#RRGGBB`, or `#AARRGGBB` (with or without leading `#`) into a [Color]. */
fun parseLiquidHexColor(hex: String): Color? {
    val clean = hex.trim().removePrefix("#")
    return when (clean.length) {
        3 -> {
            val r = clean[0].digitToIntOrNull(16) ?: return null
            val g = clean[1].digitToIntOrNull(16) ?: return null
            val b = clean[2].digitToIntOrNull(16) ?: return null
            Color(
                red = (r * 17) / 255f,
                green = (g * 17) / 255f,
                blue = (b * 17) / 255f,
                alpha = 1f,
            )
        }
        6 -> {
            val rgb = clean.toLongOrNull(16) ?: return null
            Color(
                red = ((rgb shr 16) and 0xFF) / 255f,
                green = ((rgb shr 8) and 0xFF) / 255f,
                blue = (rgb and 0xFF) / 255f,
                alpha = 1f,
            )
        }
        8 -> {
            val argb = clean.toLongOrNull(16) ?: return null
            Color(
                alpha = ((argb shr 24) and 0xFF) / 255f,
                red = ((argb shr 16) and 0xFF) / 255f,
                green = ((argb shr 8) and 0xFF) / 255f,
                blue = (argb and 0xFF) / 255f,
            )
        }
        else -> null
    }
}

/** Computes the WCAG 2.1 contrast ratio between [first] and [second] (1.0 .. 21.0). */
fun liquidContrastRatio(first: Color, second: Color): Float {
    val l1 = max(first.luminance(), second.luminance())
    val l2 = min(first.luminance(), second.luminance())
    return (l1 + 0.05f) / (l2 + 0.05f)
}

private fun byteToHex(value: Int): String {
    val digits = "0123456789ABCDEF"
    val clamped = value.coerceIn(0, 255)
    return "${digits[clamped shr 4]}${digits[clamped and 0xF]}"
}

/**
 * Interactive 2D Saturation/Value + Hue spectrum color picker with optional alpha slider, hex
 * input, preset swatches, and WCAG contrast badges.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LiquidColorPicker(
    color: Color,
    onColorChange: (Color) -> Unit,
    modifier: Modifier = Modifier,
    showAlphaSlider: Boolean = false,
    showHexInput: Boolean = false,
    showContrastBadges: Boolean = false,
    presets: List<Color> = emptyList(),
    spectrumHeight: Dp = 188.dp,
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
) {
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop)
    val colorScheme = MaterialTheme.colorScheme
    val initialHsv = remember { color.toLiquidHsv(fallbackHue = 210f) }
    var hue by remember { mutableFloatStateOf(initialHsv.hue) }
    var saturation by remember { mutableFloatStateOf(initialHsv.saturation) }
    var brightness by remember { mutableFloatStateOf(initialHsv.value) }
    var alpha by remember { mutableFloatStateOf(color.alpha) }
    var hexText by remember { mutableStateOf(color.toLiquidHexString(includeAlpha = showAlphaSlider)) }

    // Synchronize external color changes (e.g., randomizer or preset button outside picker)
    LaunchedEffect(color) {
        val current = liquidHsvToColor(hue, saturation, brightness, alpha)
        if (
            abs(current.red - color.red) > 0.01f ||
                abs(current.green - color.green) > 0.01f ||
                abs(current.blue - color.blue) > 0.01f ||
                abs(current.alpha - color.alpha) > 0.01f
        ) {
            val next = color.toLiquidHsv(fallbackHue = hue)
            hue = next.hue
            saturation = next.saturation
            brightness = next.value
            alpha = next.alpha
            hexText = color.toLiquidHexString(includeAlpha = showAlphaSlider)
        }
    }

    fun emit(h: Float, s: Float, v: Float, a: Float) {
        hue = ((h % 360f) + 360f) % 360f
        saturation = s.coerceIn(0f, 1f)
        brightness = v.coerceIn(0f, 1f)
        alpha = a.coerceIn(0f, 1f)
        val emitted = liquidHsvToColor(hue, saturation, brightness, alpha)
        hexText = emitted.toLiquidHexString(includeAlpha = showAlphaSlider)
        onColorChange(emitted)
    }

    val pureHueColor = remember(hue) { liquidHsvToColor(hue, 1f, 1f) }
    val activeColor = remember(hue, saturation, brightness, alpha) {
        liquidHsvToColor(hue, saturation, brightness, alpha)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // 2D Saturation x Value touch spectrum
        Box(
            modifier =
                Modifier.fillMaxWidth()
                    .height(spectrumHeight)
                    .clip(RoundedRectangle(18.dp))
                    .pointerInput(Unit) {
                        detectTapGestures { pos ->
                            val s = (pos.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                            val v = 1f - (pos.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                            emit(hue, s, v, alpha)
                        }
                    }
                    .pointerInput(Unit) {
                        detectDragGestures { change, _ ->
                            change.consume()
                            val s = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                            val v = 1f - (change.position.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                            emit(hue, s, v, alpha)
                        }
                    },
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(brush = Brush.horizontalGradient(listOf(Color.White, pureHueColor)))
                drawRect(brush = Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
                val cx = saturation * size.width
                val cy = (1f - brightness) * size.height
                drawCircle(
                    color = Color.White,
                    radius = 11.dp.toPx(),
                    center = Offset(cx, cy),
                    style = Stroke(width = 3.dp.toPx()),
                )
                drawCircle(
                    color = Color.Black.copy(alpha = 0.45f),
                    radius = 13.dp.toPx(),
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.dp.toPx()),
                )
            }
        }

        // Hue spectrum bar
        Box(
            modifier =
                Modifier.fillMaxWidth()
                    .height(28.dp)
                    .clip(RoundedRectangle(14.dp))
                    .pointerInput(Unit) {
                        detectTapGestures { pos ->
                            val nextHue = (pos.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f) * 360f
                            emit(nextHue, saturation, brightness, alpha)
                        }
                    }
                    .pointerInput(Unit) {
                        detectDragGestures { change, _ ->
                            change.consume()
                            val nextHue =
                                (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f) * 360f
                            emit(nextHue, saturation, brightness, alpha)
                        }
                    },
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                    brush =
                        Brush.horizontalGradient(
                            listOf(
                                Color(0xFFFF0000),
                                Color(0xFFFFFF00),
                                Color(0xFF00FF00),
                                Color(0xFF00FFFF),
                                Color(0xFF0000FF),
                                Color(0xFFFF00FF),
                                Color(0xFFFF0000),
                            )
                        )
                )
                val thumbX = ((hue / 360f) * size.width).coerceIn(10.dp.toPx(), size.width - 10.dp.toPx())
                drawCircle(
                    color = Color.White,
                    radius = 10.dp.toPx(),
                    center = Offset(thumbX, size.height * 0.5f),
                    style = Stroke(width = 3.dp.toPx()),
                )
            }
        }

        if (showAlphaSlider) {
            LiquidSlider(
                title = "Alpha",
                valueLabel = "${(alpha * 100f).roundToInt()}%",
                value = alpha,
                onValueChange = { emit(hue, saturation, brightness, it) },
                valueRange = 0f..1f,
                backdrop = effectiveBackdrop,
            )
        }

        if (showHexInput) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier =
                        Modifier.size(40.dp)
                            .clip(CircleShape)
                            .background(activeColor)
                            .border(1.5.dp, colorScheme.outline.copy(alpha = 0.5f), CircleShape),
                )
                LiquidTextField(
                    value = hexText,
                    onValueChange = { input ->
                        hexText = input.uppercase().take(if (showAlphaSlider) 9 else 7)
                        parseLiquidHexColor(hexText)?.let { parsed ->
                            val next = parsed.toLiquidHsv(fallbackHue = hue)
                            hue = next.hue
                            saturation = next.saturation
                            brightness = next.value
                            alpha = if (showAlphaSlider) next.alpha else 1f
                            onColorChange(if (showAlphaSlider) parsed else parsed.copy(alpha = 1f))
                        }
                    },
                    placeholder = if (showAlphaSlider) "#AARRGGBB" else "#RRGGBB",
                    singleLine = true,
                    backdrop = effectiveBackdrop,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        if (showContrastBadges) {
            val onLight = remember(activeColor) { liquidContrastRatio(activeColor, Color.White) }
            val onDark = remember(activeColor) { liquidContrastRatio(activeColor, Color(0xFF101318)) }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LiquidBadge(
                    text = "Light ${formatRatioOneDecimal(onLight)}:1",
                    containerColor = colorScheme.surfaceContainerHigh,
                    contentColor = colorScheme.onSurface,
                )
                LiquidBadge(
                    text = "Dark ${formatRatioOneDecimal(onDark)}:1",
                    containerColor = colorScheme.surfaceContainerHigh,
                    contentColor = colorScheme.onSurface,
                )
            }
        }

        if (presets.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                presets.forEach { swatch ->
                    val isSelected =
                        abs(swatch.red - activeColor.red) < 0.02f &&
                            abs(swatch.green - activeColor.green) < 0.02f &&
                            abs(swatch.blue - activeColor.blue) < 0.02f
                    Box(
                        modifier =
                            Modifier.size(34.dp)
                                .clip(CircleShape)
                                .background(swatch)
                                .border(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color =
                                        if (isSelected) colorScheme.onSurface
                                        else colorScheme.outline.copy(alpha = 0.4f),
                                    shape = CircleShape,
                                )
                                .clickable {
                                    val next = swatch.toLiquidHsv(fallbackHue = hue)
                                    emit(next.hue, next.saturation, next.value, if (showAlphaSlider) swatch.alpha else 1f)
                                },
                    )
                }
            }
        }
    }
}

private fun formatRatioOneDecimal(ratio: Float): String {
    val tenths = (ratio * 10f).roundToInt()
    return "${tenths / 10}.${tenths % 10}"
}

/** Modal glass dialog hosting [LiquidColorPicker] with confirm and cancel actions. */
@Composable
fun LiquidColorPickerDialog(
    visible: Boolean,
    initialColor: Color,
    onColorSelected: (Color) -> Unit,
    onDismissRequest: () -> Unit,
    title: String = "Select Color",
    confirmLabel: String = "Apply",
    cancelLabel: String = "Cancel",
    showAlphaSlider: Boolean = false,
    showHexInput: Boolean = true,
    showContrastBadges: Boolean = true,
    presets: List<Color> = emptyList(),
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
) {
    if (!visible) return
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop)
    var draftColor by remember(initialColor) { mutableStateOf(initialColor) }

    LiquidDialog(
        onDismissRequest = onDismissRequest,
        title = title,
        backdrop = effectiveBackdrop,
        content = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                LiquidColorPicker(
                    color = draftColor,
                    onColorChange = { draftColor = it },
                    showAlphaSlider = showAlphaSlider,
                    showHexInput = showHexInput,
                    showContrastBadges = showContrastBadges,
                    presets = presets,
                    spectrumHeight = 160.dp,
                    backdrop = effectiveBackdrop,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    LiquidButton(
                        text = cancelLabel,
                        onClick = onDismissRequest,
                        variant = LiquidButtonVariant.Secondary,
                        size = LiquidButtonSize.Small,
                        backdrop = effectiveBackdrop,
                        modifier = Modifier.weight(1f),
                    )
                    LiquidButton(
                        text = confirmLabel,
                        onClick = {
                            onColorSelected(draftColor)
                            onDismissRequest()
                        },
                        variant = LiquidButtonVariant.Primary,
                        size = LiquidButtonSize.Small,
                        backdrop = effectiveBackdrop,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        },
    )
}
