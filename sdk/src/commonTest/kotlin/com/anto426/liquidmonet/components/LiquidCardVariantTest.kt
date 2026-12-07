package com.anto426.liquidmonet.components

import androidx.compose.ui.unit.dp
import com.anto426.liquidmonet.components.cards.card.LiquidCardDefaults
import com.anto426.liquidmonet.components.cards.card.LiquidCardSize
import com.anto426.liquidmonet.components.cards.card.LiquidCardVariant
import com.anto426.liquidmonet.glass.LiquidGlassAppearance
import com.anto426.liquidmonet.glass.LiquidGlassAppearanceDefaults
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class LiquidCardVariantTest {
    @Test
    fun allEightCardVariantsResolveValidOpticalAppearances() {
        assertEquals(8, LiquidCardVariant.entries.size)
        LiquidCardVariant.entries.forEach { variant ->
            val light = LiquidCardDefaults.appearanceFor(variant, isLightSurface = true)
            val dark = LiquidCardDefaults.appearanceFor(variant, isLightSurface = false)
            assertNotNull(light)
            assertNotNull(dark)
        }
    }

    @Test
    fun glassDefaultsToStandardAndCrystalScalesOpticsBySize() {
        assertEquals(
            LiquidGlassAppearance.Default,
            LiquidCardDefaults.appearanceFor(LiquidCardVariant.Glass, size = LiquidCardSize.Medium),
        )
        val mediumCrystal = LiquidCardDefaults.appearanceFor(LiquidCardVariant.Crystal, size = LiquidCardSize.Medium)
        val compactCrystal = LiquidCardDefaults.appearanceFor(LiquidCardVariant.Crystal, size = LiquidCardSize.Compact)
        assertTrue(compactCrystal.refractionAmount!! < mediumCrystal.refractionAmount!!)
        assertTrue(LiquidCardSize.Compact.cornerRadius < LiquidCardSize.Medium.cornerRadius)
        assertTrue(LiquidCardSize.Medium.cornerRadius < LiquidCardSize.Large.cornerRadius)
    }

    @Test
    fun outlinedDisablesShadowsAndElevatedAddsDeepShadow() {
        val outlined = LiquidCardDefaults.appearanceFor(LiquidCardVariant.Outlined)
        assertEquals(LiquidGlassAppearanceDefaults.NoShadow, outlined.shadow)
        assertEquals(LiquidGlassAppearanceDefaults.NoHighlight, outlined.highlight)

        val elevated = LiquidCardDefaults.appearanceFor(LiquidCardVariant.Elevated, isLightSurface = false)
        assertNotNull(elevated.shadow)
        assertTrue(elevated.shadow.radius >= 20.dp)
    }

    @Test
    fun filledDisablesRefractionForHighContrastSolidSurface() {
        val filled = LiquidCardDefaults.appearanceFor(LiquidCardVariant.Filled)
        assertEquals(0.dp, filled.blurRadius)
        assertEquals(0.dp, filled.refractionHeight)
        assertEquals(0.dp, filled.refractionAmount)
    }
}
