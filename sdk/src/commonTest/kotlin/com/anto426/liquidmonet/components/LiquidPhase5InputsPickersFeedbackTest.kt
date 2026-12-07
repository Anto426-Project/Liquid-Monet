package com.anto426.liquidmonet.components

import com.anto426.liquidmonet.components.feedback.pulltorefresh.applyLiquidPullResistance
import com.anto426.liquidmonet.components.feedback.pulltorefresh.computeLiquidPullProgress
import com.anto426.liquidmonet.components.inputs.autocomplete.filterLiquidAutocompleteSuggestions
import com.anto426.liquidmonet.components.pickers.datepicker.LiquidDateRange
import com.anto426.liquidmonet.components.selection.select.toggleLiquidSelectAll
import com.anto426.liquidmonet.components.selection.select.toggleLiquidSelectValue
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LiquidPhase5InputsPickersFeedbackTest {
    @Test
    fun dateRangeNormalizesSwappedEndpointsAndCountsDays() {
        val d1 = LocalDate(2026, 6, 10)
        val d2 = LocalDate(2026, 6, 15)
        val swapped = LiquidDateRange(start = d2, end = d1).normalized()
        assertEquals(d1, swapped.start)
        assertEquals(d2, swapped.end)
        assertEquals(6, swapped.dayCount)
        assertTrue(swapped.contains(LocalDate(2026, 6, 12)))
        assertFalse(swapped.contains(LocalDate(2026, 6, 9)))
    }

    @Test
    fun dateRangeTapSequenceHandlesBackwardSecondTapAndReset() {
        val start = LocalDate(2026, 6, 15)
        val earlier = LocalDate(2026, 6, 10)
        val third = LocalDate(2026, 6, 22)

        val step1 = LiquidDateRange().withTappedDate(start)
        assertEquals(LiquidDateRange(start = start, end = null), step1)

        val step2 = step1.withTappedDate(earlier)
        assertEquals(LiquidDateRange(start = earlier, end = start), step2)

        val step3 = step2.withTappedDate(third)
        assertEquals(LiquidDateRange(start = third, end = null), step3)
    }

    @Test
    fun pullToRefreshResistanceAndProgressAreBounded() {
        val pulled = applyLiquidPullResistance(rawPullPx = 100f, thresholdPx = 100f, maxPullPx = 140f)
        assertTrue(pulled in 50f..60f)
        val maxPulled = applyLiquidPullResistance(rawPullPx = 10000f, thresholdPx = 100f, maxPullPx = 140f)
        assertEquals(140f, maxPulled)
        assertEquals(1f, computeLiquidPullProgress(100f, 100f))
        assertEquals(1.5f, computeLiquidPullProgress(400f, 100f))
    }

    @Test
    fun autocompleteRanksPrefixMatchesBeforeContainsMatches() {
        val items = listOf("LiquidSheet", "AlphaLiquid", "LiquidButton", "GlassCard")
        val matches = filterLiquidAutocompleteSuggestions("liq", items, { it }, maxResults = 3)
        assertEquals(listOf("LiquidSheet", "LiquidButton", "AlphaLiquid"), matches)
    }

    @Test
    fun multiSelectToggleAndSelectAllWorkCleanly() {
        val all = setOf("A", "B", "C")
        assertEquals(setOf("A"), toggleLiquidSelectValue(emptySet(), "A"))
        assertEquals(emptySet(), toggleLiquidSelectValue(setOf("A"), "A"))
        assertEquals(all, toggleLiquidSelectAll(setOf("A"), all))
        assertEquals(emptySet(), toggleLiquidSelectAll(all, all))
    }
}
