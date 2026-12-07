package com.anto426.liquidmonet.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.IntSize
import com.anto426.liquidmonet.glass.runtime.LiquidGlassPerformanceState
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull

/** Animation style used by [LiquidMonetTheme] when transitioning between light and dark themes. */
enum class LiquidThemeTransitionStyle {
    /**
     * GPU-accelerated expanding circular liquid-glass wave radiating from the theme-toggle origin
     * (or top-center when triggered by the system) with a luminous Monet halo edge.
     */
    LiquidReveal,

    /** Smooth GPU snapshot dissolve between the previous and target themes. */
    Crossfade,

    /** Immediate switch with no decorative animation. */
    None,
}

/**
 * Coordinates the screen-space origin of a theme change so [LiquidThemeTransitionStyle.LiquidReveal]
 * can radiate directly from the tapped button, menu item, or toggle.
 */
@Stable
class LiquidThemeTransitionController {
    internal var pendingOriginInRoot: Offset? = null
        private set

    /** Sets the root-space origin (in pixels) for the next theme reveal wave. */
    fun setOrigin(offsetInRoot: Offset) {
        if (offsetInRoot.x.isFinite() && offsetInRoot.y.isFinite()) {
            pendingOriginInRoot = offsetInRoot
        }
    }

    internal fun consumeOrigin(): Offset? {
        val origin = pendingOriginInRoot
        pendingOriginInRoot = null
        return origin
    }
}

/** Provides the active [LiquidThemeTransitionController] inside [LiquidMonetTheme]. */
val LocalLiquidThemeTransitionController =
    staticCompositionLocalOf<LiquidThemeTransitionController?> { null }

/**
 * Exposes the currently displayed dark-theme polarity synchronized with [LiquidMonetTheme]'s
 * snapshot-capture reveal pipeline.
 */
val LocalLiquidDarkTheme = compositionLocalOf { false }

/**
 * Internal flag indicating [LiquidMonetTheme] is currently revealing a theme switch via GPU
 * snapshot, so child surfaces (like `LiquidBackground` and `LiquidHeroCard`) can settle cleanly
 * to the target polarity inside the reveal wave instead of double-animating.
 */
internal val LocalLiquidThemeRevealActive = compositionLocalOf { false }

/**
 * Pure geometry helper computing the minimum circle radius from [origin] required to fully cover
 * a viewport of size `(width, height)` with a small safety margin.
 */
internal fun computeLiquidRevealMaxRadius(
    origin: Offset,
    width: Float,
    height: Float,
): Float {
    if (!width.isFinite() || !height.isFinite() || width <= 0f || height <= 0f) return 0f
    val clampedX = origin.x.takeIf { it.isFinite() }?.coerceIn(0f, width) ?: (width * 0.5f)
    val clampedY = origin.y.takeIf { it.isFinite() }?.coerceIn(0f, height) ?: (height * 0.24f)
    val dx = max(clampedX, width - clampedX)
    val dy = max(clampedY, height - clampedY)
    return hypot(dx.toDouble(), dy.toDouble()).toFloat() * 1.04f
}

/**
 * Remembers a bounds-tracking helper for a clickable theme toggle so tapping it radiates the
 * liquid theme transition wave directly from that control's center.
 */
@Composable
fun rememberLiquidThemeOriginAnchor(): LiquidThemeOriginAnchor {
    val controller = LocalLiquidThemeTransitionController.current
    return remember(controller) { LiquidThemeOriginAnchor(controller) }
}

/** Anchor tracking a composable's center in root coordinates for [LiquidThemeTransitionController]. */
@Stable
class LiquidThemeOriginAnchor internal constructor(
    private val controller: LiquidThemeTransitionController?,
) {
    internal var centerInRoot: Offset? = null

    /** Publishes this control's latest measured center before flipping `darkTheme`. */
    fun trigger() {
        centerInRoot?.let { controller?.setOrigin(it) }
    }
}

/** Attaches a [LiquidThemeOriginAnchor] to a composable so its center becomes the reveal origin. */
fun Modifier.liquidThemeOriginAnchor(anchor: LiquidThemeOriginAnchor): Modifier =
    onGloballyPositioned { coordinates ->
        val bounds = coordinates.boundsInRoot()
        if (bounds.width > 0f && bounds.height > 0f) {
            anchor.centerInRoot = bounds.center
        }
    }

/** Convenience modifier capturing this control's center and passing a trigger callback to [onReady]. */
fun Modifier.trackLiquidThemeOrigin(onCenterChanged: (Offset) -> Unit): Modifier =
    composed {
        onGloballyPositioned { coordinates ->
            val bounds = coordinates.boundsInRoot()
            if (bounds.width > 0f && bounds.height > 0f) {
                onCenterChanged(bounds.center)
            }
        }
    }

private val LiquidRevealEasing = CubicBezierEasing(0.22f, 0.0f, 0.0f, 1.0f)

/**
 * Internal GPU snapshot reveal host integrated into [LiquidMonetTheme].
 *
 * At rest, this host has zero recording overhead and zero extra allocations. When [targetDarkTheme]
 * changes (and motion is enabled), it records one frame of the previous theme into a Compose
 * `GraphicsLayer`, flips [displayedDarkTheme] cleanly in one composition pass, and sweeps the new
 * theme across the viewport with a 120fps GPU liquid-glass reveal wave (or crossfade).
 */
@Composable
internal fun LiquidThemeRevealHost(
    targetDarkTheme: Boolean,
    style: LiquidThemeTransitionStyle,
    performance: LiquidGlassPerformanceState,
    accentColor: Color,
    content: @Composable (displayedDarkTheme: Boolean) -> Unit,
) {
    val controller = remember { LiquidThemeTransitionController() }
    val snapshotLayer = rememberGraphicsLayer()

    var displayedDarkTheme by remember { mutableStateOf(targetDarkTheme) }
    var capturePending by remember { mutableStateOf(false) }
    var pendingCaptureSignal by remember { mutableStateOf<CompletableDeferred<Unit>?>(null) }
    var frozenSnapshot by remember { mutableStateOf<ImageBitmap?>(null) }
    var revealOrigin by remember { mutableStateOf<Offset?>(null) }
    var activeStyle by remember { mutableStateOf(style) }
    var hostBoundsInRoot by remember { mutableStateOf(Rect.Zero) }
    val revealProgress = remember { Animatable(1f) }
    val clipPath = remember { Path() }

    val motionEnabled =
        style != LiquidThemeTransitionStyle.None &&
            !(performance.motionScale.isFinite() && performance.motionScale <= 0f)

    LaunchedEffect(targetDarkTheme, style, motionEnabled) {
        if (targetDarkTheme == displayedDarkTheme) return@LaunchedEffect

        if (!motionEnabled || hostBoundsInRoot.width <= 1f || hostBoundsInRoot.height <= 1f) {
            frozenSnapshot = null
            capturePending = false
            pendingCaptureSignal = null
            revealProgress.snapTo(1f)
            displayedDarkTheme = targetDarkTheme
            return@LaunchedEffect
        }

        val pendingOrigin = controller.consumeOrigin()
        val localOrigin =
            pendingOrigin?.let { rootPos ->
                Offset(
                    x = rootPos.x - hostBoundsInRoot.left,
                    y = rootPos.y - hostBoundsInRoot.top,
                )
            }

        try {
            // 1. Record a single GPU frame of the outgoing theme before mutating displayedDarkTheme.
            val signal = CompletableDeferred<Unit>()
            pendingCaptureSignal = signal
            capturePending = true
            withTimeoutOrNull(120L) { signal.await() }
            withFrameNanos {}
            val captured = runCatching { snapshotLayer.toImageBitmap() }.getOrNull()
            capturePending = false
            pendingCaptureSignal = null

            if (captured == null || captured.width <= 0 || captured.height <= 0) {
                displayedDarkTheme = targetDarkTheme
                return@LaunchedEffect
            }

            // 2. Freeze the outgoing theme on top, switch once to the target theme underneath,
            //    and animate the GPU reveal without triggering any tree recompositions.
            activeStyle = style
            revealOrigin = localOrigin
            frozenSnapshot = captured
            revealProgress.snapTo(0f)
            displayedDarkTheme = targetDarkTheme

            val durationMs =
                when (style) {
                    LiquidThemeTransitionStyle.LiquidReveal -> 560
                    LiquidThemeTransitionStyle.Crossfade -> 340
                    LiquidThemeTransitionStyle.None -> 0
                }
            val scaledDuration =
                (durationMs * performance.motionScale.takeIf { it.isFinite() }?.coerceIn(0f, 1f).let { it ?: 1f })
                    .roundToInt()
                    .coerceAtLeast(1)

            revealProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = scaledDuration, easing = LiquidRevealEasing),
            )
        } finally {
            capturePending = false
            pendingCaptureSignal = null
            frozenSnapshot = null
            revealProgress.snapTo(1f)
        }
    }

    val isRevealing = frozenSnapshot != null

    CompositionLocalProvider(
        LocalLiquidThemeTransitionController provides controller,
        LocalLiquidDarkTheme provides displayedDarkTheme,
        LocalLiquidThemeRevealActive provides (capturePending || isRevealing),
    ) {
        Box(
            modifier =
                Modifier.fillMaxSize().onGloballyPositioned { coords ->
                    hostBoundsInRoot = coords.boundsInRoot()
                }
        ) {
            Box(
                modifier =
                    Modifier.fillMaxSize().drawWithContent {
                        if (capturePending) {
                            snapshotLayer.record { this@drawWithContent.drawContent() }
                            drawLayer(snapshotLayer)
                            pendingCaptureSignal?.complete(Unit)
                        } else {
                            drawContent()
                        }
                    }
            ) {
                content(displayedDarkTheme)
            }

            val snapshot = frozenSnapshot
            if (snapshot != null) {
                val targetIsDark = displayedDarkTheme
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val progress = revealProgress.value.coerceIn(0f, 1f)
                    val dstSize = IntSize(size.width.roundToInt().coerceAtLeast(1), size.height.roundToInt().coerceAtLeast(1))

                    when (activeStyle) {
                        LiquidThemeTransitionStyle.Crossfade -> {
                            drawImage(
                                image = snapshot,
                                dstSize = dstSize,
                                alpha = 1f - progress,
                            )
                        }

                        LiquidThemeTransitionStyle.LiquidReveal -> {
                            val origin =
                                revealOrigin ?: Offset(size.width * 0.5f, size.height * 0.24f)
                            val maxRadius = computeLiquidRevealMaxRadius(origin, size.width, size.height)
                            val currentRadius = maxRadius * progress

                            if (currentRadius <= 0.5f) {
                                drawImage(image = snapshot, dstSize = dstSize)
                            } else {
                                clipPath.reset()
                                clipPath.addOval(
                                    Rect(
                                        left = origin.x - currentRadius,
                                        top = origin.y - currentRadius,
                                        right = origin.x + currentRadius,
                                        bottom = origin.y + currentRadius,
                                    )
                                )
                                clipPath(path = clipPath, clipOp = ClipOp.Difference) {
                                    drawImage(image = snapshot, dstSize = dstSize)
                                }

                                // Soft luminous liquid-glass wave halo riding the reveal boundary.
                                val edgeEnvelope = sin(progress * kotlin.math.PI.toFloat()).coerceIn(0f, 1f)
                                if (edgeEnvelope > 0.02f && currentRadius > 4f) {
                                    val bandHalfWidth = (size.minDimension * 0.085f).coerceIn(28f, 96f)
                                    val outerR = currentRadius + bandHalfWidth
                                    val innerStop = ((currentRadius - bandHalfWidth) / outerR).coerceIn(0f, 0.96f)
                                    val peakStop = (currentRadius / outerR).coerceIn(innerStop + 0.01f, 0.99f)
                                    val sheenColor =
                                        if (targetIsDark) {
                                            accentColor.copy(alpha = 0.26f * edgeEnvelope)
                                        } else {
                                            Color.White.copy(alpha = 0.42f * edgeEnvelope)
                                        }
                                    val outerTint = accentColor.copy(alpha = 0.14f * edgeEnvelope)
                                    drawCircle(
                                        brush =
                                            Brush.radialGradient(
                                                colorStops =
                                                    arrayOf(
                                                        0f to Color.Transparent,
                                                        innerStop to Color.Transparent,
                                                        peakStop to sheenColor,
                                                        (peakStop + (1f - peakStop) * 0.45f) to outerTint,
                                                        1f to Color.Transparent,
                                                    ),
                                                center = origin,
                                                radius = outerR,
                                            ),
                                        radius = outerR,
                                        center = origin,
                                    )
                                }
                            }
                        }

                        LiquidThemeTransitionStyle.None -> Unit
                    }
                }
            }
        }
    }
}
