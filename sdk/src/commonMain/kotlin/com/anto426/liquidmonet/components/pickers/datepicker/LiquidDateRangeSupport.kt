package com.anto426.liquidmonet.components.pickers.datepicker

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.anto426.liquidmonet.components.buttons.button.LiquidButton
import com.anto426.liquidmonet.components.buttons.button.LiquidButtonSize
import com.anto426.liquidmonet.components.buttons.button.LiquidButtonVariant
import com.anto426.liquidmonet.components.buttons.iconbutton.LiquidIconButton
import com.anto426.liquidmonet.components.buttons.iconbutton.LiquidIconButtonVariant
import com.anto426.liquidmonet.components.cards.card.LiquidCard
import com.anto426.liquidmonet.components.display.divider.LiquidDivider
import com.anto426.liquidmonet.components.feedback.dialog.LiquidDialog
import com.anto426.liquidmonet.components.internal.LiquidHapticCue
import com.anto426.liquidmonet.components.internal.performLiquidHaptic
import com.anto426.liquidmonet.components.pickers.datepicker.state.LiquidDatePickerFilter
import com.anto426.liquidmonet.components.pickers.datepicker.state.LiquidDatePickerLabels
import com.anto426.liquidmonet.components.pickers.datepicker.state.currentLocalDate
import com.anto426.liquidmonet.glass.emptyLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.resolveLiquidGlassBackdrop
import com.anto426.liquidmonet.icons.LiquidIcons
import com.anto426.liquidmonet.theme.LiquidGlassTheme
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.RoundedRectangle
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number

/** Ordered date range model used by the range overloads of [LiquidDatePicker]. */
@Immutable
data class LiquidDateRange(
    val start: LocalDate? = null,
    val end: LocalDate? = null,
) {
    val isComplete: Boolean
        get() = start != null && end != null

    /** Returns a normalized range guaranteeing `start <= end` when both endpoints exist. */
    fun normalized(): LiquidDateRange =
        if (start != null && end != null && end < start) {
            LiquidDateRange(start = end, end = start)
        } else {
            this
        }

    /** Inclusive day count when both endpoints are set, or `null` otherwise. */
    val dayCount: Int?
        get() {
            val n = normalized()
            val s = n.start ?: return null
            val e = n.end ?: return null
            return (e.toEpochDays() - s.toEpochDays()).toInt() + 1
        }

    fun contains(date: LocalDate): Boolean {
        val n = normalized()
        val s = n.start ?: return false
        val e = n.end ?: return date == s
        return date >= s && date <= e
    }

    /** Computes the next range when a user taps [date] on the calendar grid. */
    fun withTappedDate(date: LocalDate): LiquidDateRange {
        val n = normalized()
        return when {
            n.start == null -> LiquidDateRange(start = date, end = null)
            n.end != null -> LiquidDateRange(start = date, end = null)
            date < n.start -> LiquidDateRange(start = date, end = n.start)
            else -> LiquidDateRange(start = n.start, end = date)
        }
    }

    fun formatCompact(): String {
        val n = normalized()
        val s = n.start ?: return ""
        val startStr = "${s.day.toString().padStart(2, '0')}/${s.month.number.toString().padStart(2, '0')}/${s.year}"
        val e = n.end ?: return "$startStr – …"
        val endStr = "${e.day.toString().padStart(2, '0')}/${e.month.number.toString().padStart(2, '0')}/${e.year}"
        return "$startStr – $endStr"
    }
}

internal fun liquidDaysInMonth(year: Int, month: Int): Int =
    when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if ((year % 4 == 0 && year % 100 != 0) || year % 400 == 0) 29 else 28
        else -> 30
    }

internal fun liquidMondayFirstOffset(year: Int, month: Int): Int {
    val firstDay = LocalDate(year, month, 1)
    return when (firstDay.dayOfWeek) {
        DayOfWeek.MONDAY -> 0
        DayOfWeek.TUESDAY -> 1
        DayOfWeek.WEDNESDAY -> 2
        DayOfWeek.THURSDAY -> 3
        DayOfWeek.FRIDAY -> 4
        DayOfWeek.SATURDAY -> 5
        DayOfWeek.SUNDAY -> 6
    }
}

/**
 * Date range overload of [LiquidDatePicker] highlighting `start..end` with a continuous pill band
 * and circular endpoint markers.
 */
@Composable
fun LiquidDatePicker(
    range: LiquidDateRange,
    onRangeChange: (LiquidDateRange) -> Unit,
    modifier: Modifier = Modifier,
    labels: LiquidDatePickerLabels = LiquidDatePickerLabels.Default,
    filter: LiquidDatePickerFilter = LiquidDatePickerFilter.All,
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
) {
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop)
    val colorScheme = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    val today = remember { currentLocalDate() }
    val normalized = remember(range) { range.normalized() }
    val anchorDate = normalized.start ?: today
    var displayedYear by remember { mutableIntStateOf(anchorDate.year) }
    var displayedMonth by remember { mutableIntStateOf(anchorDate.month.number) }

    val daysCount = remember(displayedYear, displayedMonth) { liquidDaysInMonth(displayedYear, displayedMonth) }
    val leadingBlanks = remember(displayedYear, displayedMonth) { liquidMondayFirstOffset(displayedYear, displayedMonth) }
    val totalCells = ((leadingBlanks + daysCount + 6) / 7) * 7

    LiquidCard(
        modifier = modifier.fillMaxWidth(),
        backdrop = effectiveBackdrop,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LiquidIconButton(
                    icon = LiquidIcons.ChevronLeft,
                    contentDescription = labels.previousMonthDescription,
                    onClick = {
                        if (displayedMonth == 1) {
                            displayedMonth = 12
                            displayedYear -= 1
                        } else {
                            displayedMonth -= 1
                        }
                    },
                    variant = LiquidIconButtonVariant.Standard,
                    size = 36.dp,
                    backdrop = effectiveBackdrop,
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${labels.monthNames[displayedMonth - 1]} $displayedYear",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface,
                    )
                    val summary = normalized.formatCompact().ifBlank { labels.emptySelection }
                    Text(
                        text =
                            if (normalized.dayCount != null) "$summary (${normalized.dayCount}d)"
                            else summary,
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = colorScheme.primary,
                    )
                }
                LiquidIconButton(
                    icon = LiquidIcons.ChevronRight,
                    contentDescription = labels.nextMonthDescription,
                    onClick = {
                        if (displayedMonth == 12) {
                            displayedMonth = 1
                            displayedYear += 1
                        } else {
                            displayedMonth += 1
                        }
                    },
                    variant = LiquidIconButtonVariant.Standard,
                    size = 36.dp,
                    backdrop = effectiveBackdrop,
                )
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                labels.weekdayInitials.forEach { dayLabel ->
                    Text(
                        text = dayLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            val rows = totalCells / 7
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (row in 0 until rows) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        for (col in 0 until 7) {
                            val cellIndex = row * 7 + col
                            val dayNumber = cellIndex - leadingBlanks + 1
                            if (dayNumber !in 1..daysCount) {
                                Box(modifier = Modifier.weight(1f).height(38.dp))
                            } else {
                                val date = LocalDate(displayedYear, displayedMonth, dayNumber)
                                val selectable = filter.isSelectableDate(date)
                                val isStart = normalized.start == date
                                val isEnd = normalized.end == date
                                val isSingleSelected = isStart && (normalized.end == null || isEnd)
                                val isInRange = normalized.contains(date)
                                val isBetween = isInRange && !isStart && !isEnd

                                val bandShape =
                                    when {
                                        isSingleSelected -> CircleShape
                                        isStart -> RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp)
                                        isEnd -> RoundedCornerShape(topEnd = 20.dp, bottomEnd = 20.dp)
                                        else -> RoundedCornerShape(0.dp)
                                    }

                                Box(
                                    modifier =
                                        Modifier.weight(1f)
                                            .height(38.dp)
                                            .then(
                                                if (isInRange && !isSingleSelected) {
                                                    Modifier.background(
                                                        colorScheme.primary.copy(alpha = 0.16f),
                                                        bandShape,
                                                    )
                                                } else {
                                                    Modifier
                                                }
                                            )
                                            .clickable(enabled = selectable) {
                                                haptic.performLiquidHaptic(LiquidHapticCue.Selection)
                                                onRangeChange(normalized.withTappedDate(date))
                                            },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    val endpoint = isStart || isEnd
                                    Box(
                                        modifier =
                                            Modifier.size(34.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    when {
                                                        endpoint -> colorScheme.primary
                                                        date == today && !isBetween ->
                                                            colorScheme.primary.copy(alpha = 0.12f)
                                                        else -> Color.Transparent
                                                    }
                                                ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = dayNumber.toString(),
                                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                            fontWeight = if (endpoint || date == today) FontWeight.Bold else FontWeight.Medium,
                                            color =
                                                when {
                                                    !selectable -> colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                                    endpoint -> colorScheme.onPrimary
                                                    isBetween -> colorScheme.primary
                                                    else -> colorScheme.onSurface
                                                },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (normalized.start != null) {
                LiquidDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    LiquidButton(
                        text = labels.clearAction,
                        onClick = { onRangeChange(LiquidDateRange()) },
                        variant = LiquidButtonVariant.Text,
                        size = LiquidButtonSize.Small,
                        backdrop = effectiveBackdrop,
                    )
                }
            }
        }
    }
}

/** Date range overload of [LiquidDatePickerDialog] with Cancel/Confirm actions. */
@Composable
fun LiquidDatePickerDialog(
    visible: Boolean,
    initialRange: LiquidDateRange,
    onRangeSelected: (LiquidDateRange) -> Unit,
    onDismissRequest: () -> Unit,
    title: String = "Select Date Range",
    labels: LiquidDatePickerLabels = LiquidDatePickerLabels.Default,
    filter: LiquidDatePickerFilter = LiquidDatePickerFilter.All,
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
) {
    if (!visible) return
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop)
    var draft by remember(initialRange) { mutableStateOf(initialRange.normalized()) }

    LiquidDialog(
        onDismissRequest = onDismissRequest,
        title = title,
        backdrop = effectiveBackdrop,
        content = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                LiquidDatePicker(
                    range = draft,
                    onRangeChange = { draft = it },
                    labels = labels,
                    filter = filter,
                    backdrop = effectiveBackdrop,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    LiquidButton(
                        text = labels.cancelAction,
                        onClick = onDismissRequest,
                        variant = LiquidButtonVariant.Secondary,
                        size = LiquidButtonSize.Small,
                        backdrop = effectiveBackdrop,
                        modifier = Modifier.weight(1f),
                    )
                    LiquidButton(
                        text = labels.confirmAction,
                        onClick = {
                            onRangeSelected(draft.normalized())
                            onDismissRequest()
                        },
                        enabled = draft.start != null,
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

/** Date range overload of [LiquidDatePickerField] that opens [LiquidDatePickerDialog]. */
@Composable
fun LiquidDatePickerField(
    range: LiquidDateRange,
    onRangeChange: (LiquidDateRange) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Date Range",
    placeholder: String = "Select start – end",
    labels: LiquidDatePickerLabels = LiquidDatePickerLabels.Default,
    filter: LiquidDatePickerFilter = LiquidDatePickerFilter.All,
    enabled: Boolean = true,
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
) {
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop)
    val colorScheme = MaterialTheme.colorScheme
    val glassColors = LiquidGlassTheme.colors
    var dialogOpen by remember { mutableStateOf(false) }
    val shape = remember { RoundedRectangle(18.dp) }
    val displayText = range.formatCompact().ifBlank { placeholder }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (label.isNotBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurfaceVariant,
            )
        }
        LiquidCard(
            modifier = Modifier.fillMaxWidth(),
            backdrop = effectiveBackdrop,
            shape = shape,
            border = BorderStroke(1.dp, glassColors.outline.copy(alpha = 0.65f)),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            enabled = enabled,
            onClick = { dialogOpen = true },
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = displayText,
                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                    fontWeight = if (range.start != null) FontWeight.SemiBold else FontWeight.Normal,
                    color =
                        if (range.start != null) colorScheme.onSurface
                        else colorScheme.onSurfaceVariant,
                )
                Icon(
                    imageVector = LiquidIcons.DateRange,
                    contentDescription = null,
                    tint = colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }

    LiquidDatePickerDialog(
        visible = dialogOpen,
        initialRange = range,
        onRangeSelected = onRangeChange,
        onDismissRequest = { dialogOpen = false },
        title = label.ifBlank { "Select Date Range" },
        labels = labels,
        filter = filter,
        backdrop = effectiveBackdrop,
    )
}
