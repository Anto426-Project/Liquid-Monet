package com.anto426.liquidmonet.components.inputs.searchbar

import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anto426.liquidmonet.components.inputs.searchbar.motion.LiquidSearchBarMotion
import com.anto426.liquidmonet.components.inputs.splitclearbutton.LiquidSplitClearButton
import com.anto426.liquidmonet.glass.LiquidGlassRole
import com.anto426.liquidmonet.glass.liquidGlass
import com.anto426.liquidmonet.glass.resolveLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.runtime.LocalLiquidGlassPerformance
import com.anto426.liquidmonet.icons.LiquidIcons
import com.anto426.liquidmonet.theme.LiquidGlassTheme
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.emptyBackdrop
import com.kyant.shapes.Capsule
import kotlin.math.PI
import kotlin.math.sin

/**
 * LiquidSearchBar - Optical Liquid Glass Search Bar. Features Snell lens refraction, Monet dynamic
 * chromatic luminescence, smooth focus glow, live query clearing, and 360-degree omnidirectional
 * liquid touch dynamics.
 */
@Composable
fun LiquidSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholderText: String = "Cerca...",
    enabled: Boolean = true,
    backdrop: Backdrop = emptyBackdrop(),
    onClose: (() -> Unit)? = null,
    onSearch: ((String) -> Unit)? = null,
    searchIconContentDescription: String? = "Cerca",
) {
    val performance = LocalLiquidGlassPerformance.current
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val textFieldState = rememberTextFieldState(initialText = query)
    val latestQuery by rememberUpdatedState(query)
    val latestOnQueryChange by rememberUpdatedState(onQueryChange)
    val latestOnSearch by rememberUpdatedState(onSearch)

    LaunchedEffect(query) {
        if (textFieldState.text.toString() != query) {
            textFieldState.setTextAndPlaceCursorAtEnd(query)
        }
    }
    LaunchedEffect(textFieldState) {
        snapshotFlow { textFieldState.text.toString() }.collect { current ->
            if (current != latestQuery) {
                latestOnQueryChange(current)
            }
        }
    }

    val colorScheme = MaterialTheme.colorScheme
    val contentColor = colorScheme.onSurface
    val primaryColor = colorScheme.primary
    val glassColors = LiquidGlassTheme.colors
    val placeholderColor = glassColors.secondaryContent
    val shape = Capsule()

    val animatedBorderColor by
        LiquidSearchBarMotion.animateColor(
            targetValue =
                when {
                    isFocused -> glassColors.focusIndicator
                    enabled -> glassColors.outline
                    else -> glassColors.outline.copy(alpha = glassColors.outline.alpha * 0.55f)
                },
            performance = performance,
            label = "searchBorderColor",
        )
    val borderWidth = if (isFocused) 1.5.dp else 1.dp

    // Fluid recoil on the main capsule as the water drop separates.
    // Keep as State<Float> so the read is deferred to graphicsLayer (0 recompositions per frame).
    val currentText = textFieldState.text.toString()
    val dropletSeparating = currentText.isNotEmpty()
    val recoilProgress =
        LiquidSearchBarMotion.animateFloat(
            targetValue = if (dropletSeparating) 1f else 0f,
            performance = performance,
            label = "searchBarRecoil",
        )

    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop)

    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = 54.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicTextField(
            state = textFieldState,
            modifier =
                Modifier.weight(1f)
                    .heightIn(min = 54.dp)
                    .graphicsLayer {
                        val recoilWave = sin(recoilProgress.value.coerceIn(0f, 1f) * PI).toFloat()
                        scaleX = 1f - recoilWave * 0.018f
                        scaleY = 1f + recoilWave * 0.012f
                        transformOrigin =
                            TransformOrigin(
                                1f,
                                0.5f,
                            ) // Pinches slightly at right contact point as the drop detaches
                    }
                    .liquidGlass(
                        backdrop = effectiveBackdrop,
                        shape = shape,
                        role = LiquidGlassRole.Control,
                    )
                    .border(width = borderWidth, color = animatedBorderColor, shape = shape),
            enabled = enabled,
            lineLimits = TextFieldLineLimits.SingleLine,
            textStyle =
                TextStyle(
                    color = contentColor,
                    fontSize = 15.5.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Medium,
                ),
            cursorBrush = SolidColor(primaryColor),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            onKeyboardAction =
                KeyboardActionHandler {
                    latestOnSearch?.invoke(textFieldState.text.toString())
                },
            interactionSource = interactionSource,
            decorator =
                TextFieldDecorator { innerTextField ->
                    Row(
                        modifier =
                            Modifier.fillMaxWidth().heightIn(min = 54.dp).padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start,
                    ) {
                        Icon(
                            imageVector = LiquidIcons.Search,
                            contentDescription = searchIconContentDescription,
                            tint = if (isFocused) primaryColor else contentColor.copy(alpha = 0.70f),
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Box(
                            modifier = Modifier.weight(1f).padding(vertical = 10.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            if (textFieldState.text.isEmpty()) {
                                Text(
                                    text = placeholderText,
                                    style =
                                        TextStyle(
                                            color = placeholderColor,
                                            fontSize = 15.5.sp,
                                            lineHeight = 20.sp,
                                            fontWeight = FontWeight.Normal,
                                        ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            innerTextField()
                        }
                    }
                },
        )

        LiquidSplitClearButton(
            visible = currentText.isNotEmpty(),
            onClick = {
                textFieldState.setTextAndPlaceCursorAtEnd("")
                onQueryChange("")
            },
            size = 54.dp,
            backdrop = effectiveBackdrop,
            enabled = enabled,
        )
    }
}
