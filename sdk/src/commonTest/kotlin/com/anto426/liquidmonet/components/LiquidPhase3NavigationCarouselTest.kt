package com.anto426.liquidmonet.components

import com.anto426.liquidmonet.components.layout.carousel.LiquidCarouselStyle
import com.anto426.liquidmonet.components.layout.carousel.computeLiquidCarouselTransform
import com.anto426.liquidmonet.components.navigation.navigationdrawer.LiquidDrawerValue
import com.anto426.liquidmonet.components.navigation.navigationdrawer.resolveLiquidDrawerSettle
import com.anto426.liquidmonet.components.navigation.navigationrail.computeLiquidRailIndicatorOffset
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LiquidPhase3NavigationCarouselTest {
    @Test
    fun railIndicatorOffsetClampsAndComputesSpacing() {
        assertEquals(0f, computeLiquidRailIndicatorOffset(-2, 4, 56f, 6f))
        assertEquals(62f, computeLiquidRailIndicatorOffset(1, 4, 56f, 6f))
        assertEquals(186f, computeLiquidRailIndicatorOffset(9, 4, 56f, 6f))
        assertEquals(0f, computeLiquidRailIndicatorOffset(0, 0, 56f, 6f))
    }

    @Test
    fun drawerSettleHonorsFlingAndMidpoint() {
        assertEquals(LiquidDrawerValue.Closed, resolveLiquidDrawerSettle(0.8f, velocityPx = -1000f))
        assertEquals(LiquidDrawerValue.Open, resolveLiquidDrawerSettle(0.2f, velocityPx = 1000f))
        assertEquals(LiquidDrawerValue.Open, resolveLiquidDrawerSettle(0.55f, velocityPx = 0f))
        assertEquals(LiquidDrawerValue.Closed, resolveLiquidDrawerSettle(0.30f, velocityPx = 0f))
    }

    @Test
    fun carouselTransformScalesActivePageToOneAndReducesNeighbors() {
        val active = computeLiquidCarouselTransform(0f, LiquidCarouselStyle.Hero)
        assertEquals(1f, active.scale)
        assertEquals(1f, active.alpha)
        assertEquals(0f, active.parallaxFraction)

        val neighbor = computeLiquidCarouselTransform(1f, LiquidCarouselStyle.Hero)
        assertTrue(neighbor.scale < 1f)
        assertTrue(neighbor.alpha < 1f)
        assertTrue(neighbor.parallaxFraction > 0f)

        val reduced = computeLiquidCarouselTransform(1f, LiquidCarouselStyle.Hero, reduceMotion = true)
        assertEquals(1f, reduced.scale)
        assertEquals(0f, reduced.parallaxFraction)
    }
}
