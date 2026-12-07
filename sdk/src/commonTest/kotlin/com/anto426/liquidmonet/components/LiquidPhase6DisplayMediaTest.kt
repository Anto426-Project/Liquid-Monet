package com.anto426.liquidmonet.components

import com.anto426.liquidmonet.components.charts.gauge.normalizeLiquidGaugeFraction
import com.anto426.liquidmonet.components.charts.sparkline.normalizeLiquidSparklinePoints
import com.anto426.liquidmonet.components.display.avatar.computeLiquidAvatarOverflow
import com.anto426.liquidmonet.components.display.imageviewer.clampLiquidImagePan
import com.anto426.liquidmonet.components.display.imageviewer.nextLiquidDoubleTapZoom
import com.anto426.liquidmonet.components.display.timeline.computeLiquidStepperProgress
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LiquidPhase6DisplayMediaTest {
    @Test
    fun gaugeNormalizationSupportsCustomRangesAndClamping() {
        assertEquals(0f, normalizeLiquidGaugeFraction(18f, 18f..30f))
        assertEquals(0.5f, normalizeLiquidGaugeFraction(24f, 18f..30f))
        assertEquals(1f, normalizeLiquidGaugeFraction(35f, 18f..30f))
        assertEquals(0f, normalizeLiquidGaugeFraction(Float.NaN, 0f..100f))
    }

    @Test
    fun sparklineNormalizationMapsMinToZeroMaxToOneAndFlatToHalf() {
        val points = normalizeLiquidSparklinePoints(listOf(10f, 20f, 30f))
        assertEquals(3, points.size)
        assertEquals(0f, points[0].xFraction)
        assertEquals(0f, points[0].yFraction)
        assertEquals(0.5f, points[1].yFraction)
        assertEquals(1f, points[2].xFraction)
        assertEquals(1f, points[2].yFraction)

        val flat = normalizeLiquidSparklinePoints(listOf(5f, 5f, 5f))
        assertTrue(flat.all { abs(it.yFraction - 0.5f) < 0.001f })
    }

    @Test
    fun avatarOverflowComputesNonNegativeRemainder() {
        assertEquals(3, computeLiquidAvatarOverflow(totalCount = 7, maxVisible = 4))
        assertEquals(0, computeLiquidAvatarOverflow(totalCount = 3, maxVisible = 4))
        assertEquals(0, computeLiquidAvatarOverflow(totalCount = 0, maxVisible = 4))
    }

    @Test
    fun stepperProgressClampsWithinBounds() {
        assertEquals(0f, computeLiquidStepperProgress(0, 4))
        assertEquals(0.5f, computeLiquidStepperProgress(1, 3))
        assertEquals(1f, computeLiquidStepperProgress(10, 4))
    }

    @Test
    fun imageViewerPanAndDoubleTapZoomClampCleanly() {
        assertEquals(0f to 0f, clampLiquidImagePan(100f, 100f, scale = 1f, viewportWidth = 400f, viewportHeight = 800f))
        val (x, y) = clampLiquidImagePan(900f, -900f, scale = 2f, viewportWidth = 400f, viewportHeight = 800f)
        assertEquals(200f, x)
        assertEquals(-400f, y)

        assertEquals(2.5f, nextLiquidDoubleTapZoom(1f))
        assertEquals(1f, nextLiquidDoubleTapZoom(2.5f))
    }
}
