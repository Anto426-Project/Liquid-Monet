package com.anto426.liquidmonet.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.luminance
import com.anto426.liquidmonet.theme.monet.LiquidMonetPresets
import com.anto426.liquidmonet.theme.monet.blend
import com.anto426.liquidmonet.theme.monet.contentColorFor as monetContentColorFor
import com.anto426.liquidmonet.theme.monet.readableLightAccent

/**
 * Semantic colors shared by Liquid Monet components.
 *
 * Container colors are intentionally translucent: they are overlays applied to refracted scene
 * content, not opaque Material surfaces. Content colors remain derived from [ColorScheme] so they
 * retain contrast in both light and dark themes.
 */
@Immutable
data class LiquidGlassColors(
    val content: Color,
    val secondaryContent: Color,
    val disabledContent: Color,
    val neutralContainer: Color,
    val accentContainer: Color,
    val selectedContainer: Color,
    val inactiveTrack: Color,
    val activeTrack: Color,
    val focusIndicator: Color,
    val outline: Color,
    val scrim: Color,
    val success: Color,
    val warning: Color,
    val error: Color
)

object LiquidGlassDefaults {
    /**
     * Builds adaptive glass colors from any Material 3 [colorScheme].
     *
     * [success] and [warning] default to Monet-harmonized semantic accents derived from the active
     * [colorScheme] (with WCAG contrast clamping in light mode) and can be overridden individually.
     */
    fun colors(
        colorScheme: ColorScheme,
        success: Color = Color.Unspecified,
        warning: Color = Color.Unspecified,
        error: Color = Color.Unspecified,
    ): LiquidGlassColors {
        val isLight = colorScheme.surface.luminance() > 0.5f
        val successAnchor =
            if (isLight) LiquidMonetPresets.Emerald.lightPrimary
            else LiquidMonetPresets.Emerald.darkPrimary
        val warningAnchor =
            if (isLight) LiquidMonetPresets.Sunset.lightPrimary
            else LiquidMonetPresets.Sunset.darkPrimary
        val harmonizedSuccess =
            blend(successAnchor, colorScheme.primary, 0.12f).let { candidate ->
                if (isLight) readableLightAccent(candidate, colorScheme.surfaceDim) else candidate
            }
        val harmonizedWarning =
            blend(warningAnchor, colorScheme.primary, 0.10f).let { candidate ->
                if (isLight) readableLightAccent(candidate, colorScheme.surfaceDim) else candidate
            }

        return LiquidGlassColors(
            content = colorScheme.onSurface,
            secondaryContent = colorScheme.onSurfaceVariant,
            disabledContent = colorScheme.onSurface.copy(alpha = 0.38f),
            neutralContainer = colorScheme.onSurface.copy(alpha = if (isLight) 0.05f else 0.08f),
            accentContainer = colorScheme.primary.copy(alpha = if (isLight) 0.14f else 0.22f),
            selectedContainer = colorScheme.primary.copy(alpha = if (isLight) 0.20f else 0.28f),
            inactiveTrack = colorScheme.onSurface.copy(alpha = if (isLight) 0.12f else 0.18f),
            activeTrack = colorScheme.primary.copy(alpha = if (isLight) 0.62f else 0.52f),
            focusIndicator = colorScheme.primary.copy(alpha = if (isLight) 0.80f else 0.72f),
            outline =
                blend(colorScheme.onSurface, colorScheme.primary, 0.22f)
                    .copy(alpha = if (isLight) 0.16f else 0.26f),
            scrim = Color(0xFF0E1320).copy(alpha = if (isLight) 0.18f else 0.32f),
            success = if (success.isSpecified) success else harmonizedSuccess,
            warning = if (warning.isSpecified) warning else harmonizedWarning,
            error = if (error.isSpecified) error else colorScheme.error,
        )
    }

    /**
     * Uses the active Monet foreground for translucent glass and the theme engine's contrast
     * resolver only when a caller replaces the material with an effectively opaque color.
     */
    fun contentColorFor(
        containerColor: Color?,
        colorScheme: ColorScheme
    ): Color = if (containerColor != null && containerColor.alpha >= 0.50f) {
        monetContentColorFor(containerColor)
    } else {
        colorScheme.onSurface
    }
}

internal val LocalLiquidGlassColors = compositionLocalOf<LiquidGlassColors?> { null }

/** Access to the active semantic glass palette. */
object LiquidGlassTheme {
    val colors: LiquidGlassColors
        @Composable get() {
            val provided = LocalLiquidGlassColors.current
            val scheme = MaterialTheme.colorScheme
            // If a subtree overrides MaterialTheme with an inverted dark/light ColorScheme
            // (e.g. a dark hero card inside a light screen), re-derive matching glass colors.
            if (provided != null) {
                val providedIsLightContent = provided.content.luminance() > 0.5f
                val schemeIsLightContent = scheme.onSurface.luminance() > 0.5f
                if (providedIsLightContent == schemeIsLightContent) return provided
            }
            return LiquidGlassDefaults.colors(scheme)
        }
}
