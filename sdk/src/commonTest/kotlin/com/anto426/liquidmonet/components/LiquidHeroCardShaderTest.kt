package com.anto426.liquidmonet.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import com.anto426.liquidmonet.components.cards.herocard.LiquidHeroLensConfig
import com.anto426.liquidmonet.components.cards.herocard.LiquidHeroLensStyle
import com.anto426.liquidmonet.components.cards.herocard.LiquidHeroShaderConfig
import com.anto426.liquidmonet.components.cards.herocard.LiquidHeroShaderStyle
import com.anto426.liquidmonet.components.cards.herocard.resolveLiquidHeroShaderSource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LiquidHeroCardShaderTest {
    @Test
    fun allSixBuiltInHeroShadersExposeStandardUniformsAndMainEntry() {
        assertEquals(6, LiquidHeroShaderStyle.entries.size)
        val requiredUniforms = listOf(
            "uniform float2 resolution;",
            "uniform float time;",
            "uniform float isLight;",
            "uniform float intensity;",
            "uniform float scale;",
            "uniform float glowStrength;",
            "uniform float angleRad;",
            "uniform float2 focalPoint;",
            "half4 main(float2 p)",
        )
        LiquidHeroShaderStyle.entries.forEach { style ->
            val src = resolveLiquidHeroShaderSource(LiquidHeroShaderConfig(style = style))
            requiredUniforms.forEach { token ->
                assertTrue(src.contains(token), "Shader $style missing '$token'")
            }
        }
    }

    @Test
    fun customShaderSourceOverridesBuiltInStyleWhenNonBlank() {
        val custom = "half4 main(float2 p) { return half4(1.0); }"
        assertEquals(
            custom,
            resolveLiquidHeroShaderSource(
                LiquidHeroShaderConfig(
                    style = LiquidHeroShaderStyle.AuroraSilk,
                    customShaderSource = custom,
                )
            ),
        )
    }

    @Test
    fun shaderAndLensConfigsClampExtremeAndNonFiniteValues() {
        val shaderNorm =
            LiquidHeroShaderConfig(
                speed = Float.NaN,
                scale = 99f,
                intensity = -5f,
                glowStrength = 10f,
                angleDegrees = 720f,
                focalPoint = Offset(-2f, 5f),
            ).normalized()
        assertEquals(1f, shaderNorm.speed)
        assertEquals(2.5f, shaderNorm.scale)
        assertEquals(0.2f, shaderNorm.intensity)
        assertEquals(1.5f, shaderNorm.glowStrength)
        assertEquals(180f, shaderNorm.angleDegrees)
        assertEquals(Offset(0f, 1f), shaderNorm.focalPoint)

        val lensNorm =
            LiquidHeroLensConfig(
                style = LiquidHeroLensStyle.DualOrb,
                size = 10.dp,
                blurRadius = 99.dp,
                refractionHeight = (-5).dp,
                refractionAmount = 200.dp,
                offsetXFraction = 5f,
                offsetYFraction = -5f,
                sheenAlpha = 3f,
            ).normalized()
        assertEquals(56.dp, lensNorm.size)
        assertEquals(28.dp, lensNorm.blurRadius)
        assertEquals(0.dp, lensNorm.refractionHeight)
        assertEquals(96.dp, lensNorm.refractionAmount)
        assertEquals(1f, lensNorm.offsetXFraction)
        assertEquals(-1f, lensNorm.offsetYFraction)
        assertEquals(0.6f, lensNorm.sheenAlpha)
    }
}
