package com.anto426.liquidmonet.components.cards

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.anto426.liquidmonet.components.cards.herocard.generateLiquidHeroCardPalette
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LiquidHeroCardPaletteTest {

    @Test
    fun clampsBrightYellowSeedToReadableDarkBackdropPigments() {
        val palette = generateLiquidHeroCardPalette(Color(0xFFFFF176), isDark = true)
        assertTrue(palette.isDark)
        assertTrue(palette.cool.luminance() <= 0.145f, "cool luminance ${palette.cool.luminance()}")
        assertTrue(palette.violet.luminance() <= 0.105f, "violet luminance ${palette.violet.luminance()}")
        assertTrue(palette.warm.luminance() <= 0.175f, "warm luminance ${palette.warm.luminance()}")
        assertTrue(palette.glow.luminance() <= 0.225f, "glow luminance ${palette.glow.luminance()}")
        assertTrue(palette.accent.luminance() >= 0.235f, "accent luminance ${palette.accent.luminance()}")
    }

    @Test
    fun liftsLightThemeHeroPigmentsForCrispDarkInkLegibility() {
        for (seed in listOf(Color(0xFF0061A4), Color(0xFF5D587E), Color(0xFF101010), Color(0xFFFFF176))) {
            val palette = generateLiquidHeroCardPalette(seed, isDark = false)
            assertFalse(palette.isDark)
            assertTrue(palette.cool.luminance() in 0.44f..0.66f, "light cool luminance ${palette.cool.luminance()}")
            assertTrue(palette.violet.luminance() in 0.52f..0.72f, "light violet luminance ${palette.violet.luminance()}")
            assertTrue(palette.warm.luminance() in 0.40f..0.60f, "light warm luminance ${palette.warm.luminance()}")
            assertTrue(palette.glow.luminance() >= 0.76f, "light glow luminance ${palette.glow.luminance()}")
            assertTrue(palette.accent.luminance() <= 0.22f, "light accent should stay readable: ${palette.accent.luminance()}")
        }
    }

    @Test
    fun handlesMonochromeWhiteAndBlackSeedsSafely() {
        for (seed in listOf(Color.White, Color(0xFF808080), Color.Black)) {
            val darkPalette = generateLiquidHeroCardPalette(seed, isDark = true)
            assertTrue(darkPalette.cool.luminance() <= 0.145f)
            assertTrue(darkPalette.violet.luminance() <= 0.105f)
            assertTrue(darkPalette.accent.luminance() >= 0.235f)

            val lightPalette = generateLiquidHeroCardPalette(seed, isDark = false)
            assertTrue(lightPalette.cool.luminance() in 0.44f..0.66f)
            assertTrue(lightPalette.glow.luminance() >= 0.76f)
        }
    }
}
