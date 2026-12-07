package com.anto426.liquidmonet.components.inputs.autocomplete

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.anto426.liquidmonet.components.display.divider.LiquidDivider
import com.anto426.liquidmonet.components.inputs.textfield.LiquidTextField
import com.anto426.liquidmonet.glass.LiquidGlassRole
import com.anto426.liquidmonet.glass.emptyLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.liquidGlass
import com.anto426.liquidmonet.glass.resolveLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.runtime.LocalLiquidGlassPerformance
import com.anto426.liquidmonet.icons.LiquidIcons
import com.anto426.liquidmonet.motion.LiquidMotion
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.RoundedRectangle

/**
 * Pure filtering and ranking helper for [LiquidAutocompleteField]: prioritizes prefix matches
 * over substring matches and limits output to [maxResults].
 */
fun <T> filterLiquidAutocompleteSuggestions(
    query: String,
    suggestions: List<T>,
    labelProvider: (T) -> String,
    maxResults: Int = 6,
    showAllWhenBlank: Boolean = true,
): List<T> {
    if (maxResults <= 0) return emptyList()
    val needle = query.trim()
    if (needle.isEmpty()) {
        return if (showAllWhenBlank) suggestions.take(maxResults) else emptyList()
    }
    val prefixMatches = mutableListOf<T>()
    val containsMatches = mutableListOf<T>()
    for (item in suggestions) {
        val label = labelProvider(item)
        when {
            label.startsWith(needle, ignoreCase = true) -> prefixMatches += item
            label.contains(needle, ignoreCase = true) -> containsMatches += item
        }
    }
    return (prefixMatches + containsMatches).take(maxResults)
}

/**
 * IME-safe glass autocomplete text field with live filtered suggestions, query highlight,
 * clear button, and empty-result state.
 */
@Composable
fun <T> LiquidAutocompleteField(
    value: String,
    onValueChange: (String) -> Unit,
    suggestions: List<T>,
    onSuggestionSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    labelProvider: (T) -> String = { it.toString() },
    supportingProvider: ((T) -> String?)? = null,
    label: String? = null,
    placeholder: String = "Search...",
    emptySuggestionText: String = "No matching suggestions",
    maxVisibleSuggestions: Int = 5,
    showAllWhenBlank: Boolean = false,
    enabled: Boolean = true,
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
) {
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop)
    val performance = LocalLiquidGlassPerformance.current
    val colorScheme = MaterialTheme.colorScheme
    var isFocused by remember { mutableStateOf(false) }
    val shape = remember { RoundedRectangle(20.dp) }

    val filtered =
        remember(value, suggestions, maxVisibleSuggestions, showAllWhenBlank) {
            filterLiquidAutocompleteSuggestions(
                query = value,
                suggestions = suggestions,
                labelProvider = labelProvider,
                maxResults = maxVisibleSuggestions,
                showAllWhenBlank = showAllWhenBlank,
            )
        }
    val showPanel = enabled && isFocused && (value.isNotBlank() || (showAllWhenBlank && filtered.isNotEmpty()))

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        LiquidTextField(
            value = value,
            onValueChange = onValueChange,
            label = label,
            placeholder = placeholder,
            singleLine = true,
            enabled = enabled,
            leadingIcon = LiquidIcons.Search,
            trailingIcon = if (value.isNotEmpty()) LiquidIcons.Close else null,
            onTrailingIconClick = if (value.isNotEmpty()) ({ onValueChange("") }) else null,
            backdrop = effectiveBackdrop,
            modifier =
                Modifier.fillMaxWidth().onFocusChanged { focusState ->
                    isFocused = focusState.isFocused
                },
        )

        AnimatedVisibility(
            visible = showPanel,
            enter =
                fadeIn(LiquidMotion.tween(performance, LiquidMotion.FastDurationMillis)) +
                    expandVertically(LiquidMotion.spring(performance)),
            exit =
                fadeOut(LiquidMotion.tween(performance, 120)) +
                    shrinkVertically(LiquidMotion.spring(performance)),
        ) {
            Column(
                modifier =
                    Modifier.fillMaxWidth()
                        .liquidGlass(
                            backdrop = effectiveBackdrop,
                            shape = shape,
                            role = LiquidGlassRole.Sheet,
                        )
                        .padding(vertical = 6.dp),
            ) {
                if (filtered.isEmpty()) {
                    Text(
                        text = emptySuggestionText,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    )
                } else {
                    val needle = value.trim()
                    filtered.forEachIndexed { index, item ->
                        val itemLabel = labelProvider(item)
                        val supporting = supportingProvider?.invoke(item)
                        val highlighted =
                            remember(itemLabel, needle, colorScheme.primary) {
                                val matchIndex =
                                    if (needle.isNotEmpty()) itemLabel.indexOf(needle, ignoreCase = true)
                                    else -1
                                buildAnnotatedString {
                                    if (matchIndex >= 0) {
                                        append(itemLabel.substring(0, matchIndex))
                                        withStyle(
                                            SpanStyle(
                                                color = colorScheme.primary,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        ) {
                                            append(
                                                itemLabel.substring(
                                                    matchIndex,
                                                    (matchIndex + needle.length).coerceAtMost(itemLabel.length),
                                                )
                                            )
                                        }
                                        append(
                                            itemLabel.substring(
                                                (matchIndex + needle.length).coerceAtMost(itemLabel.length)
                                            )
                                        )
                                    } else {
                                        append(itemLabel)
                                    }
                                }
                            }

                        Row(
                            modifier =
                                Modifier.fillMaxWidth()
                                    .clickable {
                                        onValueChange(itemLabel)
                                        onSuggestionSelected(item)
                                        isFocused = false
                                    }
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = highlighted,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (!supporting.isNullOrBlank()) {
                                    Text(
                                        text = supporting,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                        if (index < filtered.lastIndex) {
                            LiquidDivider()
                        }
                    }
                }
            }
        }
    }
}
