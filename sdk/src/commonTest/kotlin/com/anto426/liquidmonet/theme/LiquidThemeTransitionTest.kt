package com.anto426.liquidmonet.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.anto426.liquidmonet.theme.monet.LiquidMonetSeed
import com.anto426.liquidmonet.theme.monet.toMonetHsv
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.min
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LiquidThemeTransitionTest {
    private fun hueDelta(a: Float, b: Float): Float {
        val raw = abs(a - b) % 360f
        return min(raw, 360f - raw)
    }

    @Test
    fun fromColorPreservesChosenHueAndChromaAcrossLightAndDarkSeeds() {
        val samples = listOf(
            Color(0xFFD81B60), // Rubino
            Color(0xFF006C4C), // Smeraldo
            Color(0xFFE64A19), // Corallo
            Color(0xFF4B6273), // Muted slate blue
        )
        for (sample in samples) {
            val (expectedHue, _, _) = sample.toMonetHsv()
            val seed = LiquidMonetSeed.fromColor(sample)
            val (lightHue, lightSat, _) = seed.lightPrimary.toMonetHsv()
            val (darkHue, darkSat, darkVal) = seed.darkPrimary.toMonetHsv()
            val (darkSecHue, _, _) = seed.darkSecondary.toMonetHsv()

            assertTrue(
                hueDelta(expectedHue, lightHue) < 2f,
                "Light primary hue drifted for $sample: expected $expectedHue, got $lightHue",
            )
            assertTrue(
                hueDelta(expectedHue, darkHue) < 2f,
                "Dark primary hue drifted for $sample: expected $expectedHue, got $darkHue",
            )
            assertTrue(
                darkSat >= 0.34f && lightSat >= 0.34f,
                "Seed saturation washed out to gray for $sample: lightSat=$lightSat darkSat=$darkSat",
            )
            assertTrue(darkVal >= 0.85f, "Dark primary should stay luminous for contrast: $darkVal")
            assertTrue(
                hueDelta(expectedHue, darkSecHue) < 25f,
                "Dark secondary drifted away from chosen hue family for $sample: $expectedHue -> $darkSecHue",
            )
        }
    }

    @Test
    fun revealMaxRadiusCoversFarthestCornerFromAnyOrigin() {
        val width = 1080f
        val height = 2400f
        val topLeftRadius = computeLiquidRevealMaxRadius(Offset(0f, 0f), width, height)
        val diagonal = hypot(width.toDouble(), height.toDouble()).toFloat()
        assertTrue(topLeftRadius > diagonal)

        val centerRadius = computeLiquidRevealMaxRadius(Offset(width / 2f, height / 2f), width, height)
        val halfDiagonal = hypot((width / 2f).toDouble(), (height / 2f).toDouble()).toFloat()
        assertTrue(centerRadius > halfDiagonal && centerRadius < topLeftRadius)
    }

    @Test
    fun revealMaxRadiusHandlesZeroOrNonFiniteInputsSafely() {
        assertEquals(0f, computeLiquidRevealMaxRadius(Offset(10f, 10f), 0f, 200f))
        assertEquals(0f, computeLiquidRevealMaxRadius(Offset(10f, 10f), Float.NaN, 200f))
        val fallback = computeLiquidRevealMaxRadius(Offset(Float.NaN, Float.POSITIVE_INFINITY), 1000f, 2000f)
        assertTrue(fallback.isFinite() && fallback > 0f)
    }

    @Test
    fun transitionControllerConsumesFiniteOriginsOnceAndIgnoresInvalid() {
        val controller = LiquidThemeTransitionController()
        assertNull(controller.consumeOrigin())

        controller.setOrigin(Offset(Float.NaN, 120f))
        assertNull(controller.consumeOrigin())

        val valid = Offset(420f, 880f)
        controller.setOrigin(valid)
        assertEquals(valid, controller.consumeOrigin())
        assertNull(controller.consumeOrigin())
    }
}
