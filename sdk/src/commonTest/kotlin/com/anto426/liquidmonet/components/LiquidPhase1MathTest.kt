package com.anto426.liquidmonet.components

import com.anto426.liquidmonet.components.display.swipetodismiss.LiquidSwipeTrayState
import com.anto426.liquidmonet.components.display.swipetodismiss.clampLiquidSwipeOffset
import com.anto426.liquidmonet.components.display.swipetodismiss.resolveLiquidSwipeActionsSettle
import com.anto426.liquidmonet.components.feedback.sheet.LiquidSheetDetent
import com.anto426.liquidmonet.components.feedback.sheet.LiquidSheetDragResolution
import com.anto426.liquidmonet.components.feedback.sheet.heightFraction
import com.anto426.liquidmonet.components.feedback.sheet.resolveLiquidSheetDetent
import kotlin.test.Test
import kotlin.test.assertEquals

class LiquidPhase1MathTest {
    @Test
    fun sheetDetentFractionClampsBounds() {
        assertEquals(null, LiquidSheetDetent.Fit.heightFraction())
        assertEquals(0.50f, LiquidSheetDetent.Half.heightFraction())
        assertEquals(0.90f, LiquidSheetDetent.Expanded.heightFraction())
        assertEquals(0.15f, LiquidSheetDetent.Fraction(0.02f).heightFraction())
        assertEquals(0.95f, LiquidSheetDetent.Fraction(1.4f).heightFraction())
    }

    @Test
    fun sheetDetentFastUpwardFlingExpandsFromHalfToExpanded() {
        val detents = listOf(LiquidSheetDetent.Half, LiquidSheetDetent.Expanded)
        val res =
            resolveLiquidSheetDetent(
                detents = detents,
                currentDetent = LiquidSheetDetent.Half,
                dragOffsetPx = -40f,
                velocityPx = -1200f,
                availableHeightPx = 1000f,
                dismissDistancePx = 120f,
                dismissVelocityPx = 800f,
                allowDismiss = true,
            )
        assertEquals(LiquidSheetDragResolution.SnapTo(LiquidSheetDetent.Expanded), res)
    }

    @Test
    fun sheetDetentFastDownwardFlingFromExpandedStepsDownInsteadOfDismissing() {
        val detents = listOf(LiquidSheetDetent.Half, LiquidSheetDetent.Expanded)
        val res =
            resolveLiquidSheetDetent(
                detents = detents,
                currentDetent = LiquidSheetDetent.Expanded,
                dragOffsetPx = 60f,
                velocityPx = 1200f,
                availableHeightPx = 1000f,
                dismissDistancePx = 120f,
                dismissVelocityPx = 800f,
                allowDismiss = true,
            )
        assertEquals(LiquidSheetDragResolution.SnapTo(LiquidSheetDetent.Half), res)
    }

    @Test
    fun sheetDetentFastDownwardFlingFromLowestDismissesWhenAllowed() {
        val detents = listOf(LiquidSheetDetent.Half, LiquidSheetDetent.Expanded)
        val res =
            resolveLiquidSheetDetent(
                detents = detents,
                currentDetent = LiquidSheetDetent.Half,
                dragOffsetPx = 40f,
                velocityPx = 1200f,
                availableHeightPx = 1000f,
                dismissDistancePx = 120f,
                dismissVelocityPx = 800f,
                allowDismiss = true,
            )
        assertEquals(LiquidSheetDragResolution.Dismiss, res)
    }

    @Test
    fun persistentSheetNeverDismissesOnDownwardFling() {
        val detents = listOf(LiquidSheetDetent.Fraction(0.25f), LiquidSheetDetent.Half)
        val res =
            resolveLiquidSheetDetent(
                detents = detents,
                currentDetent = LiquidSheetDetent.Fraction(0.25f),
                dragOffsetPx = 220f,
                velocityPx = 1800f,
                availableHeightPx = 1000f,
                dismissDistancePx = 120f,
                dismissVelocityPx = 800f,
                allowDismiss = false,
            )
        assertEquals(LiquidSheetDragResolution.SnapTo(LiquidSheetDetent.Fraction(0.25f)), res)
    }

    @Test
    fun swipeActionsClampPreventsDragWhenTrayMissing() {
        assertEquals(0f, clampLiquidSwipeOffset(rawOffsetPx = 80f, startTrayWidthPx = 0f, endTrayWidthPx = 160f))
        assertEquals(-100f, clampLiquidSwipeOffset(rawOffsetPx = -100f, startTrayWidthPx = 0f, endTrayWidthPx = 160f))
        assertEquals(
            -170f,
            clampLiquidSwipeOffset(
                rawOffsetPx = -200f,
                startTrayWidthPx = 0f,
                endTrayWidthPx = 160f,
                overscrollResistance = 0.25f,
            ),
        )
    }

    @Test
    fun swipeActionsSettleSnapsOpenPastHalfWidthOrFastFling() {
        assertEquals(
            LiquidSwipeTrayState.StartOpen,
            resolveLiquidSwipeActionsSettle(
                currentOffsetPx = 90f,
                velocityPx = 0f,
                startTrayWidthPx = 160f,
                endTrayWidthPx = 160f,
            ),
        )
        assertEquals(
            LiquidSwipeTrayState.EndOpen,
            resolveLiquidSwipeActionsSettle(
                currentOffsetPx = -20f,
                velocityPx = -900f,
                startTrayWidthPx = 160f,
                endTrayWidthPx = 160f,
            ),
        )
        assertEquals(
            LiquidSwipeTrayState.Closed,
            resolveLiquidSwipeActionsSettle(
                currentOffsetPx = 30f,
                velocityPx = 0f,
                startTrayWidthPx = 160f,
                endTrayWidthPx = 160f,
            ),
        )
    }
}
