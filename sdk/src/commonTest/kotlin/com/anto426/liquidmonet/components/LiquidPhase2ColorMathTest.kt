package com.anto426.liquidmonet.components

import androidx.compose.ui.graphics.Color
import com.anto426.liquidmonet.components.pickers.colorpicker.liquidContrastRatio
import com.anto426.liquidmonet.components.pickers.colorpicker.liquidHsvToColor
import com.anto426.liquidmonet.components.pickers.colorpicker.parseLiquidHexColor
import com.anto426.liquidmonet.components.pickers.colorpicker.toLiquidHexString
import com.anto426.liquidmonet.components.pickers.colorpicker.toLiquidHsv
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LiquidPhase2ColorMathTest {
    @Test
    fun hsvRoundTripPreservesPrimaryAndCustomColors() {
        val sample = Color(0xFF3A7BD5)
        val hsv = sample.toLiquidHsv()
        val roundTripped = hsv.toColor()
        assertTrue(abs(sample.red - roundTripped.red) < 0.01f)
        assertTrue(abs(sample.green - roundTripped.green) < 0.01f)
        assertTrue(abs(sample.blue - roundTripped.blue) < 0.01f)
    }

    @Test
    fun grayscaleColorPreservesFallbackHue() {
        val hsv = Color.Gray.toLiquidHsv(fallbackHue = 142f)
        assertEquals(142f, hsv.hue)
        assertEquals(0f, hsv.saturation)
    }

    @Test
    fun hexFormattingAndParsingRoundTrip() {
        val color = Color(0xFF1A8CFF)
        assertEquals("#1A8CFF", color.toLiquidHexString())
        assertEquals("#FF1A8CFF", color.toLiquidHexString(includeAlpha = true))
        assertEquals("#1A8CFF", parseLiquidHexColor("#1a8cff")?.toLiquidHexString())
        assertEquals("#FFFFFF", parseLiquidHexColor("FFF")?.toLiquidHexString())
        assertEquals("#801A8CFF", parseLiquidHexColor("#801A8CFF")?.toLiquidHexString(includeAlpha = true))
        assertNull(parseLiquidHexColor("#12345"))
        assertNull(parseLiquidHexColor("ZZZZZZ"))
    }

    @Test
    fun wcagContrastRatioMatchesKnownExtremes() {
        val maxContrast = liquidContrastRatio(Color.Black, Color.White)
        assertTrue(abs(maxContrast - 21f) < 0.05f)
        val minContrast = liquidContrastRatio(Color.Blue, Color.Blue)
        assertTrue(abs(minContrast - 1f) < 0.01f)
    }

    @Test
    fun hsvWrapsNegativeAndLargeHueAngles() {
        val a = liquidHsvToColor(-60f, 1f, 1f)
        val b = liquidHsvToColor(300f, 1f, 1f)
        assertEquals(a.toLiquidHexString(), b.toLiquidHexString())
    }
}
