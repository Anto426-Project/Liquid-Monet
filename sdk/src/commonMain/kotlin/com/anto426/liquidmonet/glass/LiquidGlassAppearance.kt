package com.anto426.liquidmonet.glass

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.anto426.liquidmonet.glass.runtime.LiquidGlassPerformanceState
import com.anto426.liquidmonet.glass.runtime.LiquidGlassPreset
import com.anto426.liquidmonet.glass.runtime.effectPolicy
import com.anto426.liquidmonet.glass.runtime.surfacePerformance
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.highlight.HighlightStyle
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow

/**
 * Controls how per-element [LiquidGlassAppearance] overrides interact with the device and role
 * performance budget.
 */
enum class LiquidGlassOpticalBudget {
    /**
     * Uses the role/device budget by default, while honoring every optical parameter explicitly set
     * on [LiquidGlassAppearance] (bounded only by platform shader/RenderEffect support).
     */
    Auto,

    /**
     * Scales and gates even explicit [LiquidGlassAppearance] overrides through the device and role
     * performance policy.
     */
    StrictDeviceBudget,

    /**
     * Disables role/card downscaling and policy gating for this element (bounded only by platform
     * shader/RenderEffect support).
     */
    Unrestricted,
}

/**
 * Per-element optical controls for `Modifier.liquidGlass`, [LiquidGlass], and `LiquidCard`.
 *
 * Any `null` property falls back to the semantic role style and active performance policy.
 * Pass explicit values (including `0.dp`, `0f`, or [LiquidGlassAppearanceDefaults.NoHighlight] /
 * [LiquidGlassAppearanceDefaults.NoShadow] / [LiquidGlassAppearanceDefaults.NoInnerShadow]) to
 * fine-tune or disable individual Kyant backdrop effects on a single surface.
 */
@Immutable
data class LiquidGlassAppearance(
    val blurRadius: Dp? = null,
    val blurEdgeTreatment: TileMode? = null,
    val refractionHeight: Dp? = null,
    val refractionAmount: Dp? = null,
    val depthEffect: Boolean? = null,
    val chromaticAberration: Float? = null,
    val brightness: Float? = null,
    val contrast: Float? = null,
    val saturation: Float? = null,
    val ambientTintAlpha: Float? = null,
    val highlight: Highlight? = null,
    val shadow: Shadow? = null,
    val innerShadow: InnerShadow? = null,
    val resolutionScale: Float? = null,
    val opticalBudget: LiquidGlassOpticalBudget = LiquidGlassOpticalBudget.Auto,
) {
    init {
        if (blurRadius != null) {
            require(blurRadius >= 0.dp) { "LiquidGlassAppearance blurRadius must not be negative." }
        }
        if (refractionHeight != null) {
            require(refractionHeight >= 0.dp) {
                "LiquidGlassAppearance refractionHeight must not be negative."
            }
        }
        if (refractionAmount != null) {
            require(refractionAmount >= 0.dp) {
                "LiquidGlassAppearance refractionAmount must not be negative."
            }
        }
        if (chromaticAberration != null) {
            require(chromaticAberration.isFinite() && chromaticAberration >= 0f) {
                "LiquidGlassAppearance chromaticAberration must be finite and non-negative."
            }
        }
        if (brightness != null) {
            require(brightness.isFinite()) { "LiquidGlassAppearance brightness must be finite." }
        }
        if (contrast != null) {
            require(contrast.isFinite() && contrast >= 0f) {
                "LiquidGlassAppearance contrast must be finite and non-negative."
            }
        }
        if (saturation != null) {
            require(saturation.isFinite() && saturation >= 0f) {
                "LiquidGlassAppearance saturation must be finite and non-negative."
            }
        }
        if (ambientTintAlpha != null) {
            require(ambientTintAlpha.isFinite() && ambientTintAlpha in 0f..1f) {
                "LiquidGlassAppearance ambientTintAlpha must be in 0f..1f."
            }
        }
        if (resolutionScale != null) {
            require(resolutionScale.isFinite() && resolutionScale in 0.25f..1f) {
                "LiquidGlassAppearance resolutionScale must be in 0.25f..1f."
            }
        }
    }

    internal val hasOpticalSamplingOverrides: Boolean
        get() =
            blurRadius != null ||
                refractionHeight != null ||
                refractionAmount != null ||
                chromaticAberration != null ||
                brightness != null ||
                contrast != null ||
                saturation != null ||
                highlight != null ||
                innerShadow != null

    companion object {
        val Default: LiquidGlassAppearance = LiquidGlassAppearance()
    }
}

/** Convenience sentinels and optical presets for [LiquidGlassAppearance]. */
object LiquidGlassAppearanceDefaults {
    /** Explicitly disables rim highlight on a single glass surface. */
    val NoHighlight: Highlight =
        Highlight(width = 0.dp, blurRadius = 0.dp, alpha = 0f, style = HighlightStyle.Plain)

    /** Explicitly disables outer drop shadow on a single glass surface. */
    val NoShadow: Shadow = Shadow(radius = 0.dp, alpha = 0f)

    /** Explicitly disables inner rim shadow on a single glass surface. */
    val NoInnerShadow: InnerShadow = InnerShadow(radius = 0.dp, alpha = 0f)

    /** Crisp translucent crystal glass with directional specular highlight and subtle dispersion. */
    val Crystal: LiquidGlassAppearance =
        LiquidGlassAppearance(
            blurRadius = 4.dp,
            refractionHeight = 16.dp,
            refractionAmount = 32.dp,
            depthEffect = true,
            chromaticAberration = 0.45f,
            saturation = 1.5f,
            highlight = Highlight.Default,
            innerShadow = InnerShadow(radius = 4.dp, alpha = 0.14f),
        )

    /** Soft frosted glass with stronger blur, ambient edge lighting, and no chromatic dispersion. */
    val Frosted: LiquidGlassAppearance =
        LiquidGlassAppearance(
            blurRadius = 18.dp,
            refractionHeight = 14.dp,
            refractionAmount = 24.dp,
            depthEffect = true,
            chromaticAberration = 0f,
            saturation = 1.35f,
            highlight = Highlight.Ambient,
        )

    /** Pure refractive lens with zero blur and strong optical dispersion, matching Kyant's playground. */
    val ClearLens: LiquidGlassAppearance =
        LiquidGlassAppearance(
            blurRadius = 0.dp,
            refractionHeight = 24.dp,
            refractionAmount = 48.dp,
            depthEffect = true,
            chromaticAberration = 0.65f,
            saturation = 1.5f,
            highlight = Highlight.Default,
        )
}

@Immutable
internal data class ResolvedLiquidGlassOptics(
    val blurRadius: Dp,
    val blurUsesExplicitValue: Boolean,
    val blurEdgeTreatment: TileMode,
    val refractionHeight: Dp,
    val refractionAmount: Dp,
    val refractionHeightUsesExplicitValue: Boolean,
    val refractionAmountUsesExplicitValue: Boolean,
    val depthEffect: Boolean,
    val chromaticAberration: Float,
    val brightness: Float,
    val contrast: Float,
    val saturation: Float,
    val ambientTintAlpha: Float,
    val highlight: Highlight?,
    val shadow: Shadow?,
    val innerShadow: InnerShadow?,
    val resolutionScale: Float,
    val isEssentialChrome: Boolean,
) {
    val useBlur: Boolean
        get() = blurRadius > 0.dp

    val useRefraction: Boolean
        get() = refractionHeight > 0.dp && refractionAmount > 0.dp
}

internal fun resolveLiquidGlassOptics(
    role: LiquidGlassRole,
    isCardSurface: Boolean,
    isLightSurface: Boolean,
    interactive: Boolean,
    preset: LiquidGlassPreset?,
    performance: LiquidGlassPerformanceState,
    appearance: LiquidGlassAppearance,
    legibilitySpec: LiquidGlassLegibilitySpec,
    useAdaptiveLegibilityFallback: Boolean,
): ResolvedLiquidGlassOptics {
    val strict = appearance.opticalBudget == LiquidGlassOpticalBudget.StrictDeviceBudget
    val unrestricted = appearance.opticalBudget == LiquidGlassOpticalBudget.Unrestricted
    val effectivePerformance =
        if (unrestricted) performance else performance.surfacePerformance(isCardSurface)
    val style = LiquidGlassStyleManager.resolve(role)
    val basePreset = preset ?: style.preset
    val tokens = basePreset.resolve(effectivePerformance)
    val policy = effectivePerformance.effectPolicy(role, interactive, isCardSurface)
    val liquidStrength = performance.liquidIntensity.coerceIn(0f, 1f)

    val isEssentialChrome =
        !unrestricted &&
            (effectivePerformance.opticalQualityTier ?: effectivePerformance.qualityTier) ==
                com.anto426.liquidmonet.glass.runtime.LiquidGlassQualityTier.MINIMAL &&
            role != LiquidGlassRole.Surface &&
            !isCardSurface

    val resolvedBlurRadius =
        when {
            appearance.blurRadius != null ->
                if (strict) {
                    if (policy.blur) appearance.blurRadius * effectivePerformance.blurScale else 0.dp
                } else {
                    appearance.blurRadius
                }
            unrestricted || policy.blur -> tokens.blurRadius
            else -> 0.dp
        }
    val blurEdgeTreatment = appearance.blurEdgeTreatment ?: TileMode.Clamp

    val hasExplicitRefraction =
        appearance.refractionHeight != null || appearance.refractionAmount != null
    val allowRefraction =
        when {
            strict -> policy.refraction
            unrestricted -> true
            hasExplicitRefraction -> true
            else -> policy.refraction
        }
    val resolvedRefractionHeight =
        if (!allowRefraction) {
            0.dp
        } else if (appearance.refractionHeight != null) {
            if (strict) appearance.refractionHeight * effectivePerformance.refractionScale
            else appearance.refractionHeight
        } else if (hasExplicitRefraction && !strict) {
            basePreset.refractionHeight
        } else {
            tokens.refractionHeight
        }
    val resolvedRefractionAmount =
        if (!allowRefraction) {
            0.dp
        } else if (appearance.refractionAmount != null) {
            if (strict) appearance.refractionAmount * effectivePerformance.refractionScale
            else appearance.refractionAmount
        } else if (hasExplicitRefraction && !strict) {
            basePreset.refractionAmount
        } else {
            tokens.refractionAmount
        }
    val useRefraction = resolvedRefractionHeight > 0.dp && resolvedRefractionAmount > 0.dp
    val depthEffect = appearance.depthEffect ?: true

    val resolvedChromaticAberration =
        when {
            !useRefraction -> 0f
            appearance.chromaticAberration != null ->
                if (strict) {
                    if (policy.chromaticAberration) {
                        appearance.chromaticAberration * effectivePerformance.chromaticAberrationScale
                    } else {
                        0f
                    }
                } else {
                    appearance.chromaticAberration
                }
            (unrestricted || policy.chromaticAberration) && tokens.chromaticAberration >= 0.08f -> 1f
            else -> 0f
        }

    val baseBrightness =
        appearance.brightness ?: (if (isLightSurface) style.lightBrightness * liquidStrength else 0f)
    val resolvedBrightness =
        if (useAdaptiveLegibilityFallback && appearance.brightness == null) {
            baseBrightness + legibilitySpec.fallbackBrightnessDelta
        } else {
            baseBrightness
        }
    val resolvedContrast =
        appearance.contrast ?: (if (useAdaptiveLegibilityFallback) legibilitySpec.fallbackContrast else 1f)
    val resolvedSaturation =
        appearance.saturation ?: (1f + (style.saturation - 1f) * liquidStrength)

    val resolvedAmbientTintAlpha =
        when {
            appearance.ambientTintAlpha != null -> appearance.ambientTintAlpha
            isEssentialChrome -> 0f
            else ->
                LiquidGlassStyleManager.ambientTintAlpha(isLightSurface) *
                    (0.35f + 0.65f * liquidStrength)
        }

    val resolvedHighlight =
        when {
            appearance.highlight != null -> {
                val custom = appearance.highlight
                if (custom.width <= 0.dp || custom.alpha <= 0f) {
                    null
                } else if (strict && !policy.highlight) {
                    null
                } else if (
                    !isLightSurface &&
                        custom.style is HighlightStyle.Ambient &&
                        custom.style.darkWeight == HighlightStyle.Companion.Ambient.darkWeight
                ) {
                    // On dark glass, attenuate the shadow side of default Ambient bevels so the
                    // top-left rim stays soft and glassy instead of reading as a harsh black line.
                    custom.copy(style = custom.style.copy(darkWeight = 0.22f))
                } else {
                    custom
                }
            }
            (unrestricted || policy.highlight) && style.highlightAlpha > 0f ->
                Highlight.Plain.copy(
                    alpha = style.highlightAlpha * (0.45f + 0.55f * liquidStrength)
                )
            else -> null
        }

    val resolvedShadow =
        when {
            appearance.shadow != null -> {
                val custom = appearance.shadow
                if (custom.radius <= 0.dp || custom.alpha <= 0f) {
                    null
                } else if (strict && !policy.shadow) {
                    null
                } else {
                    custom
                }
            }
            (unrestricted || policy.shadow) && style.shadowRadius > 0.dp && style.shadowAlpha > 0f -> {
                val shadowAlpha =
                    if (isLightSurface) style.shadowAlpha * 0.54f else style.shadowAlpha
                Shadow(
                    radius = style.shadowRadius,
                    color = Color.Black.copy(alpha = shadowAlpha),
                )
            }
            else -> null
        }

    val resolvedInnerShadow =
        when {
            appearance.innerShadow != null -> {
                val custom = appearance.innerShadow
                if (custom.radius <= 0.dp || custom.alpha <= 0f) {
                    null
                } else if (strict && !policy.innerShadow) {
                    null
                } else {
                    custom
                }
            }
            (unrestricted || policy.innerShadow) &&
                style.innerShadowRadius > 0.dp &&
                style.innerShadowAlpha > 0f -> {
                val innerAlpha =
                    style.innerShadowAlpha *
                        (if (isLightSurface) 0.50f else 1f) *
                        (0.55f + 0.45f * liquidStrength)
                InnerShadow(
                    radius = style.innerShadowRadius,
                    alpha = innerAlpha,
                )
            }
            else -> null
        }

    val resolvedResolutionScale =
        when {
            appearance.resolutionScale != null -> appearance.resolutionScale
            !strict && (unrestricted || appearance.hasOpticalSamplingOverrides) ->
                performance.renderResolutionScale
                    .takeIf { it.isFinite() }
                    ?.coerceIn(0.25f, 1f) ?: 1f
            else -> effectivePerformance.renderResolutionScale
        }

    return ResolvedLiquidGlassOptics(
        blurRadius = resolvedBlurRadius,
        blurUsesExplicitValue = appearance.blurRadius != null,
        blurEdgeTreatment = blurEdgeTreatment,
        refractionHeight = resolvedRefractionHeight,
        refractionAmount = resolvedRefractionAmount,
        refractionHeightUsesExplicitValue = appearance.refractionHeight != null,
        refractionAmountUsesExplicitValue = appearance.refractionAmount != null,
        depthEffect = depthEffect,
        chromaticAberration = resolvedChromaticAberration,
        brightness = resolvedBrightness,
        contrast = resolvedContrast,
        saturation = resolvedSaturation,
        ambientTintAlpha = resolvedAmbientTintAlpha,
        highlight = resolvedHighlight,
        shadow = resolvedShadow,
        innerShadow = resolvedInnerShadow,
        resolutionScale = resolvedResolutionScale,
        isEssentialChrome = isEssentialChrome,
    )
}
