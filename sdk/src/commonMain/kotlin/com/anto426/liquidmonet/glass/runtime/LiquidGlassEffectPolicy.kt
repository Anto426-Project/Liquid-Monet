package com.anto426.liquidmonet.glass.runtime

import androidx.compose.runtime.Immutable
import com.anto426.liquidmonet.glass.LiquidGlassRole

/**
 * One global rendering decision shared by every Liquid Glass renderer.
 *
 * The theme selects the device budget; large cards receive a cheaper local material while compact
 * navigation and controls retain that budget. A card never changes the profile of its children.
 */
@Immutable
internal data class LiquidGlassEffectPolicy(
    val blur: Boolean,
    val refraction: Boolean,
    val chromaticAberration: Boolean,
    val highlight: Boolean,
    val shadow: Boolean,
    val innerShadow: Boolean,
)

/**
 * Large card surfaces keep live Snell refraction on HIGH/ULTRA tiers while capping backdrop
 * sampling resolution and optical scales so dense scrolling feeds stay smooth.
 */
internal fun LiquidGlassPerformanceState.surfacePerformance(
    isCardSurface: Boolean,
): LiquidGlassPerformanceState {
    if (!isCardSurface) return this
    val requestedOptics = opticalQualityTier ?: qualityTier
    return copy(
        qualityTier = LiquidGlassQualityTier.MINIMAL,
        opticalQualityTier = requestedOptics,
        blurScale = minOf(blurScale, 0.55f),
        refractionScale = minOf(refractionScale, 0.72f),
        chromaticAberrationScale = minOf(chromaticAberrationScale, 0.55f),
        renderResolutionScale =
            minOf(
                renderResolutionScale.takeIf { it.isFinite() } ?: 0.5f,
                LiquidGlassQualityTier.MINIMAL.renderResolutionScale,
            ).coerceAtLeast(0.25f),
    )
}

/** Resolves the one effect budget used by both public surfaces and internal renderers. */
internal fun LiquidGlassPerformanceState.effectPolicy(
    role: LiquidGlassRole,
    interactive: Boolean = false,
    isCardSurface: Boolean = false,
): LiquidGlassEffectPolicy {
    val tier = opticalQualityTier ?: qualityTier
    val canRenderEffects = tier != LiquidGlassQualityTier.MINIMAL
    val isLargeSurface =
        role == LiquidGlassRole.Surface ||
            role == LiquidGlassRole.Dialog ||
            role == LiquidGlassRole.Sheet ||
            role == LiquidGlassRole.Menu
    val isInteractiveControl = role == LiquidGlassRole.Control && interactive
    val isNavigationInteraction = role == LiquidGlassRole.Navigation && interactive
    val isCompactFunctionalSurface =
        role == LiquidGlassRole.Control ||
            role == LiquidGlassRole.Navigation ||
            role == LiquidGlassRole.TopBar
    // Even the lightest material retains its compact touch lens. Large static surfaces (including
    // cards) enable Snell refraction on HIGH and ULTRA while staying lightweight on BALANCED/MINIMAL.
    val canUseLens =
        refractionScale > 0f &&
            when (tier) {
                LiquidGlassQualityTier.MINIMAL -> isInteractiveControl || isNavigationInteraction
                LiquidGlassQualityTier.BALANCED -> isCompactFunctionalSurface
                LiquidGlassQualityTier.HIGH,
                LiquidGlassQualityTier.ULTRA ->
                    isLargeSurface || isCompactFunctionalSurface || interactive
            }

    val cardBlurAllowed = !isCardSurface || tier >= LiquidGlassQualityTier.HIGH
    return LiquidGlassEffectPolicy(
        blur =
            cardBlurAllowed && canRenderEffects && (role != LiquidGlassRole.Control || interactive),
        refraction = canUseLens,
        chromaticAberration = tier == LiquidGlassQualityTier.ULTRA && canUseLens,
        highlight = canRenderEffects,
        shadow =
            canRenderEffects && (isLargeSurface || isInteractiveControl || isNavigationInteraction),
        innerShadow =
            tier == LiquidGlassQualityTier.ULTRA &&
                (isLargeSurface || isInteractiveControl || isNavigationInteraction),
    )
}

/** Decorative animation follows requested material fidelity and explicit accessibility settings. */
internal val LiquidGlassPerformanceState.animateBackground: Boolean
    get() =
        motionScale > 0f && (opticalQualityTier ?: qualityTier) != LiquidGlassQualityTier.MINIMAL

/**
 * Loading feedback stays animated at every sampling budget, unless motion is explicitly reduced.
 */
internal val LiquidGlassPerformanceState.animateFunctionalContent: Boolean
    get() = motionScale > 0f

internal val LiquidGlassPerformanceState.renderDetailedBackground: Boolean
    get() = (opticalQualityTier ?: qualityTier) != LiquidGlassQualityTier.MINIMAL
