package com.anto426.liquidmonet.glass

import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.anto426.liquidmonet.glass.runtime.LiquidGlassPerformanceState
import com.anto426.liquidmonet.glass.runtime.LiquidGlassPreset
import com.anto426.liquidmonet.glass.runtime.LiquidGlassQualityTier
import com.anto426.liquidmonet.glass.runtime.LocalLiquidGlassPerformance
import com.anto426.liquidmonet.theme.monet.blend
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.BackdropEffectScope
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.adaptiveLegibility
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.colorControls
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.isRuntimeShaderSupported
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow

/** Applies the canonical stable glass pipeline and clips content with the same [shape]. */
@Composable
fun Modifier.liquidGlass(
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
    shape: Shape,
    role: LiquidGlassRole = LiquidGlassRole.Surface,
    containerColor: Color? = null,
    preset: LiquidGlassPreset? = null,
    performance: LiquidGlassPerformanceState = LocalLiquidGlassPerformance.current,
    layerBlock: (GraphicsLayerScope.() -> Unit)? = null,
    exportedBackdrop: LayerBackdrop? = null,
    backdropPolicy: LiquidGlassBackdropPolicy = LiquidGlassBackdropPolicy.SceneFirst,
    interactive: Boolean = layerBlock != null,
    legibility: LiquidGlassLegibility = LocalLiquidGlassLegibility.current,
    appearance: LiquidGlassAppearance = LiquidGlassAppearance.Default,
    extraEffects: (BackdropEffectScope.() -> Unit)? = null,
    onDrawBehind: (DrawScope.() -> Unit)? = null,
    onDrawFront: (DrawScope.() -> Unit)? = null,
): Modifier =
    liquidGlass(
        backdrop = backdrop,
        shape = shape,
        isCardSurface = false,
        role = role,
        containerColor = containerColor,
        preset = preset,
        performance = performance,
        layerBlock = layerBlock,
        exportedBackdrop = exportedBackdrop,
        backdropPolicy = backdropPolicy,
        interactive = interactive,
        legibility = legibility,
        appearance = appearance,
        extraEffects = extraEffects,
        onDrawBehind = onDrawBehind,
        onDrawFront = onDrawFront,
    )

/** Only LiquidCard selects this treatment. The flag stays local to its optical background. */
@Composable
internal fun Modifier.liquidGlass(
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
    shape: Shape,
    isCardSurface: Boolean,
    role: LiquidGlassRole = LiquidGlassRole.Surface,
    containerColor: Color? = null,
    preset: LiquidGlassPreset? = null,
    performance: LiquidGlassPerformanceState = LocalLiquidGlassPerformance.current,
    layerBlock: (GraphicsLayerScope.() -> Unit)? = null,
    exportedBackdrop: LayerBackdrop? = null,
    backdropPolicy: LiquidGlassBackdropPolicy = LiquidGlassBackdropPolicy.SceneFirst,
    interactive: Boolean = layerBlock != null,
    legibility: LiquidGlassLegibility = LocalLiquidGlassLegibility.current,
    appearance: LiquidGlassAppearance = LiquidGlassAppearance.Default,
    extraEffects: (BackdropEffectScope.() -> Unit)? = null,
    onDrawBehind: (DrawScope.() -> Unit)? = null,
    onDrawFront: (DrawScope.() -> Unit)? = null,
): Modifier {
    val colorScheme = MaterialTheme.colorScheme
    val containerMode = LocalLiquidGlassContainerMode.current
    val surface = colorScheme.surface
    val onSurface = colorScheme.onSurface
    val primary = colorScheme.primary

    // A shared container already paid for backdrop sampling. Descendants retain their exact
    // shape, semantic tint and press deformation in a single fast ModifierNodeElement without
    // multiplying blur/refraction passes, unless independent optics or backdrop export is requested.
    if (
        containerMode == LiquidGlassContainerMode.Shared &&
            backdropPolicy == LiquidGlassBackdropPolicy.SceneFirst &&
            exportedBackdrop == null &&
            extraEffects == null &&
            appearance.opticalBudget != LiquidGlassOpticalBudget.Unrestricted &&
            !appearance.hasOpticalSamplingOverrides
    ) {
        val isLightSurface = surface.luminance() > 0.5f
        val isEssentialSharedControl =
            (performance.opticalQualityTier ?: performance.qualityTier) ==
                LiquidGlassQualityTier.MINIMAL &&
                role == LiquidGlassRole.Control
        val isNestedCardSurface = isCardSurface && containerColor == null
        val groupedSurfaceColor =
            when {
                isEssentialSharedControl ->
                    resolveEssentialChromeSurfaceColor(
                        containerColor = containerColor,
                        role = role,
                        isLightSurface = isLightSurface,
                        surface = surface,
                        onSurface = onSurface,
                        primary = primary,
                        sharedControl = true,
                    )
                isNestedCardSurface ->
                    if (isLightSurface) {
                        Color.White.copy(alpha = 0.28f)
                    } else {
                        onSurface.copy(alpha = 0.075f)
                    }
                else -> containerColor ?: Color.Transparent
            }
        val rimWidth: Dp
        val rimTopColor: Color
        val rimBottomColor: Color
        when {
            isEssentialSharedControl && groupedSurfaceColor.alpha > 0f -> {
                val rimTint = blend(Color.White, primary, 0.22f)
                rimWidth = 1.dp
                rimTopColor = rimTint.copy(alpha = if (isLightSurface) 0.65f else 0.20f)
                rimBottomColor = rimTint.copy(alpha = if (isLightSurface) 0.22f else 0.08f)
            }
            isNestedCardSurface -> {
                rimWidth = 0.75.dp
                rimTopColor =
                    if (isLightSurface) Color.White.copy(alpha = 0.85f)
                    else onSurface.copy(alpha = 0.16f)
                rimBottomColor = onSurface.copy(alpha = if (isLightSurface) 0.08f else 0.06f)
            }
            else -> {
                rimWidth = 0.dp
                rimTopColor = Color.Transparent
                rimBottomColor = Color.Transparent
            }
        }
        return this.then(if (layerBlock != null) Modifier.graphicsLayer(layerBlock) else Modifier)
            .clip(shape)
            .then(
                LiquidGlassFastDrawElement(
                    shape = shape,
                    surfaceColor = groupedSurfaceColor,
                    ambientMonetTint = Color.Transparent,
                    rimWidth = rimWidth,
                    rimTopColor = rimTopColor,
                    rimBottomColor = rimBottomColor,
                    onDrawBehind = onDrawBehind,
                    onDrawFront = onDrawFront,
                )
            )
    }

    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop, policy = backdropPolicy)
    val runtimeShaderSupported = isRuntimeShaderSupported()

    // Consolidate all per-element optical resolution and draw lambdas into ONE Slot Table entry
    // so dense lists of LiquidCards and controls stay lightweight during recomposition.
    val cache = remember { LiquidGlassModifierCache() }
    cache.update(
        shape = shape,
        role = role,
        isCardSurface = isCardSurface,
        containerColor = containerColor,
        preset = preset,
        performance = performance,
        interactive = interactive,
        legibility = legibility,
        appearance = appearance,
        surface = surface,
        onSurface = onSurface,
        primary = primary,
        runtimeShaderSupported = runtimeShaderSupported,
        extraEffects = extraEffects,
    )

    val optics = cache.optics
    if (
        optics.isEssentialChrome &&
            !optics.useRefraction &&
            !optics.useBlur &&
            exportedBackdrop == null &&
            extraEffects == null &&
            onDrawBehind == null &&
            onDrawFront == null
    ) {
        return this.then(if (layerBlock != null) Modifier.graphicsLayer(layerBlock) else Modifier)
            .clip(shape)
            .then(
                LiquidGlassFastDrawElement(
                    shape = shape,
                    surfaceColor = cache.surfaceColor,
                    ambientMonetTint = cache.ambientMonetTint,
                    rimWidth = cache.essentialRimWidth,
                    rimTopColor = cache.essentialRimTopColor,
                    rimBottomColor = cache.essentialRimBottomColor,
                    onDrawBehind = null,
                    onDrawFront = null,
                )
            )
    }

    val base =
        if (cache.essentialRimBrush != null) {
            this.border(width = cache.essentialRimWidth, brush = cache.essentialRimBrush!!, shape = shape)
        } else {
            this
        }
    return base.drawBackdrop(
        backdrop = effectiveBackdrop,
        shape = cache.shapeBlock,
        effects = cache.effects,
        highlight = cache.highlightBlock,
        shadow = cache.shadowBlock,
        innerShadow = cache.innerShadowBlock,
        layerBlock = layerBlock,
        exportedBackdrop = exportedBackdrop,
        resolutionScale = optics.resolutionScale,
        onDrawBehind = onDrawBehind,
        onDrawSurface = cache.drawSurface,
        onDrawFront = onDrawFront,
    )
}

@Stable
private class LiquidGlassModifierCache {
    private var initialized = false
    private var cachedShape: Shape? = null
    private var cachedRole: LiquidGlassRole? = null
    private var cachedIsCardSurface = false
    private var cachedContainerColor: Color? = null
    private var cachedPreset: LiquidGlassPreset? = null
    private var cachedPerformance: LiquidGlassPerformanceState? = null
    private var cachedInteractive = false
    private var cachedLegibility: LiquidGlassLegibility? = null
    private var cachedAppearance: LiquidGlassAppearance? = null
    private var cachedSurface = Color.Unspecified
    private var cachedOnSurface = Color.Unspecified
    private var cachedPrimary = Color.Unspecified
    private var cachedRuntimeShaderSupported = false
    private var cachedExtraEffects: (BackdropEffectScope.() -> Unit)? = null

    lateinit var optics: ResolvedLiquidGlassOptics
        private set
    var surfaceColor: Color = Color.Transparent
        private set
    var ambientMonetTint: Color = Color.Transparent
        private set
    var essentialRimWidth: Dp = 0.dp
        private set
    var essentialRimTopColor: Color = Color.Transparent
        private set
    var essentialRimBottomColor: Color = Color.Transparent
        private set
    var essentialRimBrush: Brush? = null
        private set

    lateinit var shapeBlock: () -> Shape
        private set
    lateinit var drawSurface: DrawScope.() -> Unit
        private set
    lateinit var effects: BackdropEffectScope.() -> Unit
        private set
    var highlightBlock: (() -> Highlight?)? = null
        private set
    var shadowBlock: (() -> Shadow?)? = null
        private set
    var innerShadowBlock: (() -> InnerShadow?)? = null
        private set

    fun update(
        shape: Shape,
        role: LiquidGlassRole,
        isCardSurface: Boolean,
        containerColor: Color?,
        preset: LiquidGlassPreset?,
        performance: LiquidGlassPerformanceState,
        interactive: Boolean,
        legibility: LiquidGlassLegibility,
        appearance: LiquidGlassAppearance,
        surface: Color,
        onSurface: Color,
        primary: Color,
        runtimeShaderSupported: Boolean,
        extraEffects: (BackdropEffectScope.() -> Unit)?,
    ) {
        if (
            initialized &&
                cachedShape == shape &&
                cachedRole == role &&
                cachedIsCardSurface == isCardSurface &&
                cachedContainerColor == containerColor &&
                cachedPreset == preset &&
                cachedPerformance == performance &&
                cachedInteractive == interactive &&
                cachedLegibility == legibility &&
                cachedAppearance == appearance &&
                cachedSurface == surface &&
                cachedOnSurface == onSurface &&
                cachedPrimary == primary &&
                cachedRuntimeShaderSupported == runtimeShaderSupported &&
                cachedExtraEffects == extraEffects
        ) {
            return
        }

        val shapeChanged = !initialized || cachedShape != shape
        val isLightSurface = surface.luminance() > 0.5f
        val liquidStrength = performance.liquidIntensity.coerceIn(0f, 1f)
        val legibilitySpec =
            LiquidGlassLegibilityPolicy.resolve(
                legibility = legibility,
                role = role,
                isLightSurface = isLightSurface,
                surfaceColor = surface,
                primaryColor = primary,
                liquidStrength = liquidStrength,
            )
        val useAdaptiveLegibilityShader = legibilitySpec.useShader && runtimeShaderSupported
        val useAdaptiveLegibilityFallback = legibilitySpec.useShader && !useAdaptiveLegibilityShader

        val nextOptics =
            resolveLiquidGlassOptics(
                role = role,
                isCardSurface = isCardSurface,
                isLightSurface = isLightSurface,
                interactive = interactive,
                preset = preset,
                performance = performance,
                appearance = appearance,
                legibilitySpec = legibilitySpec,
                useAdaptiveLegibilityFallback = useAdaptiveLegibilityFallback,
            )
        val isEssentialChrome = nextOptics.isEssentialChrome
        val applyAdaptiveLegibilityShader = useAdaptiveLegibilityShader && !isEssentialChrome

        val nextAmbientTint =
            if (nextOptics.ambientTintAlpha <= 0f) {
                Color.Transparent
            } else {
                primary.copy(alpha = nextOptics.ambientTintAlpha)
            }
        val nextSurfaceColor =
            if (isEssentialChrome) {
                resolveEssentialChromeSurfaceColor(
                    containerColor = containerColor,
                    role = role,
                    isLightSurface = isLightSurface,
                    surface = surface,
                    onSurface = onSurface,
                    primary = primary,
                )
            } else {
                val baseSurface =
                    containerColor
                        ?: LiquidGlassStyleManager.surfaceColor(role, isLightSurface, surface)
                val minAlpha =
                    when {
                        containerColor != null -> 0f
                        applyAdaptiveLegibilityShader -> legibilitySpec.shaderMinSurfaceAlpha
                        useAdaptiveLegibilityFallback -> legibilitySpec.fallbackMinSurfaceAlpha
                        else -> 0f
                    }
                if (minAlpha > baseSurface.alpha) baseSurface.copy(alpha = minAlpha) else baseSurface
            }

        if (
            isEssentialChrome &&
                nextSurfaceColor.alpha > 0f &&
                role != LiquidGlassRole.TopBar &&
                role != LiquidGlassRole.Menu
        ) {
            val rimTint = blend(Color.White, primary, 0.22f)
            val top = rimTint.copy(alpha = if (isLightSurface) 0.40f else 0.22f)
            val bottom = rimTint.copy(alpha = if (isLightSurface) 0.14f else 0.08f)
            essentialRimWidth = 1.dp
            essentialRimTopColor = top
            essentialRimBottomColor = bottom
            essentialRimBrush = Brush.verticalGradient(listOf(top, bottom))
        } else {
            essentialRimWidth = 0.dp
            essentialRimTopColor = Color.Transparent
            essentialRimBottomColor = Color.Transparent
            essentialRimBrush = null
        }

        if (shapeChanged) {
            shapeBlock = { shape }
        }
        if (!initialized || surfaceColor != nextSurfaceColor || ambientMonetTint != nextAmbientTint) {
            val resolvedSurface = nextSurfaceColor
            val resolvedAmbient = nextAmbientTint
            drawSurface = {
                if (resolvedSurface.alpha > 0f) drawRect(resolvedSurface)
                if (resolvedAmbient.alpha > 0f) drawRect(resolvedAmbient)
            }
        }
        if (
            !initialized ||
                optics != nextOptics ||
                cachedRole != role ||
                cachedExtraEffects != extraEffects ||
                cachedLegibility != legibility ||
                cachedRuntimeShaderSupported != runtimeShaderSupported ||
                cachedSurface != surface ||
                cachedPrimary != primary
        ) {
            effects = {
                val compactReference = 48.dp.toPx()
                val largeReference = 240.dp.toPx()
                val sizeProgress =
                    if (size.isSpecified) {
                        ((size.minDimension - compactReference) /
                                (largeReference - compactReference))
                            .coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                val opticalThickness =
                    when (role) {
                        LiquidGlassRole.Control,
                        LiquidGlassRole.Navigation -> 0.84f + 0.16f * sizeProgress
                        LiquidGlassRole.TopBar -> 0.92f + 0.16f * sizeProgress
                        LiquidGlassRole.Surface,
                        LiquidGlassRole.Menu,
                        LiquidGlassRole.Dialog,
                        LiquidGlassRole.Sheet -> 0.96f + 0.22f * sizeProgress
                    }

                colorControls(
                    brightness = nextOptics.brightness,
                    contrast = nextOptics.contrast,
                    saturation = nextOptics.saturation,
                )
                if (nextOptics.useBlur) {
                    val blurPx =
                        if (nextOptics.blurUsesExplicitValue) {
                            nextOptics.blurRadius.toPx()
                        } else {
                            nextOptics.blurRadius.toPx() * opticalThickness * legibilitySpec.blurMultiplier
                        }
                    blur(blurPx, edgeTreatment = nextOptics.blurEdgeTreatment)
                }
                if (applyAdaptiveLegibilityShader) {
                    adaptiveLegibility(
                        darkSurface = legibilitySpec.darkSurface,
                        threshold = legibilitySpec.threshold,
                        targetLuma = legibilitySpec.targetLuma,
                        strength = legibilitySpec.strength,
                        tintColor = legibilitySpec.tintColor,
                    )
                }
                if (nextOptics.useRefraction && size.isSpecified && size.minDimension > 0f) {
                    val refractionHeightPx =
                        if (nextOptics.refractionHeightUsesExplicitValue) {
                            nextOptics.refractionHeight.toPx()
                        } else {
                            nextOptics.refractionHeight.toPx() * opticalThickness
                        }
                    val refractionAmountPx =
                        if (nextOptics.refractionAmountUsesExplicitValue) {
                            nextOptics.refractionAmount.toPx()
                        } else {
                            nextOptics.refractionAmount.toPx() * opticalThickness
                        }
                    lens(
                        refractionHeight = refractionHeightPx,
                        refractionAmount = refractionAmountPx,
                        depthEffect = nextOptics.depthEffect,
                        chromaticAberration = nextOptics.chromaticAberration,
                    )
                }
                extraEffects?.invoke(this)
            }
        }
        if (!initialized || optics.highlight != nextOptics.highlight) {
            highlightBlock = nextOptics.highlight?.let { value -> { value } }
        }
        if (!initialized || optics.shadow != nextOptics.shadow) {
            shadowBlock = nextOptics.shadow?.let { value -> { value } }
        }
        if (!initialized || optics.innerShadow != nextOptics.innerShadow) {
            innerShadowBlock = nextOptics.innerShadow?.let { value -> { value } }
        }

        optics = nextOptics
        surfaceColor = nextSurfaceColor
        ambientMonetTint = nextAmbientTint
        cachedShape = shape
        cachedRole = role
        cachedIsCardSurface = isCardSurface
        cachedContainerColor = containerColor
        cachedPreset = preset
        cachedPerformance = performance
        cachedInteractive = interactive
        cachedLegibility = legibility
        cachedAppearance = appearance
        cachedSurface = surface
        cachedOnSurface = onSurface
        cachedPrimary = primary
        cachedRuntimeShaderSupported = runtimeShaderSupported
        cachedExtraEffects = extraEffects
        initialized = true
    }
}

/**
 * Pure DrawModifierNode for shared-container descendants and Essential chrome surfaces.
 *
 * Kept strictly separate from LayoutModifierNode/placeWithLayer so [invalidateDraw] always
 * invalidates the enclosing clip layer on every frame of color animations (e.g. LiquidChip).
 */
private data class LiquidGlassFastDrawElement(
    val shape: Shape,
    val surfaceColor: Color,
    val ambientMonetTint: Color,
    val rimWidth: Dp,
    val rimTopColor: Color,
    val rimBottomColor: Color,
    val onDrawBehind: (DrawScope.() -> Unit)?,
    val onDrawFront: (DrawScope.() -> Unit)?,
) : ModifierNodeElement<LiquidGlassFastDrawNode>() {

    override fun create(): LiquidGlassFastDrawNode =
        LiquidGlassFastDrawNode(
            shape = shape,
            surfaceColor = surfaceColor,
            ambientMonetTint = ambientMonetTint,
            rimWidth = rimWidth,
            rimTopColor = rimTopColor,
            rimBottomColor = rimBottomColor,
            onDrawBehind = onDrawBehind,
            onDrawFront = onDrawFront,
        )

    override fun update(node: LiquidGlassFastDrawNode) {
        node.shape = shape
        node.surfaceColor = surfaceColor
        node.ambientMonetTint = ambientMonetTint
        node.updateRim(rimWidth, rimTopColor, rimBottomColor)
        node.onDrawBehind = onDrawBehind
        node.onDrawFront = onDrawFront
        node.invalidateDraw()
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "liquidGlassFastDraw"
        properties["shape"] = shape
        properties["surfaceColor"] = surfaceColor
        properties["rimWidth"] = rimWidth
    }
}

private class LiquidGlassFastDrawNode(
    var shape: Shape,
    var surfaceColor: Color,
    var ambientMonetTint: Color,
    var rimWidth: Dp,
    var rimTopColor: Color,
    var rimBottomColor: Color,
    var onDrawBehind: (DrawScope.() -> Unit)?,
    var onDrawFront: (DrawScope.() -> Unit)?,
) : DrawModifierNode, Modifier.Node() {

    private var rimBrush: Brush? = buildRimBrush(rimWidth, rimTopColor, rimBottomColor)
    private var cachedOutlineShape: Shape? = null
    private var cachedOutlineSize: Size = Size.Unspecified
    private var cachedOutlineDirection: LayoutDirection? = null
    private var cachedOutlineDensity: Float = Float.NaN
    private var cachedOutline: Outline? = null

    fun updateRim(width: Dp, top: Color, bottom: Color) {
        if (rimWidth != width || rimTopColor != top || rimBottomColor != bottom) {
            rimWidth = width
            rimTopColor = top
            rimBottomColor = bottom
            rimBrush = buildRimBrush(width, top, bottom)
        }
    }

    override fun ContentDrawScope.draw() {
        onDrawBehind?.invoke(this)
        if (surfaceColor.alpha > 0f) drawRect(surfaceColor)
        if (ambientMonetTint.alpha > 0f) drawRect(ambientMonetTint)
        drawContent()
        val brush = rimBrush
        val widthPx = rimWidth.toPx()
        if (brush != null && widthPx > 0f && size.width > 0f && size.height > 0f) {
            val currentShape = shape
            val outline =
                if (
                    cachedOutline != null &&
                        cachedOutlineShape == currentShape &&
                        cachedOutlineSize == size &&
                        cachedOutlineDirection == layoutDirection &&
                        cachedOutlineDensity == density
                ) {
                    cachedOutline!!
                } else {
                    currentShape.createOutline(size, layoutDirection, this).also {
                        cachedOutlineShape = currentShape
                        cachedOutlineSize = size
                        cachedOutlineDirection = layoutDirection
                        cachedOutlineDensity = density
                        cachedOutline = it
                    }
                }
            drawOutline(outline = outline, brush = brush, style = Stroke(width = widthPx * 2f))
        }
        onDrawFront?.invoke(this)
    }

    override fun onDetach() {
        cachedOutline = null
        cachedOutlineShape = null
        cachedOutlineSize = Size.Unspecified
        cachedOutlineDirection = null
        cachedOutlineDensity = Float.NaN
    }

    private companion object {
        fun buildRimBrush(width: Dp, top: Color, bottom: Color): Brush? =
            if (width > 0.dp && (top.alpha > 0f || bottom.alpha > 0f)) {
                Brush.verticalGradient(listOf(top, bottom))
            } else {
                null
            }
    }
}

/**
 * Base surface color matching a [LiquidCard] over [LiquidBackground] so every Essential (`MINIMAL`)
 * component shares the exact same light/dark Monet glass tone as cards.
 */
internal fun essentialCardBaseColor(
    isLightSurface: Boolean,
    surface: Color,
    primary: Color,
): Color =
    if (isLightSurface) {
        blend(surface, Color.White, 0.72f)
    } else {
        blend(Color(0xFF303238), primary, 0.22f)
    }

/**
 * Higher-opacity card-matched surface for floating chrome, controls, menus and modals in the
 * Essential (`MINIMAL`) tier so underlying content does not bleed through without blur.
 * Cards (`LiquidGlassRole.Surface`) stay on the standard translucent pipeline.
 */
internal fun resolveEssentialChromeSurfaceColor(
    containerColor: Color?,
    role: LiquidGlassRole,
    isLightSurface: Boolean,
    surface: Color,
    onSurface: Color,
    primary: Color,
    sharedControl: Boolean = false,
): Color {
    if (containerColor != null && containerColor.alpha == 0f) return Color.Transparent

    val base = essentialCardBaseColor(isLightSurface, surface, primary)

    val targetAlpha =
        when (role) {
            LiquidGlassRole.Dialog,
            LiquidGlassRole.Sheet,
            LiquidGlassRole.Menu -> if (isLightSurface) 0.80f else 0.82f
            LiquidGlassRole.TopBar,
            LiquidGlassRole.Navigation -> if (isLightSurface) 0.74f else 0.76f
            LiquidGlassRole.Control ->
                if (sharedControl) {
                    if (isLightSurface) 0.56f else 0.60f
                } else {
                    if (isLightSurface) 0.66f else 0.68f
                }
            LiquidGlassRole.Surface -> return containerColor ?: Color.Transparent
        }

    if (containerColor == null) {
        if (sharedControl) {
            val lift = onSurface.copy(alpha = if (isLightSurface) 0.045f else 0.065f)
            return lift.compositeOver(base).copy(alpha = targetAlpha)
        }
        return base.copy(alpha = targetAlpha)
    }
    if (containerColor.alpha >= targetAlpha) return containerColor
    return containerColor.compositeOver(base).copy(alpha = targetAlpha)
}
