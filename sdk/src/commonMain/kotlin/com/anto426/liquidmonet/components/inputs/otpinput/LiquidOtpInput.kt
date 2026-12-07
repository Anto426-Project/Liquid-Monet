package com.anto426.liquidmonet.components.inputs.otpinput

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anto426.liquidmonet.components.inputs.otpinput.motion.LiquidOtpInputMotion
import com.anto426.liquidmonet.components.internal.LiquidHapticCue
import com.anto426.liquidmonet.components.internal.performLiquidHaptic
import com.anto426.liquidmonet.glass.LiquidGlassRole
import com.anto426.liquidmonet.glass.liquidGlass
import com.anto426.liquidmonet.glass.resolveLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.runtime.LocalLiquidGlassPerformance
import com.anto426.liquidmonet.theme.LiquidGlassTheme
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.emptyBackdrop
import com.kyant.shapes.RoundedRectangle

/**
 * LiquidOtpInput - Radiant Optical Liquid Glass OTP / PIN Verification Cells Component.
 *
 * Features:
 * - Direct seamless touch focus across the entire cell strip via decorationBox.
 * - Solid text state synchronization with cursor pinning for smooth typing and backspace.
 * - Auto-completion callback ([onComplete]) triggered upon filling all slots.
 * - Saturated Monet accent glow and Snell refraction per cell.
 */
@Composable
fun LiquidOtpInput(
    otpValue: String,
    onOtpChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    length: Int = 4,
    obscureText: Boolean = false,
    enabled: Boolean = true,
    cellWidth: Dp = 48.dp,
    cellHeight: Dp = 56.dp,
    spacing: Dp = 10.dp,
    onComplete: ((String) -> Unit)? = null,
    backdrop: Backdrop = emptyBackdrop(),
) {
    require(length > 0) { "LiquidOtpInput length must be greater than zero." }
    require(cellWidth > 0.dp && cellHeight > 0.dp && spacing >= 0.dp) {
        "LiquidOtpInput cell dimensions must be positive and spacing cannot be negative."
    }

    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val hapticFeedback = LocalHapticFeedback.current
    val performance = LocalLiquidGlassPerformance.current
    val colorScheme = MaterialTheme.colorScheme
    val glassColors = LiquidGlassTheme.colors
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop)

    var isFocused by remember { mutableStateOf(false) }
    val normalizedOtp =
        remember(otpValue, length) {
            otpValue.filter { it.isDigit() }.take(length)
        }

    val textFieldState = rememberTextFieldState(initialText = normalizedOtp)
    val latestNormalizedOtp by rememberUpdatedState(normalizedOtp)
    val latestOnOtpChange by rememberUpdatedState(onOtpChange)
    val latestOnComplete by rememberUpdatedState(onComplete)
    var lastCompletedOtp by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(normalizedOtp) {
        if (textFieldState.text.toString() != normalizedOtp) {
            textFieldState.setTextAndPlaceCursorAtEnd(normalizedOtp)
        }
        if (normalizedOtp.length < length && lastCompletedOtp != null) {
            lastCompletedOtp = null
        }
    }

    LaunchedEffect(textFieldState, length) {
        var previousText = textFieldState.text.toString()
        snapshotFlow { textFieldState.text.toString() }.collect { currentText ->
            val filtered = currentText.filter { it.isDigit() }.take(length)
            if (filtered != currentText) {
                textFieldState.setTextAndPlaceCursorAtEnd(filtered)
                return@collect
            }
            if (filtered != previousText) {
                if (filtered.length > previousText.length) {
                    hapticFeedback.performLiquidHaptic(LiquidHapticCue.Input)
                }
                previousText = filtered
                if (filtered != latestNormalizedOtp) {
                    latestOnOtpChange(filtered)
                }
                if (filtered.length == length && lastCompletedOtp != filtered) {
                    lastCompletedOtp = filtered
                    latestOnComplete?.invoke(filtered)
                } else if (filtered.length < length) {
                    lastCompletedOtp = null
                }
            }
        }
    }

    val otpInputTransformation =
        remember(length) {
            InputTransformation {
                val raw = asCharSequence().toString()
                val filtered = raw.filter { it.isDigit() }.take(length)
                if (filtered != raw) {
                    replace(0, this.length, filtered)
                }
            }
        }

    BasicTextField(
        state = textFieldState,
        inputTransformation = otpInputTransformation,
        modifier =
            modifier.focusRequester(focusRequester).onFocusChanged { isFocused = it.isFocused },
        lineLimits = TextFieldLineLimits.SingleLine,
        keyboardOptions =
            KeyboardOptions(
                keyboardType = KeyboardType.NumberPassword,
                imeAction = ImeAction.Done,
            ),
        onKeyboardAction =
            KeyboardActionHandler {
                keyboardController?.hide()
                val currentOtp = textFieldState.text.toString()
                if (currentOtp.length == length && lastCompletedOtp != currentOtp) {
                    lastCompletedOtp = currentOtp
                    latestOnComplete?.invoke(currentOtp)
                }
            },
        cursorBrush = SolidColor(Color.Transparent),
        enabled = enabled,
        decorator =
            TextFieldDecorator {
                BoxWithConstraints(contentAlignment = Alignment.Center) {
                    val density = LocalDensity.current
                    val layout = resolveLiquidOtpLayout(
                        length = length,
                        availableWidth = if (constraints.hasBoundedWidth) maxWidth else null,
                        preferredCellWidth = cellWidth,
                        preferredCellHeight = cellHeight,
                        preferredSpacing = spacing,
                        fontScale = density.fontScale,
                    )
                    val cellShape = remember(layout.cornerRadius) { RoundedRectangle(layout.cornerRadius) }
                    val currentOtp = textFieldState.text.toString()
                    FlowRow(
                        modifier = Modifier
                            .padding(vertical = 3.dp)
                            .graphicsLayer(clip = false),
                        horizontalArrangement = Arrangement.spacedBy(layout.spacing, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(layout.spacing),
                        maxItemsInEachRow = layout.columns,
                    ) {
                        for (i in 0 until length) {
                            val rawChar = currentOtp.getOrNull(i)?.toString() ?: ""
                        val displayChar = if (obscureText && rawChar.isNotEmpty()) "\u2022" else rawChar
                        val isCurrent =
                            isFocused &&
                                (currentOtp.length == i ||
                                    (i == length - 1 && currentOtp.length == length))
                        val isFilled = i < currentOtp.length

                        val borderColor by
                            LiquidOtpInputMotion.animateColorPrimary(
                                targetValue =
                                    when {
                                        isCurrent -> colorScheme.primary
                                        isFilled ->
                                            colorScheme.primary.copy(
                                                alpha = glassColors.focusIndicator.alpha * 0.72f
                                            )
                                        else -> glassColors.outline
                                    },
                                performance = performance,
                                label = "otpBorder_$i",
                            )

                        val targetContainerColor =
                            when {
                                isCurrent -> glassColors.accentContainer
                                isFilled ->
                                    colorScheme.primary.copy(alpha = glassColors.neutralContainer.alpha)
                                else -> Color.Transparent
                            }
                        val containerColor by
                            LiquidOtpInputMotion.animateColorSecondary(
                                targetValue = targetContainerColor,
                                performance = performance,
                                label = "otpContainer_$i",
                            )
                        val cellScale by
                            LiquidOtpInputMotion.animateFloat(
                                targetValue =
                                    when {
                                        isCurrent -> 1.06f
                                        isFilled -> 1f
                                        else -> 0.94f
                                    },
                                performance = performance,
                                label = "otpCellScale_$i",
                            )
                        val cellLift by
                            LiquidOtpInputMotion.animateDpPrimary(
                                targetValue = if (isCurrent) (-2).dp else 0.dp,
                                performance = performance,
                                label = "otpCellLift_$i",
                            )
                        val borderWidth by
                            LiquidOtpInputMotion.animateDpSecondary(
                                targetValue = if (isCurrent) 2.dp else 1.dp,
                                performance = performance,
                                label = "otpBorderWidth_$i",
                            )

                        Box(
                            modifier =
                                Modifier.size(width = layout.cellWidth, height = layout.cellHeight)
                                    .graphicsLayer {
                                        scaleX = cellScale
                                        scaleY = cellScale
                                        translationY = cellLift.toPx()
                                    }
                                    .liquidGlass(
                                        backdrop = effectiveBackdrop,
                                        shape = cellShape,
                                        role = LiquidGlassRole.Control,
                                        containerColor = containerColor,
                                    )
                                    .border(
                                        width = borderWidth,
                                        color = borderColor,
                                        shape = cellShape,
                                    ),
                            contentAlignment = Alignment.Center,
                        ) {
                            AnimatedContent(
                                targetState = displayChar,
                                transitionSpec = LiquidOtpInputMotion.contentTransition(performance),
                                contentAlignment = Alignment.Center,
                                label = "otpDigit_$i",
                            ) { digit ->
                                Text(
                                    text = digit,
                                    maxLines = 1,
                                    softWrap = false,
                                    style =
                                        TextStyle(
                                            color =
                                                if (isFilled) {
                                                    colorScheme.primary
                                                } else {
                                                    colorScheme.onSurface
                                                },
                                            fontSize = layout.digitFontSizeSp.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                        ),
                                )
                            }
                        }
                    }
                }
            }
        },
    )
}

internal data class LiquidOtpLayoutMetrics(
    val cellWidth: Dp,
    val cellHeight: Dp,
    val spacing: Dp,
    val cornerRadius: Dp,
    val digitFontSizeSp: Float,
    val columns: Int,
)

internal fun resolveLiquidOtpLayout(
    length: Int,
    availableWidth: Dp?,
    preferredCellWidth: Dp,
    preferredCellHeight: Dp,
    preferredSpacing: Dp,
    fontScale: Float = 1f,
): LiquidOtpLayoutMetrics {
    val safeFontScale = fontScale.coerceAtLeast(1f)
    val minSingleRowCellWidth = 30.dp
    val minSingleRowSpacing = minOf(preferredSpacing, 4.dp)
    // Keep slight horizontal margin so the 1.06x active scale on edge cells never clips.
    val activeScaleMargin = 4.dp

    val resolvedSpacing: Dp
    val resolvedWidth: Dp
    val resolvedHeight: Dp
    val columns: Int

    if (availableWidth == null) {
        resolvedSpacing = preferredSpacing
        resolvedWidth = preferredCellWidth
        resolvedHeight = preferredCellHeight
        columns = length
    } else {
        val usableWidth = (availableWidth - activeScaleMargin).coerceAtLeast(0.dp)
        val gapCount = (length - 1).coerceAtLeast(0)
        val desiredTotalWidth = preferredCellWidth * length + preferredSpacing * gapCount

        if (desiredTotalWidth <= usableWidth || length == 1) {
            resolvedSpacing = preferredSpacing
            resolvedWidth = if (length == 1) {
                minOf(preferredCellWidth, usableWidth.coerceAtLeast(minSingleRowCellWidth))
            } else {
                preferredCellWidth
            }
            resolvedHeight = preferredCellHeight
            columns = length
        } else {
            // Shrink spacing and cell width proportionally first so 4-8 digit PIN/OTP fields
            // stay on one crisp horizontal row even on compact 320-360dp devices.
            val shrinkFactor = if (desiredTotalWidth > 0.dp) {
                (usableWidth / desiredTotalWidth).coerceIn(0f, 1f)
            } else {
                1f
            }
            val proportionalSpacing =
                (preferredSpacing * shrinkFactor).coerceIn(minSingleRowSpacing, preferredSpacing)
            val proportionalCellWidth = (usableWidth - proportionalSpacing * gapCount) / length

            if (proportionalCellWidth >= minSingleRowCellWidth) {
                resolvedSpacing = proportionalSpacing
                resolvedWidth = minOf(preferredCellWidth, proportionalCellWidth)
                val widthRatio = (resolvedWidth / preferredCellWidth).coerceIn(0.76f, 1f)
                resolvedHeight = (preferredCellHeight * widthRatio).coerceAtLeast(42.dp)
                columns = length
            } else {
                val tightCellWidth = (usableWidth - minSingleRowSpacing * gapCount) / length
                if (tightCellWidth >= minSingleRowCellWidth) {
                    resolvedSpacing = minSingleRowSpacing
                    resolvedWidth = minOf(preferredCellWidth, tightCellWidth)
                    val widthRatio = (resolvedWidth / preferredCellWidth).coerceIn(0.76f, 1f)
                    resolvedHeight = (preferredCellHeight * widthRatio).coerceAtLeast(42.dp)
                    columns = length
                } else {
                    // Wrap only when single-row cells would become narrower than 30dp.
                    val wrapSpacing = minOf(preferredSpacing, 6.dp)
                    val minWrapWidth = minOf(preferredCellWidth, 36.dp)
                    val capacity = ((usableWidth + wrapSpacing) / (minWrapWidth + wrapSpacing))
                        .toInt()
                        .coerceAtLeast(1)
                    val rows = (length + capacity - 1) / capacity
                    columns = (length + rows - 1) / rows
                    val rowGapCount = (columns - 1).coerceAtLeast(0)
                    val rowCellWidth = ((usableWidth - wrapSpacing * rowGapCount) / columns)
                        .coerceIn(minSingleRowCellWidth, preferredCellWidth)
                    resolvedSpacing = wrapSpacing
                    resolvedWidth = rowCellWidth
                    val widthRatio = (resolvedWidth / preferredCellWidth).coerceIn(0.76f, 1f)
                    resolvedHeight = (preferredCellHeight * widthRatio).coerceAtLeast(42.dp)
                }
            }
        }
    }

    val cornerRadius = (resolvedWidth * 0.34f).coerceIn(10.dp, 16.dp)
    val maxGlyphDp = minOf(resolvedWidth * 0.56f, resolvedHeight * 0.48f)
    val digitFontSizeSp = minOf(22f, maxGlyphDp.value / safeFontScale).coerceIn(14f, 22f)

    return LiquidOtpLayoutMetrics(
        cellWidth = resolvedWidth,
        cellHeight = resolvedHeight,
        spacing = resolvedSpacing,
        cornerRadius = cornerRadius,
        digitFontSizeSp = digitFontSizeSp,
        columns = columns,
    )
}
