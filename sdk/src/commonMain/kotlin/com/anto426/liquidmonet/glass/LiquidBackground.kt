package com.anto426.liquidmonet.glass

import androidx.compose.animation.core.snap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.luminance
import com.anto426.liquidmonet.glass.background.LiquidLinearGradient
import com.anto426.liquidmonet.glass.background.LiquidRadialGradient
import com.anto426.liquidmonet.glass.background.motion.LiquidBackgroundMotion
import com.anto426.liquidmonet.glass.internal.LiquidWaveMath
import com.anto426.liquidmonet.glass.runtime.LocalLiquidGlassPerformance
import com.anto426.liquidmonet.glass.runtime.animateBackground
import com.anto426.liquidmonet.glass.runtime.renderDetailedBackground
import com.anto426.liquidmonet.motion.LiquidMotion
import com.anto426.liquidmonet.motion.animateLiquidColorAsState
import com.anto426.liquidmonet.motion.animateLiquidFloatAsState
import com.anto426.liquidmonet.motion.rememberLiquidInfiniteTransition
import com.anto426.liquidmonet.theme.LocalLiquidThemeRevealActive
import com.anto426.liquidmonet.theme.monet.LiquidMonetSeed
import com.anto426.liquidmonet.theme.monet.blend
import kotlin.math.PI

private fun sin(phase: Float): Float = LiquidWaveMath.sin(phase)

private fun cos(phase: Float): Float = LiquidWaveMath.cos(phase)

/**
 * Stati cromatici e sfumature supportati da LiquidBackground. Pura composizione di campi di colore
 * e gradienti armonizzati, senza disegni o tratti rigidi.
 */
enum class LiquidBackgroundEffect {
    /** Sfumature fluide cromatiche che si muovono e fondono organicamente */
    Aurora,
    /** Mesh cromatica diffusa a 5 poli con continue metamorfosi di colore */
    MeshGlow,
    /** Pulsazione radiale concentrica con alone e respirazione armonica */
    OrbitalPulse,
    /** Gradiente atmosferico zenitale verticale con morbido alone diffuso */
    RadiantBeam,
}

/**
 * LiquidBackground - Sintetizzatore di sfondi cromatici fluidi per Material 3.
 *
 * Realizzato esclusivamente con stati di colore e sfumature morbide (gradienti radiali e lineari
 * multi-stop), senza disegni, forme geometriche o linee di contorno.
 */
@Composable
fun LiquidBackground(
    modifier: Modifier = Modifier,
    effect: LiquidBackgroundEffect = LiquidBackgroundEffect.Aurora,
    isDark: Boolean = MaterialTheme.colorScheme.surface.luminance() < 0.5f,
    monetSeed: LiquidMonetSeed? = null,
    primaryOverride: Color? = null,
    secondaryOverride: Color? = null,
    tertiaryOverride: Color? = null,
    accentOverride: Color? = null,
    speedFactor: Float = 1.0f,
    intensity: Float = 1.0f,
    showVignette: Boolean = true,
) {
    val performance = LocalLiquidGlassPerformance.current
    val normalizedSpeed =
        if (speedFactor.isFinite()) {
            speedFactor.coerceIn(0.05f, 10f)
        } else {
            1f
        }
    val normalizedIntensity = if (intensity.isFinite()) intensity.coerceIn(0f, 1f) else 1f
    val drawDetailedBackground = performance.renderDetailedBackground
    val drawBackgroundMotion = normalizedIntensity > 0f && performance.animateBackground

    val colorScheme = MaterialTheme.colorScheme

    val rawPrimary =
        primaryOverride
            ?: monetSeed?.let { if (isDark) it.darkPrimary else it.lightPrimary }
            ?: colorScheme.primary.takeIf { it.isSpecified }
            ?: Color(0xFF0061A4)

    val rawSecondary =
        secondaryOverride
            ?: monetSeed?.let { if (isDark) it.darkSecondary else it.lightSecondary }
            ?: colorScheme.secondary.takeIf { it.isSpecified }
            ?: Color(0xFF535F70)

    val rawTertiary =
        tertiaryOverride
            ?: monetSeed?.let { if (isDark) it.darkTertiary else it.lightTertiary }
            ?: colorScheme.tertiary.takeIf { it.isSpecified }
            ?: Color(0xFF6B5778)

    val rawAccent =
        accentOverride
            ?: monetSeed?.let { blend(rawPrimary, rawTertiary, 0.45f) }
            ?: colorScheme.primaryContainer.takeIf { it.isSpecified }
            ?: Color(0xFFD6BAE4)

    val revealActive = LocalLiquidThemeRevealActive.current
    val rawLightPrimary = liftLightBackgroundPigment(rawPrimary, saturationBoost = 1.24f, minSat = 0.42f, maxSat = 0.62f, targetValue = 0.97f)
    val rawLightSecondary = liftLightBackgroundPigment(rawSecondary, saturationBoost = 1.28f, minSat = 0.34f, maxSat = 0.56f, targetValue = 0.96f)
    val rawLightTertiary = liftLightBackgroundPigment(rawTertiary, saturationBoost = 1.24f, minSat = 0.40f, maxSat = 0.60f, targetValue = 0.96f)
    val rawLightAccent = liftLightBackgroundPigment(rawAccent, saturationBoost = 1.22f, minSat = 0.38f, maxSat = 0.62f, targetValue = 0.98f)

    // Enrich pale Material 3 Tone-80 dark accents into deep jewel-toned pigments of the exact
    // same hue so dark backgrounds keep the chosen color instead of washing into pale gray fog.
    val rawDarkPrimary = enrichDarkBackgroundPigment(rawPrimary, saturationBoost = 1.55f, minSat = 0.56f, maxSat = 0.86f, targetValue = 0.78f)
    val rawDarkSecondary = enrichDarkBackgroundPigment(rawSecondary, saturationBoost = 1.48f, minSat = 0.44f, maxSat = 0.76f, targetValue = 0.72f)
    val rawDarkTertiary = enrichDarkBackgroundPigment(rawTertiary, saturationBoost = 1.52f, minSat = 0.50f, maxSat = 0.82f, targetValue = 0.76f)
    val rawDarkAccent = enrichDarkBackgroundPigment(rawAccent, saturationBoost = 1.45f, minSat = 0.48f, maxSat = 0.80f, targetValue = 0.80f)

    // 2. Transizione animata fluida tra cambi di colore/tema con singolo call-site stabile
    //    (istantanea durante il reveal GPU così la nuova polarità dentro l'onda è subito piena).
    val bgColorSpec =
        remember(performance, revealActive) {
            if (revealActive) snap<Color>()
            else LiquidMotion.tween<Color>(performance, 850)
        }
    val primaryState =
        animateLiquidColorAsState(
            targetValue = if (isDark) rawDarkPrimary else rawLightPrimary,
            animationSpec = bgColorSpec,
            label = "bgPrimary",
        )
    val secondaryState =
        animateLiquidColorAsState(
            targetValue = if (isDark) rawDarkSecondary else rawLightSecondary,
            animationSpec = bgColorSpec,
            label = "bgSecondary",
        )
    val tertiaryState =
        animateLiquidColorAsState(
            targetValue = if (isDark) rawDarkTertiary else rawLightTertiary,
            animationSpec = bgColorSpec,
            label = "bgTertiary",
        )
    val accentState =
        animateLiquidColorAsState(
            targetValue = if (isDark) rawDarkAccent else rawLightAccent,
            animationSpec = bgColorSpec,
            label = "bgAccent",
        )
    val darknessState =
        animateLiquidFloatAsState(
            targetValue = if (isDark) 1f else 0f,
            animationSpec =
                remember(performance, revealActive) {
                    if (revealActive) snap()
                    else LiquidMotion.tween(performance, 420, LiquidMotion.Emphasized)
                },
            label = "bgDarkness",
        )

    // 3. Oscillatori periodici per il moto continuo e vellutato delle sfumature
    val infiniteTransition = rememberLiquidInfiniteTransition(label = "LiquidBackgroundMotion")
    val twoPi = (2.0 * PI).toFloat()

    val p1State =
        if (drawBackgroundMotion) {
            LiquidBackgroundMotion.rememberP1(
                transition = infiniteTransition,
                initialValue = 0f,
                targetValue = twoPi,
                label = "p1",
                normalizedSpeed = normalizedSpeed,
            )
        } else {
            remember { mutableFloatStateOf(0f) }
        }

    val p2State =
        if (drawBackgroundMotion) {
            LiquidBackgroundMotion.rememberP2(
                transition = infiniteTransition,
                initialValue = 0f,
                targetValue = twoPi,
                label = "p2",
                normalizedSpeed = normalizedSpeed,
            )
        } else {
            remember { mutableFloatStateOf(1f) }
        }

    val p3State =
        if (drawBackgroundMotion) {
            LiquidBackgroundMotion.rememberP3(
                transition = infiniteTransition,
                initialValue = 0f,
                targetValue = twoPi,
                label = "p3",
                normalizedSpeed = normalizedSpeed,
            )
        } else {
            remember { mutableFloatStateOf(2f) }
        }

    val p4State =
        if (drawBackgroundMotion) {
            LiquidBackgroundMotion.rememberP4(
                transition = infiniteTransition,
                initialValue = 0f,
                targetValue = twoPi,
                label = "p4",
                normalizedSpeed = normalizedSpeed,
            )
        } else {
            remember { mutableFloatStateOf(0.5f) }
        }

    val lightNeutralCanvas = Color(0xFFF6F8FE)
    val darkNeutralCanvas = Color(0xFF0A0B0F)
    val themeCanvas = colorScheme.background.takeIf { it.isSpecified } ?: if (isDark) darkNeutralCanvas else lightNeutralCanvas
    val darkBaseCanvas = blend(darkNeutralCanvas, themeCanvas, 0.48f)

    Box(
        modifier.fillMaxSize().drawWithCache {
            val primary = primaryState.value
            val secondary = secondaryState.value
            val tertiary = tertiaryState.value
            val accent = accentState.value
            val darkness = darknessState.value.coerceIn(0f, 1f)
            val useDarkBlend = darkness >= 0.5f
            val effectBlend = if (useDarkBlend) BlendMode.Screen else BlendMode.SrcOver
            val lightCanvas = blend(lightNeutralCanvas, primary, 0.08f)
            val darkCanvas = blend(darkBaseCanvas, primary, 0.11f)
            val canvas = blend(lightCanvas, darkCanvas, darkness)
            val width = size.width
            val height = size.height
            val span = maxOf(width, height * 0.56f)

            fun lerpFloat(light: Float, dark: Float): Float = light + (dark - light) * darkness

            // The base itself carries the chosen color, including with the effects at zero.
            fun tint(color: Color, amount: Float) =
                blend(canvas, color, amount * lerpFloat(1.0f, 0.62f))

            val canvasBrush = when (effect) {
                LiquidBackgroundEffect.Aurora -> Brush.linearGradient(
                    listOf(
                        tint(primary, lerpFloat(0.26f, 0.23f)),
                        tint(secondary, lerpFloat(0.10f, 0.11f)),
                        tint(tertiary, lerpFloat(0.24f, 0.20f)),
                    ),
                    start = Offset(0f, height * 0.10f),
                    end = Offset(width, height * 0.90f),
                )
                LiquidBackgroundEffect.MeshGlow -> Brush.linearGradient(
                    listOf(
                        tint(secondary, lerpFloat(0.24f, 0.21f)),
                        tint(accent, lerpFloat(0.10f, 0.11f)),
                        tint(primary, lerpFloat(0.26f, 0.22f)),
                    ),
                    start = Offset(width, 0f),
                    end = Offset(0f, height),
                )
                LiquidBackgroundEffect.OrbitalPulse -> Brush.verticalGradient(
                    listOf(
                        tint(tertiary, lerpFloat(0.24f, 0.21f)),
                        tint(primary, 0.11f),
                        tint(secondary, lerpFloat(0.24f, 0.22f)),
                    ),
                )
                LiquidBackgroundEffect.RadiantBeam -> Brush.verticalGradient(
                    listOf(
                        tint(primary, lerpFloat(0.26f, 0.23f)),
                        tint(accent, 0.10f),
                        tint(secondary, lerpFloat(0.24f, 0.22f)),
                    ),
                )
            }

            fun field(color: Color, lightOpacity: Float, darkOpacity: Float): LiquidRadialGradient {
                val opacity = normalizedIntensity * lerpFloat(lightOpacity, darkOpacity)
                val midFactor = lerpFloat(0.50f, 0.38f)
                return LiquidRadialGradient(
                    listOf(
                        color.copy(alpha = opacity),
                        color.copy(alpha = opacity * midFactor),
                        color.copy(alpha = 0f),
                    ),
                )
            }

            val primaryField = field(primary, lightOpacity = 0.44f, darkOpacity = 0.36f)
            val secondaryField = field(secondary, lightOpacity = 0.34f, darkOpacity = 0.26f)
            val tertiaryField = field(tertiary, lightOpacity = 0.40f, darkOpacity = 0.32f)
            val accentField = field(accent, lightOpacity = 0.30f, darkOpacity = 0.22f)
            val orbitalHalo = LiquidRadialGradient(
                listOf(
                    primary.copy(alpha = 0f),
                    primary.copy(alpha = 0f),
                    primary.copy(alpha = normalizedIntensity * lerpFloat(0.36f, 0.23f)),
                    accent.copy(alpha = 0f),
                ),
            )
            val ribbon = LiquidLinearGradient(
                listOf(
                    primary.copy(alpha = 0f),
                    primary.copy(alpha = normalizedIntensity * lerpFloat(0.30f, 0.15f)),
                    accent.copy(alpha = normalizedIntensity * lerpFloat(0.24f, 0.11f)),
                    tertiary.copy(alpha = 0f),
                ),
            )
            val beam = LiquidLinearGradient(
                listOf(
                    accent.copy(alpha = 0f),
                    accent.copy(alpha = normalizedIntensity * lerpFloat(0.34f, 0.20f)),
                    primary.copy(alpha = normalizedIntensity * lerpFloat(0.26f, 0.13f)),
                    primary.copy(alpha = 0f),
                ),
            )
            val lightVignette = blend(primary, tertiary, 0.50f)
            val darkVignette = blend(Color.Black, tertiary, 0.42f)
            val vignetteColor = blend(lightVignette, darkVignette, darkness).copy(alpha = lerpFloat(0.14f, 0.24f))
            val vignette = Brush.radialGradient(
                0.0f to Color.Transparent,
                0.56f to Color.Transparent,
                1.0f to vignetteColor,
                center = Offset(width * 0.52f, height * 0.48f),
                radius = span * 1.45f,
            )

            onDrawBehind {
                drawRect(canvasBrush)

                if (normalizedIntensity > 0f) {
                    fun drawField(field: LiquidRadialGradient, x: Float, y: Float, radius: Float) {
                        field.draw(this, Offset(width * x, height * y), span * radius, effectBlend)
                    }

                    // The phases invalidate drawing without recomposing the whole scene.
                    val p1 = p1State.value
                    val p2 = p2State.value
                    val p3 = p3State.value
                    val p4 = p4State.value
                    when (effect) {
                        LiquidBackgroundEffect.Aurora -> {
                            // Two broad color bands drift past one another across the canvas.
                            ribbon.draw(
                                this,
                                start = Offset(width * (-0.22f + 0.10f * sin(p1)), height * 0.07f),
                                end = Offset(width * 1.14f, height * 0.72f),
                                blendMode = effectBlend,
                            )
                            drawField(tertiaryField, -0.04f + 0.12f * sin(p2), 0.27f, 0.85f)
                            drawField(primaryField, 0.87f, 0.38f + 0.10f * cos(p1), 0.88f)
                            drawField(secondaryField, 0.34f + 0.12f * cos(p3), 0.89f, 0.76f)
                            if (drawDetailedBackground) {
                                drawField(accentField, 0.56f, 0.64f + 0.09f * sin(p4), 0.62f)
                            }
                        }
                        LiquidBackgroundEffect.MeshGlow -> {
                            // Four offset pools form a mesh, with a smaller fifth pool between them.
                            drawField(primaryField, 0.19f + 0.11f * sin(p1), 0.15f, 0.64f)
                            drawField(tertiaryField, 0.84f, 0.28f + 0.08f * cos(p2), 0.60f)
                            drawField(secondaryField, 0.13f, 0.77f + 0.07f * cos(p1), 0.68f)
                            drawField(primaryField, 0.90f + 0.09f * cos(p3), 0.83f, 0.55f)
                            if (drawDetailedBackground) {
                                drawField(accentField, 0.49f + 0.11f * sin(p4), 0.49f, 0.46f)
                            }
                        }
                        LiquidBackgroundEffect.OrbitalPulse -> {
                            // An off-center halo breathes around a quieter, softly colored center.
                            val x = 0.68f + 0.06f * sin(p1)
                            val y = 0.38f + 0.06f * cos(p2)
                            val breath = 1f + 0.065f * sin(p4)
                            drawField(orbitalHalo, x, y, 0.89f * breath)
                            drawField(accentField, x, y, 0.44f * breath)
                            drawField(secondaryField, 0.13f + 0.06f * cos(p3), 0.80f, 0.70f)
                            if (drawDetailedBackground) {
                                drawField(tertiaryField, 1.02f, 0.70f, 0.54f)
                            }
                        }
                        LiquidBackgroundEffect.RadiantBeam -> {
                            // An angled shaft of light fades into cooler pools at the bottom.
                            val drift = 0.08f * sin(p1)
                            beam.draw(
                                this,
                                start = Offset(width * (-0.25f + drift), height * 0.37f),
                                end = Offset(width * (1.18f + drift), height * 0.61f),
                                blendMode = effectBlend,
                            )
                            drawField(primaryField, 0.72f + 0.09f * cos(p2), -0.08f, 0.92f)
                            drawField(tertiaryField, 0.12f, 0.92f + 0.07f * sin(p3), 0.69f)
                            if (drawDetailedBackground) {
                                drawField(accentField, 0.72f, 0.62f + 0.07f * sin(p4), 0.57f)
                            }
                        }
                    }
                }
                if (showVignette) drawRect(brush = vignette)
            }
        },
    )
}

/**
 * Lifts Material 3 Tone-40 light theme accents into luminous, high-chroma Monet pigments so light
 * backgrounds glow with sculpted color instead of turning muted gray when blended over pearl white.
 */
private fun liftLightBackgroundPigment(
    color: Color,
    saturationBoost: Float,
    minSat: Float,
    maxSat: Float,
    targetValue: Float,
): Color {
    val r = color.red
    val g = color.green
    val b = color.blue
    val maxC = maxOf(r, g, b)
    val minC = minOf(r, g, b)
    val delta = maxC - minC

    val saturation = if (maxC <= 0.0001f) 0f else delta / maxC
    if (saturation < 0.05f) {
        val neutralV = (0.86f + maxC * 0.10f).coerceIn(0.84f, 0.96f)
        return Color(neutralV, neutralV, neutralV, 1f)
    }

    val hue = when {
        delta <= 0.0001f -> 0f
        maxC == r -> 60f * (((g - b) / delta) % 6f)
        maxC == g -> 60f * (((b - r) / delta) + 2f)
        else -> 60f * (((r - g) / delta) + 4f)
    }.let { if (it < 0f) it + 360f else it }

    val liftedSat = (saturation * saturationBoost).coerceIn(minSat, maxSat)
    val c = targetValue * liftedSat
    val x = c * (1f - kotlin.math.abs(((hue / 60f) % 2f) - 1f))
    val m = targetValue - c
    val (rp, gp, bp) = when {
        hue < 60f -> Triple(c, x, 0f)
        hue < 120f -> Triple(x, c, 0f)
        hue < 180f -> Triple(0f, c, x)
        hue < 240f -> Triple(0f, x, c)
        hue < 300f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    return Color(
        red = (rp + m).coerceIn(0f, 1f),
        green = (gp + m).coerceIn(0f, 1f),
        blue = (bp + m).coerceIn(0f, 1f),
        alpha = 1f,
    )
}

/**
 * Enriches pale Material 3 Tone-80 dark accents into jewel-toned Monet pigments of the exact same
 * hue so dark backgrounds stay faithful to the user's chosen seed instead of turning pale gray.
 */
private fun enrichDarkBackgroundPigment(
    color: Color,
    saturationBoost: Float,
    minSat: Float,
    maxSat: Float,
    targetValue: Float,
): Color {
    val r = color.red
    val g = color.green
    val b = color.blue
    val maxC = maxOf(r, g, b)
    val minC = minOf(r, g, b)
    val delta = maxC - minC

    val saturation = if (maxC <= 0.0001f) 0f else delta / maxC
    if (saturation < 0.05f) {
        val neutralV = (0.36f + maxC * 0.16f).coerceIn(0.32f, 0.54f)
        return Color(neutralV, neutralV, neutralV, 1f)
    }

    val hue = when {
        delta <= 0.0001f -> 0f
        maxC == r -> 60f * (((g - b) / delta) % 6f)
        maxC == g -> 60f * (((b - r) / delta) + 2f)
        else -> 60f * (((r - g) / delta) + 4f)
    }.let { if (it < 0f) it + 360f else it }

    val enrichedSat = (saturation * saturationBoost).coerceIn(minSat, maxSat)
    val c = targetValue * enrichedSat
    val x = c * (1f - kotlin.math.abs(((hue / 60f) % 2f) - 1f))
    val m = targetValue - c
    val (rp, gp, bp) = when {
        hue < 60f -> Triple(c, x, 0f)
        hue < 120f -> Triple(x, c, 0f)
        hue < 180f -> Triple(0f, c, x)
        hue < 240f -> Triple(0f, x, c)
        hue < 300f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    return Color(
        red = (rp + m).coerceIn(0f, 1f),
        green = (gp + m).coerceIn(0f, 1f),
        blue = (bp + m).coerceIn(0f, 1f),
        alpha = 1f,
    )
}
