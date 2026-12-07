package com.anto426.liquidmonet.theme.monet

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

internal val White = Color(0xFFFFFFFF)
internal val Black = Color(0xFF000000)

fun contentColorFor(color: Color): Color {
    return if (color.luminance() > 0.179f) Black else White
}

fun blend(base: Color, overlay: Color, amount: Float): Color {
    val safeAmount = amount.coerceIn(0f, 1f)
    val inverse = 1f - safeAmount
    return Color(
        red = base.red * inverse + overlay.red * safeAmount,
        green = base.green * inverse + overlay.green * safeAmount,
        blue = base.blue * inverse + overlay.blue * safeAmount,
        alpha = 1f
    )
}

data class LiquidMonetSeed(
    val lightPrimary: Color,
    val darkPrimary: Color,
    val lightSecondary: Color,
    val darkSecondary: Color,
    val lightTertiary: Color,
    val darkTertiary: Color
) {
    companion object {
        fun fromColor(color: Color): LiquidMonetSeed {
            val (h, s, v) = color.toMonetHsv()
            if (s < 0.06f) {
                val lightPrimary = blend(color, Black, 0.22f)
                val darkPrimary = blend(color, White, 0.45f)
                val lightSecondary = blend(lightPrimary, Color(0xFF5A606A), 0.25f)
                val darkSecondary = blend(darkPrimary, Color(0xFFC2C7D0), 0.25f)
                val lightTertiary = blend(lightPrimary, Color(0xFF646974), 0.25f)
                val darkTertiary = blend(darkPrimary, Color(0xFFCFD3DC), 0.25f)
                return LiquidMonetSeed(
                    lightPrimary = lightPrimary,
                    darkPrimary = darkPrimary,
                    lightSecondary = lightSecondary,
                    darkSecondary = darkSecondary,
                    lightTertiary = lightTertiary,
                    darkTertiary = darkTertiary,
                )
            }

            // Preserve the exact chosen hue across both Light and Dark polarity instead of
            // bleaching darkPrimary with 40% white or mixing in fixed Sapphire/Violet anchors.
            val lightPrimary =
                monetHsvToColor(
                    hue = h,
                    saturation = s.coerceIn(0.38f, 0.92f),
                    value = v.coerceIn(0.34f, 0.62f),
                )
            val darkPrimary =
                monetHsvToColor(
                    hue = h,
                    saturation = (s * 0.80f).coerceIn(0.36f, 0.74f),
                    value = 0.92f,
                )
            val secondaryHue = (h + 16f) % 360f
            val lightSecondary =
                monetHsvToColor(
                    hue = secondaryHue,
                    saturation = (s * 0.58f).coerceIn(0.24f, 0.62f),
                    value = v.coerceIn(0.38f, 0.56f),
                )
            val darkSecondary =
                monetHsvToColor(
                    hue = secondaryHue,
                    saturation = (s * 0.52f).coerceIn(0.26f, 0.54f),
                    value = 0.84f,
                )
            val tertiaryHue = (h + 36f) % 360f
            val lightTertiary =
                monetHsvToColor(
                    hue = tertiaryHue,
                    saturation = (s * 0.68f).coerceIn(0.32f, 0.72f),
                    value = v.coerceIn(0.38f, 0.58f),
                )
            val darkTertiary =
                monetHsvToColor(
                    hue = tertiaryHue,
                    saturation = (s * 0.60f).coerceIn(0.34f, 0.64f),
                    value = 0.86f,
                )
            return LiquidMonetSeed(
                lightPrimary = lightPrimary,
                darkPrimary = darkPrimary,
                lightSecondary = lightSecondary,
                darkSecondary = darkSecondary,
                lightTertiary = lightTertiary,
                darkTertiary = darkTertiary,
            )
        }
    }
}

object LiquidMonetPresets {
    val Sapphire = LiquidMonetSeed(
        lightPrimary = Color(0xFF0061A4),
        darkPrimary = Color(0xFF9ECAFF),
        lightSecondary = Color(0xFF535F70),
        darkSecondary = Color(0xFFBBC7DB),
        lightTertiary = Color(0xFF6B5778),
        darkTertiary = Color(0xFFD6BAE4)
    )

    val Emerald = LiquidMonetSeed(
        lightPrimary = Color(0xFF006C4C),
        darkPrimary = Color(0xFF75DCAC),
        lightSecondary = Color(0xFF4C6356),
        darkSecondary = Color(0xFFB3CCBC),
        lightTertiary = Color(0xFF3D6373),
        darkTertiary = Color(0xFFA5CCE0)
    )

    val Sunset = LiquidMonetSeed(
        lightPrimary = Color(0xFF8B5000),
        darkPrimary = Color(0xFFFFB870),
        lightSecondary = Color(0xFF715B41),
        darkSecondary = Color(0xFFDFC2A4),
        lightTertiary = Color(0xFF53643E),
        darkTertiary = Color(0xFFB8CDA2)
    )

    val Violet = LiquidMonetSeed(
        lightPrimary = Color(0xFF6B4EA2),
        darkPrimary = Color(0xFFD3BBFF),
        lightSecondary = Color(0xFF625B71),
        darkSecondary = Color(0xFFCCC2DC),
        lightTertiary = Color(0xFF7E5260),
        darkTertiary = Color(0xFFEFB8C8)
    )
}

object LiquidMonetEngine {

    @Composable
    fun generateColorScheme(
        darkTheme: Boolean,
        useSystemDynamic: Boolean = true,
        customSeed: LiquidMonetSeed = LiquidMonetPresets.Sapphire
    ): ColorScheme {
        val seed = if (useSystemDynamic) {
            platformMonetSeed(customSeed)
        } else {
            customSeed
        }
        return remember(seed, darkTheme) { seed.toMaterial3ExpressiveScheme(darkTheme) }
    }

    private fun LiquidMonetSeed.toMaterial3ExpressiveScheme(darkTheme: Boolean): ColorScheme {
        val seedPrimary = (if (darkTheme) darkPrimary else lightPrimary).copy(alpha = 1f)
        val seedSecondary = (if (darkTheme) darkSecondary else lightSecondary).copy(alpha = 1f)
        val seedTertiary = (if (darkTheme) darkTertiary else lightTertiary).copy(alpha = 1f)
        val lightBase = Color(0xFFFAFBFD)
        val lightDim = blend(Color(0xFFE4E9F2), seedPrimary, 0.14f)
        val primary = if (darkTheme) seedPrimary else readableLightAccent(seedPrimary, lightDim)
        val secondary = if (darkTheme) seedSecondary else readableLightAccent(seedSecondary, lightDim)
        val tertiary = if (darkTheme) seedTertiary else readableLightAccent(seedTertiary, lightDim)
        val error = if (darkTheme) Color(0xFFFFB4AB) else Color(0xFFBA1A1A)
        val target = if (darkTheme) Black else White

        val primaryContainer = blend(seedPrimary, target, if (darkTheme) 0.42f else 0.80f)
        val secondaryContainer = blend(seedSecondary, target, if (darkTheme) 0.40f else 0.82f)
        val tertiaryContainer = blend(seedTertiary, target, if (darkTheme) 0.40f else 0.82f)
        val errorContainer = blend(error, target, if (darkTheme) 0.40f else 0.84f)

        return if (darkTheme) {
            val neutralBackground = blend(Color(0xFF0A0B0F), seedPrimary, 0.055f)
            val neutralSurface = blend(Color(0xFF121318), seedPrimary, 0.045f)
            val neutralOnSurface = blend(Color(0xFFF0F2F6), seedPrimary, 0.05f)
            val neutralOnSurfaceVariant = blend(Color(0xFFC2C6D0), seedPrimary, 0.11f)

            darkColorScheme(
                primary = primary,
                onPrimary = contentColorFor(primary),
                primaryContainer = primaryContainer,
                onPrimaryContainer = contentColorFor(primaryContainer),
                secondary = secondary,
                onSecondary = contentColorFor(secondary),
                secondaryContainer = secondaryContainer,
                onSecondaryContainer = contentColorFor(secondaryContainer),
                tertiary = tertiary,
                onTertiary = contentColorFor(tertiary),
                tertiaryContainer = tertiaryContainer,
                onTertiaryContainer = contentColorFor(tertiaryContainer),
                error = error,
                onError = contentColorFor(error),
                errorContainer = errorContainer,
                onErrorContainer = contentColorFor(errorContainer),
                background = neutralBackground,
                onBackground = neutralOnSurface,
                surface = neutralSurface,
                onSurface = neutralOnSurface,
                surfaceDim = blend(Color(0xFF0E0F14), seedPrimary, 0.04f),
                surfaceBright = blend(Color(0xFF32343C), seedPrimary, 0.07f),
                surfaceContainerLowest = blend(Color(0xFF0B0C10), seedPrimary, 0.035f),
                surfaceContainerLow = blend(Color(0xFF15171D), seedPrimary, 0.045f),
                surfaceContainer = blend(Color(0xFF1D1F26), seedPrimary, 0.055f),
                surfaceContainerHigh = blend(Color(0xFF252730), seedPrimary, 0.065f),
                surfaceContainerHighest = blend(Color(0xFF2E313B), seedPrimary, 0.075f),
                surfaceVariant = blend(Color(0xFF22242C), seedSecondary, 0.08f),
                onSurfaceVariant = neutralOnSurfaceVariant,
                outline = blend(Color(0xFF4A4E58), seedPrimary, 0.16f),
                outlineVariant = blend(Color(0xFF2E313A), seedPrimary, 0.12f),
                inverseSurface = blend(Color(0xFFECEEF3), seedPrimary, 0.04f),
                inverseOnSurface = Color(0xFF20222A),
                inversePrimary = blend(primary, White, 0.34f),
                surfaceTint = Color.Transparent, // ZERO TINTING OF SURFACES
                scrim = Black
            )
        } else {
            val onSurface = blend(Color(0xFF10131A), seedPrimary, 0.08f)
            val onSurfaceVariant = readableLightAccent(blend(Color(0xFF474C5A), seedPrimary, 0.10f), lightDim)

            lightColorScheme(
                primary = primary,
                onPrimary = contentColorFor(primary),
                primaryContainer = primaryContainer,
                onPrimaryContainer = contentColorFor(primaryContainer),
                secondary = secondary,
                onSecondary = contentColorFor(secondary),
                secondaryContainer = secondaryContainer,
                onSecondaryContainer = contentColorFor(secondaryContainer),
                tertiary = tertiary,
                onTertiary = contentColorFor(tertiary),
                tertiaryContainer = tertiaryContainer,
                onTertiaryContainer = contentColorFor(tertiaryContainer),
                error = error,
                onError = contentColorFor(error),
                errorContainer = errorContainer,
                onErrorContainer = contentColorFor(errorContainer),
                background = blend(Color(0xFFF6F8FC), seedPrimary, 0.06f),
                onBackground = onSurface,
                surface = blend(lightBase, seedPrimary, 0.04f),
                onSurface = onSurface,
                surfaceDim = lightDim,
                surfaceBright = White,
                surfaceContainerLowest = White,
                surfaceContainerLow = blend(Color(0xFFFCFDFF), seedPrimary, 0.025f),
                surfaceContainer = blend(Color(0xFFF3F6FA), seedPrimary, 0.065f),
                surfaceContainerHigh = blend(Color(0xFFEDF1F7), seedPrimary, 0.085f),
                surfaceContainerHighest = blend(Color(0xFFE7ECF4), seedPrimary, 0.11f),
                surfaceVariant = blend(Color(0xFFEEF1F7), seedSecondary, 0.10f),
                onSurfaceVariant = onSurfaceVariant,
                outline = blend(Color(0xFF7B8190), seedPrimary, 0.14f),
                outlineVariant = blend(Color(0xFFD5DAE4), seedPrimary, 0.14f),
                inverseSurface = Color(0xFF1A1D24),
                inverseOnSurface = Color(0xFFF7F9FC),
                inversePrimary = blend(primary, Black, 0.22f),
                surfaceTint = Color.Transparent,
                scrim = Black
            )
        }
    }
}

/** Darken only the usable foreground; light surfaces and containers still use the original seed. */
internal fun readableLightAccent(color: Color, background: Color): Color {
    val maxForegroundLuminance = (background.luminance() + 0.05f) / 4.5f - 0.05f
    if (color.luminance() <= maxForegroundLuminance) return color

    var low = 0f
    var high = 1f
    repeat(10) {
        val amount = (low + high) / 2f
        if (blend(color, Black, amount).luminance() > maxForegroundLuminance) {
            low = amount
        } else {
            high = amount
        }
    }
    return blend(color, Black, high)
}

@Composable
internal expect fun platformMonetSeed(fallback: LiquidMonetSeed): LiquidMonetSeed

internal fun Color.toMonetHsv(): Triple<Float, Float, Float> {
    val r = red
    val g = green
    val b = blue
    val maxC = maxOf(r, g, b)
    val minC = minOf(r, g, b)
    val delta = maxC - minC
    val hue =
        when {
            delta <= 0.0001f -> 0f
            maxC == r -> 60f * (((g - b) / delta) % 6f)
            maxC == g -> 60f * (((b - r) / delta) + 2f)
            else -> 60f * (((r - g) / delta) + 4f)
        }.let { if (it < 0f) it + 360f else it }
    val saturation = if (maxC <= 0.0001f) 0f else delta / maxC
    return Triple(hue, saturation, maxC)
}

internal fun monetHsvToColor(hue: Float, saturation: Float, value: Float): Color {
    val h = ((hue % 360f) + 360f) % 360f
    val s = saturation.coerceIn(0f, 1f)
    val v = value.coerceIn(0f, 1f)
    val c = v * s
    val x = c * (1f - kotlin.math.abs(((h / 60f) % 2f) - 1f))
    val m = v - c
    val (rp, gp, bp) =
        when {
            h < 60f -> Triple(c, x, 0f)
            h < 120f -> Triple(x, c, 0f)
            h < 180f -> Triple(0f, c, x)
            h < 240f -> Triple(0f, x, c)
            h < 300f -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }
    return Color(
        red = (rp + m).coerceIn(0f, 1f),
        green = (gp + m).coerceIn(0f, 1f),
        blue = (bp + m).coerceIn(0f, 1f),
        alpha = 1f,
    )
}
