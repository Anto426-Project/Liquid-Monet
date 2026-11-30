package com.anto426.liquidmonet.components.pickers.datepicker

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anto426.liquidmonet.components.internal.liquidControlInteractive
import com.anto426.liquidmonet.components.internal.rememberLiquidControlHighlight
import com.anto426.liquidmonet.components.pickers.datepicker.state.LiquidDatePickerLabels
import com.anto426.liquidmonet.glass.emptyLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.resolveLiquidGlassBackdrop
import com.anto426.liquidmonet.icons.LiquidIcons
import com.anto426.liquidmonet.theme.LiquidGlassTheme
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.RoundedRectangle
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
/** LiquidDatePickerField - Liquid Glass Date Input Trigger Field. */
@Composable
fun LiquidDatePickerField(
    selectedDate: LocalDate?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    labels: LiquidDatePickerLabels = LiquidDatePickerLabels.Default,
    label: String = labels.fieldLabel,
    placeholder: String = labels.fieldPlaceholder,
    enabled: Boolean = true,
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
) {
    val interactiveHighlight = rememberLiquidControlHighlight()
    val colorScheme = MaterialTheme.colorScheme
    val glassColors = LiquidGlassTheme.colors
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop)
    val shape = RoundedRectangle(20.dp)
    val borderColor =
        if (enabled) glassColors.outline
        else glassColors.outline.copy(alpha = glassColors.outline.alpha * 0.55f)

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val useCompactMonth = maxWidth < 215.dp
        val formattedDate =
            remember(selectedDate, useCompactMonth, labels) {
                selectedDate?.let { date ->
                    val month =
                        if (useCompactMonth) labels.shortMonthNames[date.month.number - 1]
                        else labels.monthNames[date.month.number - 1]
                    "${date.day} $month ${date.year}"
                }
            }

        Row(
            modifier =
                Modifier.fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .liquidControlInteractive(
                        enabled = enabled,
                        interactiveHighlight = interactiveHighlight,
                        shape = shape,
                        backdrop = effectiveBackdrop,
                        onClick = onClick,
                    )
                    .border(width = 1.dp, color = borderColor, shape = shape)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = LiquidIcons.Calendar,
                contentDescription = label,
                tint = if (enabled) colorScheme.primary else glassColors.disabledContent,
                modifier = Modifier.size(20.dp),
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                if (formattedDate != null) {
                    Text(
                        text = label,
                        style =
                            MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                lineHeight = 14.sp,
                            ),
                        color =
                            if (enabled) glassColors.secondaryContent
                            else glassColors.disabledContent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = formattedDate,
                        style =
                            MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 14.sp,
                                lineHeight = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum",
                            ),
                        color = if (enabled) colorScheme.onSurface else glassColors.disabledContent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                } else {
                    Text(
                        text = placeholder,
                        style =
                            MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 14.sp,
                                lineHeight = 18.sp,
                            ),
                        color = glassColors.secondaryContent.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Icon(
                imageVector = LiquidIcons.ChevronRight,
                contentDescription = null,
                tint = if (enabled) glassColors.secondaryContent else glassColors.disabledContent,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
