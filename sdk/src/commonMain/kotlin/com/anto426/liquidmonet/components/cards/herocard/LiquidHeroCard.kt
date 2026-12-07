package com.anto426.liquidmonet.components.cards.herocard

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.anto426.liquidmonet.components.cards.card.LiquidCard
import com.anto426.liquidmonet.components.cards.card.LiquidCardDefaults
import com.anto426.liquidmonet.components.cards.card.LiquidCardSize
import com.anto426.liquidmonet.glass.LiquidGlass
import com.anto426.liquidmonet.glass.LiquidGlassBackdropPolicy
import com.anto426.liquidmonet.glass.runtime.LocalLiquidGlassPerformance
import com.anto426.liquidmonet.glass.runtime.animateFunctionalContent
import com.anto426.liquidmonet.motion.LiquidMotion
import com.anto426.liquidmonet.motion.animateLiquidColorAsState
import com.anto426.liquidmonet.motion.animateLiquidFloatAsState
import com.anto426.liquidmonet.theme.LiquidGlassDefaults
import com.anto426.liquidmonet.theme.LocalLiquidGlassColors
import com.anto426.liquidmonet.theme.LocalLiquidThemeRevealActive
import com.anto426.liquidmonet.theme.monet.blend
import com.anto426.liquidmonet.theme.monet.readableLightAccent
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.RuntimeShader
import com.kyant.backdrop.asComposeShader
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.isRuntimeShaderSupported
import com.kyant.shapes.Capsule
import com.kyant.shapes.RoundedRectangle
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Harmonized pigment palette for [LiquidHeroCard] fluid AGSL/SkSL backdrops.
 *
 * Adapts automatically to both dark and light themes:
 * - Dark ([isDark] = true): deep jewel-tone pigments clamped for crisp white typography.
 * - Light ([isDark] = false): luminous pearlescent pastel pigments lifted for crisp dark ink.
 */
@Immutable
data class LiquidHeroCardPalette(
    val cool: Color,
    val violet: Color,
    val warm: Color,
    val glow: Color,
    val accent: Color = warm.heroStrongAccent(),
    val isDark: Boolean = true,
)

/** Ambient hero palette exposed to descendants of [LiquidHeroCard]. */
val LocalLiquidHeroCardPalette = compositionLocalOf<LiquidHeroCardPalette?> { null }

/** How user interaction triggers a 3D Y-axis flip when `backContent` is provided. */
enum class LiquidHeroFlipTrigger {
    /** Single tap toggles the flip state. */
    Click,

    /** Long press toggles the flip state; tapping while flipped returns to the front face. */
    LongPress,

    /** Flip state is controlled strictly by external state. */
    Manual,
}

/**
 * Generates an adaptive [LiquidHeroCardPalette] from any [seed] color for dark or light mode.
 */
fun generateLiquidHeroCardPalette(
    seed: Color,
    isDark: Boolean = true,
): LiquidHeroCardPalette {
    val (h, s, v) = seed.toHeroHsv()
    val isMonochrome = s < 0.08f

    if (!isDark) {
        val pastelSat = if (isMonochrome) (s * 0.75f) else s.coerceIn(0.42f, 0.78f)
        val cool =
            heroHsvToColor(
                hue = h,
                saturation = pastelSat,
                value = 0.92f,
            ).ensureMinLuminance(0.46f).limitLuminance(0.64f)

        val violet =
            heroHsvToColor(
                hue = (h + 14f) % 360f,
                saturation = (pastelSat * 0.90f).coerceIn(0f, 0.72f),
                value = 0.95f,
            ).ensureMinLuminance(0.54f).limitLuminance(0.70f)

        val warm =
            heroHsvToColor(
                hue = ((h - 14f) % 360f + 360f) % 360f,
                saturation = (pastelSat * 1.04f).coerceIn(0f, 0.80f),
                value = 0.90f,
            ).ensureMinLuminance(0.42f).limitLuminance(0.58f)

        val glow =
            heroHsvToColor(
                hue = (h + 4f) % 360f,
                saturation = (pastelSat * 0.48f).coerceIn(0f, 0.40f),
                value = 1.0f,
            ).ensureMinLuminance(0.78f)

        val accent = readableLightAccent(seed, Color(0xFFD5DCEB))
        return LiquidHeroCardPalette(
            cool = cool,
            violet = violet,
            warm = warm,
            glow = glow,
            accent = accent,
            isDark = false,
        )
    }

    val baseSat = if (isMonochrome) s else s.coerceIn(0.46f, 0.90f)
    val baseVal = v.coerceIn(if (isMonochrome) 0.30f else 0.55f, 0.95f)

    val cool =
        heroHsvToColor(
            hue = h,
            saturation = baseSat,
            value = baseVal,
        ).limitLuminance(0.14f)

    val violet =
        heroHsvToColor(
            hue = (h + 12f) % 360f,
            saturation = (baseSat * 1.08f).coerceIn(0f, 0.95f),
            value = baseVal * 0.90f,
        ).limitLuminance(0.10f)

    val warm =
        heroHsvToColor(
            hue = ((h - 12f) % 360f + 360f) % 360f,
            saturation = if (isMonochrome) baseSat else (baseSat * 0.88f).coerceIn(0.35f, 0.85f),
            value = baseVal * 1.08f,
        ).limitLuminance(0.17f)

    val glow =
        heroHsvToColor(
            hue = (h + 3f) % 360f,
            saturation = if (isMonochrome) baseSat else (baseSat * 0.45f).coerceIn(0.18f, 0.50f),
            value = 1.0f,
        ).limitLuminance(0.22f)

    return LiquidHeroCardPalette(
        cool = cool,
        violet = violet,
        warm = warm,
        glow = glow,
        accent = seed.heroStrongAccent(),
        isDark = true,
    )
}

/**
 * Remembers an adaptive [LiquidHeroCardPalette] derived from [seed] and the active theme polarity
 * (or an ambient [LocalLiquidHeroCardPalette]).
 */
@Composable
fun rememberLiquidHeroCardPalette(
    seed: Color = MaterialTheme.colorScheme.primary,
    isDark: Boolean = MaterialTheme.colorScheme.surface.luminance() < 0.5f,
): LiquidHeroCardPalette {
    val local = LocalLiquidHeroCardPalette.current
    if (local != null && local.isDark == isDark) return local
    return remember(seed, isDark) { generateLiquidHeroCardPalette(seed = seed, isDark = isDark) }
}

/**
 * Procedural AGSL/SkSL fluid backdrop supporting all 6 [LiquidHeroShaderStyle] designs, custom
 * AGSL/SkSL source, live draw-phase time animation, and geometric Canvas fallbacks.
 */
@Composable
fun LiquidHeroFluidBackground(
    modifier: Modifier = Modifier,
    alpha: Float = 1f,
    palette: LiquidHeroCardPalette = rememberLiquidHeroCardPalette(),
    config: LiquidHeroShaderConfig = LiquidHeroShaderConfig(),
) {
    val safeConfig = remember(config) { config.normalized() }
    val scheme = MaterialTheme.colorScheme
    val performance = LocalLiquidGlassPerformance.current
    val revealActive = LocalLiquidThemeRevealActive.current
    val isLight = !palette.isDark
    val targetBaseColor =
        if (isLight) {
            blend(Color(0xFFF4F6FB), palette.violet, 0.22f)
        } else if (scheme.surfaceContainerLowest.luminance() <= scheme.inverseSurface.luminance()) {
            scheme.surfaceContainerLowest
        } else {
            scheme.inverseSurface
        }

    val morphSpecFloat =
        remember(performance, revealActive) {
            if (revealActive) androidx.compose.animation.core.snap<Float>()
            else LiquidMotion.tween(performance, 380, LiquidMotion.Emphasized)
        }
    val morphSpecColor =
        remember(performance, revealActive) {
            if (revealActive) androidx.compose.animation.core.snap<Color>()
            else LiquidMotion.tween(performance, 380, LiquidMotion.Emphasized)
        }
    val lightFactorState =
        animateLiquidFloatAsState(
            targetValue = if (isLight) 1f else 0f,
            animationSpec = morphSpecFloat,
            label = "heroLightFactor",
        )
    val coolState = animateLiquidColorAsState(palette.cool, morphSpecColor, "heroCool")
    val violetState = animateLiquidColorAsState(palette.violet, morphSpecColor, "heroViolet")
    val warmState = animateLiquidColorAsState(palette.warm, morphSpecColor, "heroWarm")
    val glowState = animateLiquidColorAsState(palette.glow, morphSpecColor, "heroGlow")
    val baseState = animateLiquidColorAsState(targetBaseColor, morphSpecColor, "heroBase")

    val shouldAnimate = safeConfig.animated && performance.animateFunctionalContent && safeConfig.speed > 0f
    val shaderTimeState = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(shouldAnimate, safeConfig.speed) {
        if (!shouldAnimate) return@LaunchedEffect
        var lastFrameNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastFrameNanos != 0L) {
                    val dtSeconds = ((frameNanos - lastFrameNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    shaderTimeState.floatValue = (shaderTimeState.floatValue + dtSeconds * safeConfig.speed) % 628.3185f
                }
                lastFrameNanos = frameNanos
            }
        }
    }

    val runtimeShaderSupported = isRuntimeShaderSupported()
    val shaderSource = remember(safeConfig.style, safeConfig.customShaderSource) {
        resolveLiquidHeroShaderSource(safeConfig)
    }
    val shader =
        remember(runtimeShaderSupported, shaderSource) {
            if (runtimeShaderSupported) {
                runCatching { RuntimeShader(shaderSource) }.getOrNull()
                    ?: runCatching { RuntimeShader(LiquidHeroCardShader) }.getOrNull()
            } else {
                null
            }
        }

    val angleRad = (safeConfig.angleDegrees * PI / 180.0).toFloat()

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .graphicsLayer { this.alpha = alpha }
                .drawWithCache {
                    val width = size.width
                    val height = size.height
                    if (shader != null) {
                        onDrawBehind {
                            val lightFactor = lightFactorState.value.coerceIn(0f, 1f)
                            val timeSec = shaderTimeState.floatValue
                            val brush =
                                runCatching {
                                    shader.trySetFloatUniform("resolution", width, height)
                                    shader.trySetFloatUniform("time", timeSec)
                                    shader.trySetFloatUniform("isLight", lightFactor)
                                    shader.trySetFloatUniform("intensity", safeConfig.intensity)
                                    shader.trySetFloatUniform("scale", safeConfig.scale)
                                    shader.trySetFloatUniform("glowStrength", safeConfig.glowStrength)
                                    shader.trySetFloatUniform("angleRad", angleRad)
                                    shader.trySetFloatUniform(
                                        "focalPoint",
                                        safeConfig.focalPoint.x,
                                        safeConfig.focalPoint.y,
                                    )
                                    shader.trySetColorUniform("primaryColor", coolState.value)
                                    shader.trySetColorUniform("secondaryColor", violetState.value)
                                    shader.trySetColorUniform("tertiaryColor", warmState.value)
                                    shader.trySetColorUniform("glowColor", glowState.value)
                                    shader.trySetColorUniform("baseColor", baseState.value)
                                    ShaderBrush(shader.asComposeShader())
                                }.getOrNull()
                            if (brush != null) {
                                drawRect(brush = brush)
                            }
                        }
                    } else {
                        val lightFactor = lightFactorState.value.coerceIn(0f, 1f)
                        val cool = coolState.value
                        val violet = violetState.value
                        val warm = warmState.value
                        val glow = glowState.value
                        val baseColor = baseState.value
                        val baseMix = 0.42f + (0.62f - 0.42f) * lightFactor
                        val topMix = 0.28f + (0.34f - 0.28f) * lightFactor
                        val baseFill = lerp(baseColor, violet, baseMix)
                        val upperTop = lerp(baseColor, violet, topMix)
                        val upperMid = lerp(baseColor, cool, 0.72f)
                        val darkUpperEdge = lerp(lerp(cool, glow, 0.72f), Color.White, 0.14f)
                        val lightUpperEdge = lerp(lerp(cool, glow, 0.45f), Color.White, 0.24f)
                        val upperEdge = lerp(darkUpperEdge, lightUpperEdge, lightFactor)
                        val upperDiag =
                            Path().apply {
                                moveTo(0f, 0f)
                                lineTo(size.width, 0f)
                                lineTo(size.width, size.height * 0.90f)
                                lineTo(0f, size.height * 0.56f)
                                close()
                            }
                        val upperBrush =
                            Brush.verticalGradient(
                                colors = listOf(upperTop, upperMid, upperEdge),
                                startY = 0f,
                                endY = size.height * 0.90f,
                            )
                        val domeCenter =
                            Offset(
                                size.width * safeConfig.focalPoint.x,
                                size.height * (0.85f + safeConfig.focalPoint.y * 0.2f),
                            )
                        val domeRadius = size.minDimension * (0.50f / safeConfig.scale)
                        val domeCoreMix = 0.84f + (0.86f - 0.84f) * lightFactor
                        val domeRimMix = 0.16f + (0.26f - 0.16f) * lightFactor
                        val domeBrush =
                            Brush.radialGradient(
                                colors =
                                    listOf(
                                        lerp(baseColor, warm, domeCoreMix),
                                        lerp(glow, Color.White, domeRimMix),
                                    ),
                                center = domeCenter,
                                radius = domeRadius.coerceAtLeast(1f),
                            )
                        onDrawBehind {
                            drawRect(color = baseFill)
                            drawPath(path = upperDiag, brush = upperBrush)
                            drawCircle(brush = domeBrush, radius = domeRadius, center = domeCenter)
                        }
                    }
                },
    )
}

private fun RuntimeShader.trySetFloatUniform(name: String, v1: Float) {
    try { setFloatUniform(name, v1) } catch (_: Throwable) {}
}

private fun RuntimeShader.trySetFloatUniform(name: String, v1: Float, v2: Float) {
    try { setFloatUniform(name, v1, v2) } catch (_: Throwable) {}
}

private fun RuntimeShader.trySetColorUniform(name: String, color: Color) {
    try { setColorUniform(name, color) } catch (_: Throwable) {}
}

/** Positioned optical glass lens refracting [artworkBackdrop] inside [LiquidHeroCard]. */
@Composable
fun BoxScope.LiquidHeroGlassLens(
    artworkBackdrop: Backdrop,
    modifier: Modifier = Modifier,
    lensSize: Dp = Dp.Unspecified,
    fallbackCardHeight: Dp = 200.dp,
    isDark: Boolean = true,
    config: LiquidHeroLensConfig = LiquidHeroLensConfig(size = lensSize),
) {
    val safeLens = remember(config) { config.normalized() }
    if (safeLens.style == LiquidHeroLensStyle.None) return

    val density = LocalDensity.current
    var hostSize by remember { mutableStateOf(IntSize.Zero) }
    val shortestSide =
        if (hostSize.width > 0 && hostSize.height > 0) {
            with(density) { minOf(hostSize.width, hostSize.height).toDp() }.coerceAtLeast(80.dp)
        } else {
            fallbackCardHeight.coerceAtLeast(80.dp)
        }
    val effectiveSize =
        if (safeLens.size == Dp.Unspecified) {
            (shortestSide * 1.02f).coerceIn(84.dp, 260.dp)
        } else {
            safeLens.size
        }
    val opticalScale = (effectiveSize.value / 240f).coerceIn(0.42f, 1.15f)
    val scaledBlur = (safeLens.blurRadius.value * opticalScale).dp
    val scaledRefractionH = (safeLens.refractionHeight.value * opticalScale).dp
    val scaledRefractionA = (safeLens.refractionAmount.value * opticalScale).dp

    Box(modifier = Modifier.matchParentSize().onSizeChanged { hostSize = it }) {
        when (safeLens.style) {
            LiquidHeroLensStyle.None -> Unit
            LiquidHeroLensStyle.Orb -> {
                LiquidHeroPureGlassLens(
                    artworkBackdrop = artworkBackdrop,
                    isDark = isDark,
                    shape = CircleShape,
                    blurRadius = scaledBlur,
                    refractionHeight = scaledRefractionH,
                    refractionAmount = scaledRefractionA,
                    sheenAlpha = safeLens.sheenAlpha,
                    modifier =
                        modifier
                            .size(effectiveSize)
                            .align(safeLens.alignment)
                            .offset(
                                x = effectiveSize * safeLens.offsetXFraction,
                                y = effectiveSize * safeLens.offsetYFraction,
                            ),
                )
            }
            LiquidHeroLensStyle.DualOrb -> {
                val primaryOrb = effectiveSize * 0.86f
                val accentOrb = (effectiveSize * 0.36f).coerceIn(48.dp, 116.dp)
                LiquidHeroPureGlassLens(
                    artworkBackdrop = artworkBackdrop,
                    isDark = isDark,
                    shape = CircleShape,
                    blurRadius = scaledBlur,
                    refractionHeight = scaledRefractionH,
                    refractionAmount = scaledRefractionA,
                    sheenAlpha = safeLens.sheenAlpha,
                    modifier =
                        modifier
                            .size(primaryOrb)
                            .align(safeLens.alignment)
                            .offset(
                                x = primaryOrb * safeLens.offsetXFraction,
                                y = primaryOrb * safeLens.offsetYFraction,
                            ),
                )
                LiquidHeroPureGlassLens(
                    artworkBackdrop = artworkBackdrop,
                    isDark = isDark,
                    shape = CircleShape,
                    blurRadius = scaledBlur * 0.7f,
                    refractionHeight = scaledRefractionH * 0.72f,
                    refractionAmount = scaledRefractionA * 0.72f,
                    sheenAlpha = safeLens.sheenAlpha,
                    modifier =
                        Modifier.size(accentOrb)
                            .align(Alignment.TopEnd)
                            .offset(x = (-accentOrb * 0.18f), y = (-accentOrb * 0.28f)),
                )
            }
            LiquidHeroLensStyle.PrismBar -> {
                val barHeight = (effectiveSize * 0.36f).coerceIn(46.dp, 112.dp)
                LiquidHeroPureGlassLens(
                    artworkBackdrop = artworkBackdrop,
                    isDark = isDark,
                    shape = Capsule(),
                    blurRadius = scaledBlur,
                    refractionHeight = scaledRefractionH,
                    refractionAmount = scaledRefractionA,
                    sheenAlpha = safeLens.sheenAlpha,
                    modifier =
                        modifier
                            .size(width = effectiveSize * 0.94f, height = barHeight)
                            .align(safeLens.alignment)
                            .offset(
                                x = effectiveSize * (safeLens.offsetXFraction * 0.65f),
                                y = effectiveSize * (safeLens.offsetYFraction * 0.35f),
                            )
                            .graphicsLayer { rotationZ = -22f },
                )
            }
        }
    }
}

/** Pure refractive optical glass lens with customizable shape, blur, refraction, and top-left sheen. */
@Composable
fun LiquidHeroPureGlassLens(
    artworkBackdrop: Backdrop,
    modifier: Modifier = Modifier,
    isDark: Boolean = true,
    shape: Shape = CircleShape,
    blurRadius: Dp = 3.dp,
    refractionHeight: Dp = 46.dp,
    refractionAmount: Dp = 42.dp,
    sheenAlpha: Float? = null,
) {
    val peakSheen = sheenAlpha ?: if (isDark) 0.09f else 0.16f
    LiquidGlass(
        modifier = modifier,
        backdrop = artworkBackdrop,
        backdropPolicy = LiquidGlassBackdropPolicy.ExplicitFirst,
        shape = shape,
        blurRadius = blurRadius,
        refractionHeight = refractionHeight,
        refractionAmount = refractionAmount,
        containerColor = Color.Transparent,
    ) {
        Box(
            modifier =
                Modifier.fillMaxSize().drawWithCache {
                    val sheenBrush =
                        Brush.radialGradient(
                            colors =
                                listOf(
                                    Color.White.copy(alpha = peakSheen),
                                    Color.White.copy(alpha = peakSheen * 0.25f),
                                    Color.Transparent,
                                ),
                            center = Offset(size.width * 0.28f, size.height * 0.20f),
                            radius = size.maxDimension * 0.94f,
                        )
                    onDrawBehind { drawRect(brush = sheenBrush) }
                },
        )
    }
}

/**
 * LiquidHeroCard - Adaptive flagship hero glass card with customizable procedural Monet AGSL/SkSL
 * shaders ([LiquidHeroShaderConfig]), pure optical Snell glass lenses ([LiquidHeroLensConfig]),
 * specular crystal rim, and optional 3D Y-axis flip.
 *
 * Automatically adapts between pearlescent light crystal and deep jewel dark mode based on the
 * active [MaterialTheme.colorScheme] (or an explicit [palette]), supplying matching
 * [MaterialTheme.colorScheme] and [LocalLiquidGlassColors] to all nested Liquid controls.
 */
@Composable
fun LiquidHeroCard(
    modifier: Modifier = Modifier,
    size: LiquidCardSize = LiquidCardSize.Large,
    minHeight: Dp =
        when (size) {
            LiquidCardSize.Compact -> 116.dp
            LiquidCardSize.Medium -> 176.dp
            LiquidCardSize.Large -> 256.dp
        },
    cornerRadius: Dp = size.cornerRadius,
    shape: Shape = RoundedRectangle(cornerRadius),
    flipTrigger: LiquidHeroFlipTrigger = LiquidHeroFlipTrigger.LongPress,
    isFlipped: Boolean = false,
    onFlippedChange: ((Boolean) -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    onLongPress: (() -> Unit)? = null,
    palette: LiquidHeroCardPalette = rememberLiquidHeroCardPalette(),
    shaderConfig: LiquidHeroShaderConfig = LiquidHeroShaderConfig(),
    lensConfig: LiquidHeroLensConfig = LiquidHeroLensConfig(),
    rimWidth: Dp = 1.2.dp,
    backgroundContent: (@Composable BoxScope.(Backdrop) -> Unit)? = null,
    backContent: (@Composable BoxScope.() -> Unit)? = null,
    frontContent: @Composable BoxScope.() -> Unit,
) {
    var internalFlipped by remember { mutableStateOf(false) }
    val flipped =
        if (backContent == null) {
            false
        } else if (onFlippedChange != null) {
            isFlipped
        } else {
            internalFlipped
        }

    val setFlipped: (Boolean) -> Unit = { target ->
        if (onFlippedChange != null) {
            onFlippedChange(target)
        } else {
            internalFlipped = target
        }
    }
    val flipOnTap = backContent != null && flipTrigger == LiquidHeroFlipTrigger.Click
    val flipOnLongPress = backContent != null && flipTrigger == LiquidHeroFlipTrigger.LongPress
    val tapCard: (() -> Unit)? =
        if (flipped || flipOnTap || onClick != null) {
            {
                if (flipped) {
                    setFlipped(false)
                } else {
                    if (flipOnTap) setFlipped(true)
                    onClick?.invoke()
                }
            }
        } else {
            null
        }
    val longPressCard: (() -> Unit)? =
        if (flipOnLongPress || onLongPress != null) {
            {
                if (flipOnLongPress) setFlipped(!flipped)
                onLongPress?.invoke()
            }
        } else {
            null
        }

    val performance = LocalLiquidGlassPerformance.current
    val rotationState =
        animateLiquidFloatAsState(
            targetValue = if (flipped) 180f else 0f,
            animationSpec = remember(performance) { LiquidMotion.spatialSpring<Float>(performance) },
            label = "liquidHeroCardFlip",
        )
    val showFront by remember(rotationState) { derivedStateOf { rotationState.value <= 90f } }

    val artworkBackdrop = rememberLayerBackdrop()
    val currentScheme = MaterialTheme.colorScheme
    val isDarkHero = palette.isDark
    val heroColorScheme =
        remember(currentScheme, palette, isDarkHero) {
            if (isDarkHero) {
                currentScheme.copy(
                    onSurface = Color.White,
                    onSurfaceVariant = Color.White.copy(alpha = 0.80f),
                    primary = palette.cool.heroTextAccent(),
                    onPrimary = Color.Black,
                    primaryContainer = palette.cool.copy(alpha = 0.28f),
                    onPrimaryContainer = Color.White,
                    secondary = palette.violet.heroTextAccent(),
                    onSecondary = Color.Black,
                    secondaryContainer = palette.violet.copy(alpha = 0.26f),
                    onSecondaryContainer = Color.White,
                    tertiary = palette.warm.heroTextAccent(),
                    onTertiary = Color.Black,
                    tertiaryContainer = palette.warm.copy(alpha = 0.26f),
                    onTertiaryContainer = Color.White,
                    surface = Color(0xFF141620),
                    surfaceContainerHigh = Color.White.copy(alpha = 0.16f),
                    surfaceContainerHighest = Color.White.copy(alpha = 0.22f),
                    outline = Color.White.copy(alpha = 0.28f),
                    outlineVariant = Color.White.copy(alpha = 0.18f),
                )
            } else {
                val ink = blend(Color(0xFF0E1118), palette.accent, 0.10f)
                val mutedInk = blend(Color(0xFF2B3140), palette.accent, 0.16f)
                currentScheme.copy(
                    onSurface = ink,
                    onSurfaceVariant = mutedInk,
                    primary = palette.accent,
                    onPrimary = Color.White,
                    primaryContainer = palette.accent.copy(alpha = 0.16f),
                    onPrimaryContainer = ink,
                    secondary = blend(palette.accent, Color(0xFF3A4254), 0.26f),
                    onSecondary = Color.White,
                    secondaryContainer = palette.cool.copy(alpha = 0.40f),
                    onSecondaryContainer = ink,
                    tertiary = blend(palette.accent, Color(0xFF5D4A6E), 0.26f),
                    onTertiary = Color.White,
                    tertiaryContainer = palette.warm.copy(alpha = 0.40f),
                    onTertiaryContainer = ink,
                    surface = Color(0xFFF6F8FC),
                    surfaceContainerHigh = Color.White.copy(alpha = 0.42f),
                    surfaceContainerHighest = Color.White.copy(alpha = 0.62f),
                    outline = ink.copy(alpha = 0.18f),
                    outlineVariant = Color.White.copy(alpha = 0.46f),
                )
            }
        }
    val heroGlassColors = remember(heroColorScheme) { LiquidGlassDefaults.colors(heroColorScheme) }

    LiquidCard(
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = minHeight)
                .graphicsLayer {
                    rotationY = rotationState.value
                    cameraDistance = 14f * density
                },
        shape = shape,
        contentPadding = PaddingValues(0.dp),
        colors = LiquidCardDefaults.colors(containerColor = Color.Transparent),
        onClick = tapCard,
        onLongClick = longPressCard,
    ) {
        MaterialTheme(colorScheme = heroColorScheme) {
            CompositionLocalProvider(
                LocalLiquidHeroCardPalette provides palette,
                LocalLiquidGlassColors provides heroGlassColors,
                LocalContentColor provides heroColorScheme.onSurface,
            ) {
                Box(
                    modifier =
                        Modifier.fillMaxWidth()
                            .heightIn(min = minHeight)
                            .clip(shape),
                    propagateMinConstraints = true,
                ) {
                    if (backgroundContent != null) {
                        backgroundContent(artworkBackdrop)
                    } else {
                        Box(
                            modifier = Modifier.matchParentSize().layerBackdrop(artworkBackdrop),
                        ) {
                            LiquidHeroFluidBackground(
                                alpha = 0.98f,
                                palette = palette,
                                config = shaderConfig,
                            )
                        }
                        if (lensConfig.style != LiquidHeroLensStyle.None) {
                            Box(modifier = Modifier.matchParentSize()) {
                                LiquidHeroGlassLens(
                                    artworkBackdrop = artworkBackdrop,
                                    fallbackCardHeight = minHeight,
                                    isDark = isDarkHero,
                                    config = lensConfig,
                                )
                            }
                        }
                    }

                    if (showFront || backContent == null) {
                        Box(
                            modifier = Modifier.fillMaxWidth().heightIn(min = minHeight),
                            propagateMinConstraints = true,
                        ) {
                            frontContent()
                        }
                    } else {
                        Box(
                            modifier =
                                Modifier.fillMaxWidth()
                                    .heightIn(min = minHeight)
                                    .graphicsLayer { rotationY = 180f },
                            propagateMinConstraints = true,
                        ) {
                            backContent()
                        }
                    }

                    if (rimWidth > 0.dp) {
                        Box(
                            modifier =
                                Modifier.matchParentSize().drawWithCache {
                                    val rimColors =
                                        if (isDarkHero) {
                                            listOf(
                                                Color.White.copy(alpha = 0.42f),
                                                Color.White.copy(alpha = 0.10f),
                                                Color.White.copy(alpha = 0.03f),
                                                Color.White.copy(alpha = 0.28f),
                                            )
                                        } else {
                                            listOf(
                                                Color.White.copy(alpha = 0.90f),
                                                Color.White.copy(alpha = 0.32f),
                                                palette.accent.copy(alpha = 0.10f),
                                                palette.accent.copy(alpha = 0.20f),
                                            )
                                        }
                                    val rimBrush =
                                        Brush.linearGradient(
                                            colors = rimColors,
                                            start = Offset.Zero,
                                            end = Offset(this.size.width, this.size.height),
                                        )
                                    val radiusPx = cornerRadius.toPx()
                                    val corner = CornerRadius(radiusPx, radiusPx)
                                    val stroke = Stroke(width = rimWidth.toPx())
                                    onDrawBehind {
                                        drawRoundRect(
                                            brush = rimBrush,
                                            cornerRadius = corner,
                                            style = stroke,
                                        )
                                    }
                                },
                        )
                    }
                }
            }
        }
    }
}

private data class HeroHsv(val hue: Float, val saturation: Float, val value: Float)

private fun Color.toHeroHsv(): HeroHsv {
    val r = red
    val g = green
    val b = blue
    val maxC = max(r, max(g, b))
    val minC = min(r, min(g, b))
    val delta = maxC - minC

    val hue =
        when {
            delta < 1e-4f -> 0f
            maxC == r -> 60f * (((g - b) / delta) % 6f)
            maxC == g -> 60f * (((b - r) / delta) + 2f)
            else -> 60f * (((r - g) / delta) + 4f)
        }.let { if (it < 0f) it + 360f else it }

    val saturation = if (maxC <= 1e-4f) 0f else delta / maxC
    return HeroHsv(hue = hue, saturation = saturation, value = maxC)
}

private fun heroHsvToColor(hue: Float, saturation: Float, value: Float): Color {
    val h = ((hue % 360f) + 360f) % 360f
    val s = saturation.coerceIn(0f, 1f)
    val v = value.coerceIn(0f, 1f)
    val c = v * s
    val x = c * (1f - abs((h / 60f) % 2f - 1f))
    val m = v - c
    val (r1, g1, b1) =
        when {
            h < 60f -> Triple(c, x, 0f)
            h < 120f -> Triple(x, c, 0f)
            h < 180f -> Triple(0f, c, x)
            h < 240f -> Triple(0f, x, c)
            h < 300f -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }
    return Color(red = r1 + m, green = g1 + m, blue = b1 + m, alpha = 1f)
}

private fun Color.limitLuminance(maxLuminance: Float): Color {
    if (luminance() <= maxLuminance) return this
    val (hue, saturation, value) = toHeroHsv()
    var low = 0f
    var high = value
    repeat(10) {
        val mid = (low + high) * 0.5f
        if (heroHsvToColor(hue, saturation, mid).luminance() > maxLuminance) {
            high = mid
        } else {
            low = mid
        }
    }
    return heroHsvToColor(hue, saturation, low)
}

internal fun Color.heroTextAccent(): Color = ensureMinLuminance(0.72f)

internal fun Color.heroStrongAccent(): Color {
    val (h, s, _) = toHeroHsv()
    if (s < 0.08f) return Color(0xFFB4C5E4)
    return heroHsvToColor(
        hue = h,
        saturation = maxOf(s, 0.78f).coerceAtMost(0.95f),
        value = 1.0f,
    ).ensureMinLuminance(0.24f)
}

private fun Color.ensureMinLuminance(minLuminance: Float): Color {
    if (luminance() >= minLuminance) return this
    var low = 0f
    var high = 1f
    repeat(10) {
        val mid = (low + high) * 0.5f
        if (lerp(this, Color.White, mid).luminance() < minLuminance) low = mid else high = mid
    }
    return lerp(this, Color.White, high)
}
