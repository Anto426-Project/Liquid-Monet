package com.anto426.liquidmonet.components

import com.anto426.liquidmonet.components.buttons.buttongroup.LiquidButtonGroupMode
import com.anto426.liquidmonet.components.buttons.buttongroup.updateLiquidButtonGroupSelection
import com.anto426.liquidmonet.components.menu.contextmenu.resolveLiquidPopoverPlacement
import com.anto426.liquidmonet.glass.overlay.LiquidGlassDropdownPlacement
import kotlin.test.Test
import kotlin.test.assertEquals

class LiquidPhase4ActionsMenusTest {
    @Test
    fun buttonGroupSingleSelectRetainsOrClearsDependingOnFlag() {
        assertEquals(
            setOf(1),
            updateLiquidButtonGroupSelection(setOf(0), 1, LiquidButtonGroupMode.SingleSelect),
        )
        assertEquals(
            setOf(1),
            updateLiquidButtonGroupSelection(
                setOf(1),
                1,
                LiquidButtonGroupMode.SingleSelect,
                allowEmptySingleSelect = false,
            ),
        )
        assertEquals(
            emptySet(),
            updateLiquidButtonGroupSelection(
                setOf(1),
                1,
                LiquidButtonGroupMode.SingleSelect,
                allowEmptySingleSelect = true,
            ),
        )
    }

    @Test
    fun buttonGroupMultiSelectTogglesIndependently() {
        val afterAdd =
            updateLiquidButtonGroupSelection(setOf(0), 2, LiquidButtonGroupMode.MultiSelect)
        assertEquals(setOf(0, 2), afterAdd)
        val afterRemove =
            updateLiquidButtonGroupSelection(afterAdd, 0, LiquidButtonGroupMode.MultiSelect)
        assertEquals(setOf(2), afterRemove)
    }

    @Test
    fun popoverPlacementFlipsAboveInLowerViewport() {
        assertEquals(
            LiquidGlassDropdownPlacement.BelowStart,
            resolveLiquidPopoverPlacement(anchorCenterY = 200f, viewportHeight = 1000f, alignEnd = false),
        )
        assertEquals(
            LiquidGlassDropdownPlacement.AboveEnd,
            resolveLiquidPopoverPlacement(anchorCenterY = 750f, viewportHeight = 1000f, alignEnd = true),
        )
    }
}
