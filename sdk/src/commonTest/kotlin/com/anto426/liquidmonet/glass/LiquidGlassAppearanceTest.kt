package com.anto426.liquidmonet.glass

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.anto426.liquidmonet.glass.runtime.LiquidGlassPerformanceState
import com.anto426.liquidmonet.glass.runtime.LiquidGlassQualityTier
import com.anto426.liquidmonet.glass.runtime.renderResolutionScale
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.highlight.HighlightStyle
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LiquidGlassAppearanceTest {

    private fun ultraPerformance() =
        LiquidGlassPerformanceState.Fallback.copy(
            device =
                LiquidGlassPerformanceState.Fallback.device.copy(
                    sdkInt = 35,
                    supportsRenderEffect = true,
                    supportsRuntimeShader = true,
                ),
            qualityTier = LiquidGlassQualityTier.ULTRA,
            opticalQualityTier = LiquidGlassQualityTier.ULTRA,
            liquidIntensity = 1f,
            blurScale = 1f,
            refractionScale = 1f,
            motionScale = 1f,
            chromaticAberrationScale = 1f,
            renderResolutionScale = 1f,
        )

    private fun minimalPerformance() =
        LiquidGlassPerformanceState.Fallback.copy(
            qualityTier = LiquidGlassQualityTier.MINIMAL,
            opticalQualityTier = LiquidGlassQualityTier.MINIMAL,
            liquidIntensity = 0.5f,
            blurScale = 0f,
            refractionScale = 0.4f,
            motionScale = 0.5f,
            chromaticAberrationScale = 0f,
            renderResolutionScale = LiquidGlassQualityTier.MINIMAL.renderResolutionScale,
        )

    private fun defaultLegibilitySpec() =
        LiquidGlassLegibilityPolicy.resolve(
            legibility = LiquidGlassLegibility.Standard,
            role = LiquidGlassRole.Surface,
            isLightSurface = false,
            surfaceColor = Color(0xFF121212),
            primaryColor = Color(0xFF6750A4),
            liquidStrength = 1f,
        )

    @Test
    fun defaultCardAppearancePreservesCardBudget() {
        val optics =
            resolveLiquidGlassOptics(
                role = LiquidGlassRole.Surface,
                isCardSurface = true,
                isLightSurface = false,
                interactive = false,
                preset = null,
                performance = ultraPerformance(),
                appearance = LiquidGlassAppearance.Default,
                legibilitySpec = defaultLegibilitySpec(),
                useAdaptiveLegibilityFallback = false,
            )

        assertTrue(optics.useBlur)
        assertTrue(optics.useRefraction)
        assertNotNull(optics.innerShadow)
        assertNotNull(optics.highlight)
        assertNotNull(optics.shadow)
        assertEquals(LiquidGlassQualityTier.MINIMAL.renderResolutionScale, optics.resolutionScale)

        val balancedOptics =
            resolveLiquidGlassOptics(
                role = LiquidGlassRole.Surface,
                isCardSurface = true,
                isLightSurface = false,
                interactive = false,
                preset = null,
                performance =
                    ultraPerformance().copy(
                        qualityTier = LiquidGlassQualityTier.BALANCED,
                        opticalQualityTier = LiquidGlassQualityTier.BALANCED,
                    ),
                appearance = LiquidGlassAppearance.Default,
                legibilitySpec = defaultLegibilitySpec(),
                useAdaptiveLegibilityFallback = false,
            )
        assertFalse(balancedOptics.useBlur)
        assertFalse(balancedOptics.useRefraction)
    }

    @Test
    fun explicitAppearanceUnlocksAllKyantControlsOnLiquidCard() {
        val directionalHighlight =
            Highlight(
                width = 1.dp,
                blurRadius = 0.5.dp,
                alpha = 0.85f,
                style = HighlightStyle.Default(angle = 30f, falloff = 1.5f),
            )
        val customShadow = Shadow(radius = 20.dp, offset = DpOffset(0.dp, 6.dp), alpha = 0.75f)
        val customInnerShadow = InnerShadow(radius = 8.dp, alpha = 0.4f)
        val appearance =
            LiquidGlassAppearance(
                blurRadius = 12.dp,
                blurEdgeTreatment = TileMode.Decal,
                refractionHeight = 20.dp,
                refractionAmount = 36.dp,
                depthEffect = false,
                chromaticAberration = 0.6f,
                brightness = 0.1f,
                contrast = 1.15f,
                saturation = 1.6f,
                ambientTintAlpha = 0.08f,
                highlight = directionalHighlight,
                shadow = customShadow,
                innerShadow = customInnerShadow,
                resolutionScale = 0.9f,
            )

        val optics =
            resolveLiquidGlassOptics(
                role = LiquidGlassRole.Surface,
                isCardSurface = true,
                isLightSurface = false,
                interactive = false,
                preset = null,
                performance = ultraPerformance(),
                appearance = appearance,
                legibilitySpec = defaultLegibilitySpec(),
                useAdaptiveLegibilityFallback = false,
            )

        assertTrue(optics.useBlur)
        assertEquals(12.dp, optics.blurRadius)
        assertTrue(optics.blurUsesExplicitValue)
        assertEquals(TileMode.Decal, optics.blurEdgeTreatment)
        assertTrue(optics.useRefraction)
        assertEquals(20.dp, optics.refractionHeight)
        assertEquals(36.dp, optics.refractionAmount)
        assertFalse(optics.depthEffect)
        assertEquals(0.6f, optics.chromaticAberration)
        assertEquals(0.1f, optics.brightness)
        assertEquals(1.15f, optics.contrast)
        assertEquals(1.6f, optics.saturation)
        assertEquals(0.08f, optics.ambientTintAlpha)
        assertEquals(directionalHighlight, optics.highlight)
        assertEquals(customShadow, optics.shadow)
        assertEquals(customInnerShadow, optics.innerShadow)
        assertEquals(0.9f, optics.resolutionScale)
    }

    @Test
    fun sentinelsDisableIndividualEffectsEvenOnUltra() {
        val appearance =
            LiquidGlassAppearance(
                blurRadius = 0.dp,
                refractionHeight = 0.dp,
                refractionAmount = 0.dp,
                ambientTintAlpha = 0f,
                highlight = LiquidGlassAppearanceDefaults.NoHighlight,
                shadow = LiquidGlassAppearanceDefaults.NoShadow,
                innerShadow = LiquidGlassAppearanceDefaults.NoInnerShadow,
            )

        val optics =
            resolveLiquidGlassOptics(
                role = LiquidGlassRole.Dialog,
                isCardSurface = false,
                isLightSurface = true,
                interactive = false,
                preset = null,
                performance = ultraPerformance(),
                appearance = appearance,
                legibilitySpec = defaultLegibilitySpec(),
                useAdaptiveLegibilityFallback = false,
            )

        assertFalse(optics.useBlur)
        assertFalse(optics.useRefraction)
        assertEquals(0f, optics.chromaticAberration)
        assertEquals(0f, optics.ambientTintAlpha)
        assertNull(optics.highlight)
        assertNull(optics.shadow)
        assertNull(optics.innerShadow)
    }

    @Test
    fun strictDeviceBudgetRespectsCardAndMinimalLimits() {
        val appearance =
            LiquidGlassAppearanceDefaults.Crystal.copy(
                opticalBudget = LiquidGlassOpticalBudget.StrictDeviceBudget
            )

        val optics =
            resolveLiquidGlassOptics(
                role = LiquidGlassRole.Surface,
                isCardSurface = true,
                isLightSurface = false,
                interactive = false,
                preset = null,
                performance = minimalPerformance(),
                appearance = appearance,
                legibilitySpec = defaultLegibilitySpec(),
                useAdaptiveLegibilityFallback = false,
            )

        assertFalse(optics.useBlur)
        assertFalse(optics.useRefraction)
        assertEquals(0f, optics.chromaticAberration)
        assertNull(optics.highlight)
        assertNull(optics.shadow)
        assertNull(optics.innerShadow)
    }

    @Test
    fun unrestrictedBudgetBypassesEssentialChromeGating() {
        val optics =
            resolveLiquidGlassOptics(
                role = LiquidGlassRole.Dialog,
                isCardSurface = false,
                isLightSurface = false,
                interactive = false,
                preset = null,
                performance = minimalPerformance(),
                appearance = LiquidGlassAppearance(opticalBudget = LiquidGlassOpticalBudget.Unrestricted),
                legibilitySpec = defaultLegibilitySpec(),
                useAdaptiveLegibilityFallback = false,
            )

        assertFalse(optics.isEssentialChrome)
        assertNotNull(optics.highlight)
        assertNotNull(optics.shadow)
        assertNotNull(optics.innerShadow)
    }

    @Test
    fun ambientHighlightSoftensDarkSideOnlyOnDarkSurfaceDefault() {
        val darkDefault =
            resolveLiquidGlassOptics(
                role = LiquidGlassRole.Surface,
                isCardSurface = true,
                isLightSurface = false,
                interactive = false,
                preset = null,
                performance = ultraPerformance(),
                appearance = LiquidGlassAppearance(highlight = Highlight.Ambient),
                legibilitySpec = defaultLegibilitySpec(),
                useAdaptiveLegibilityFallback = false,
            )
        val lightDefault =
            resolveLiquidGlassOptics(
                role = LiquidGlassRole.Surface,
                isCardSurface = true,
                isLightSurface = true,
                interactive = false,
                preset = null,
                performance = ultraPerformance(),
                appearance = LiquidGlassAppearance(highlight = Highlight.Ambient),
                legibilitySpec = defaultLegibilitySpec(),
                useAdaptiveLegibilityFallback = false,
            )
        val explicitDark =
            resolveLiquidGlassOptics(
                role = LiquidGlassRole.Surface,
                isCardSurface = true,
                isLightSurface = false,
                interactive = false,
                preset = null,
                performance = ultraPerformance(),
                appearance =
                    LiquidGlassAppearance(
                        highlight = Highlight(style = HighlightStyle.Ambient(intensity = 0.4f, darkWeight = 0.8f))
                    ),
                legibilitySpec = defaultLegibilitySpec(),
                useAdaptiveLegibilityFallback = false,
            )

        assertEquals(0.22f, (darkDefault.highlight?.style as? HighlightStyle.Ambient)?.darkWeight)
        assertEquals(
            HighlightStyle.Companion.Ambient.darkWeight,
            (lightDefault.highlight?.style as? HighlightStyle.Ambient)?.darkWeight,
        )
        assertEquals(0.8f, (explicitDark.highlight?.style as? HighlightStyle.Ambient)?.darkWeight)
    }

    @Test
    fun validationRejectsOutOfRangeValues() {
        assertFailsWith<IllegalArgumentException> { LiquidGlassAppearance(blurRadius = (-1).dp) }
        assertFailsWith<IllegalArgumentException> { LiquidGlassAppearance(refractionHeight = (-2).dp) }
        assertFailsWith<IllegalArgumentException> { LiquidGlassAppearance(chromaticAberration = -0.1f) }
        assertFailsWith<IllegalArgumentException> { LiquidGlassAppearance(ambientTintAlpha = 1.5f) }
        assertFailsWith<IllegalArgumentException> { LiquidGlassAppearance(resolutionScale = 0.1f) }
        assertFailsWith<IllegalArgumentException> { LiquidGlassAppearance(contrast = -1f) }
    }
}
