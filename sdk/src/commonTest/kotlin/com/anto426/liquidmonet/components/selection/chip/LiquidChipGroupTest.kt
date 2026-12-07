package com.anto426.liquidmonet.components.selection.chip

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LiquidChipGroupTest {

    @Test
    fun singleSelectionTracksActiveBoundsAndTint() {
        val host = LiquidChipFluidHost()
        val rectA = Rect(0f, 0f, 100f, 48f)
        val rectB = Rect(112f, 0f, 240f, 48f)

        host.setBoundsForTest("a", rectA, selected = true, tint = Color.Cyan)
        host.setBoundsForTest("b", rectB, selected = false, tint = Color.Magenta)

        assertTrue(host.isSingleSelectionActive)
        assertEquals(rectA, host.selectedBounds)
        assertEquals(Color.Cyan, host.selectedTint)

        host.updateChipState("a", selected = false, tint = Color.Cyan)
        host.updateChipState("b", selected = true, tint = Color.Magenta)

        assertTrue(host.isSingleSelectionActive)
        assertEquals(rectB, host.selectedBounds)
        assertEquals(Color.Magenta, host.selectedTint)
    }

    @Test
    fun multiSelectionGracefullyDisablesSharedDroplet() {
        val host = LiquidChipFluidHost()
        host.setBoundsForTest("a", Rect(0f, 0f, 100f, 48f), selected = true)
        host.setBoundsForTest("b", Rect(112f, 0f, 220f, 48f), selected = true)

        assertFalse(host.isSingleSelectionActive)
        assertNull(host.selectedBounds)

        host.unregister("b")
        assertTrue(host.isSingleSelectionActive)
        assertEquals(Rect(0f, 0f, 100f, 48f), host.selectedBounds)
    }

    @Test
    fun waterPhysicsLeadsFasterThanTrailingEdge() {
        assertTrue(LiquidChipWaterPhysics.LeadingStiffness > LiquidChipWaterPhysics.TrailingStiffness)
        assertTrue(LiquidChipWaterPhysics.LeadingDampingRatio in 0.5f..1f)
        assertTrue(LiquidChipWaterPhysics.TrailingDampingRatio in 0.5f..1f)
    }
}
