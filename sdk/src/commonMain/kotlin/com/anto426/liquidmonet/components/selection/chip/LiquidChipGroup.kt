package com.anto426.liquidmonet.components.selection.chip

import androidx.compose.animation.Animatable as ColorAnimatable
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import com.anto426.liquidmonet.components.internal.InteractiveHighlight
import com.anto426.liquidmonet.components.internal.motion.computeLiquidControlTransform
import com.anto426.liquidmonet.glass.LiquidGlassContainerMode
import com.anto426.liquidmonet.glass.LocalLiquidGlassContainerMode
import com.anto426.liquidmonet.glass.runtime.LiquidGlassQualityTier
import com.anto426.liquidmonet.glass.runtime.LocalLiquidGlassPerformance
import com.anto426.liquidmonet.theme.LiquidGlassTheme
import com.anto426.liquidmonet.theme.monet.blend
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sign
import kotlinx.coroutines.launch

/**
 * Coordinates a shared, water-like selection droplet across sibling [LiquidChip] composables.
 *
 * Wrap any `Row`, `FlowRow`, or custom layout of single-select [LiquidChip] items inside
 * [LiquidChipGroup]. When selection moves between chips:
 * - On the same row, asymmetric leading/trailing springs stretch the droplet with a concave
 *   surface-tension waist (cubic Bezier meniscus) before pooling smoothly into the destination chip.
 * - Across rows in a `FlowRow`, `centerY` and `height` glide smoothly without bloating the droplet
 *   into a multi-row rectangle.
 * - All per-frame values are read strictly in the draw phase for 120fps motion with zero
 *   per-frame recompositions.
 */
@Composable
fun LiquidChipGroup(
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
    content: @Composable () -> Unit,
) {
    val performance = LocalLiquidGlassPerformance.current
    val colorScheme = MaterialTheme.colorScheme
    val glassColors = LiquidGlassTheme.colors
    val isLightSurface = colorScheme.surface.luminance() > 0.5f
    val isEssential =
        (performance.opticalQualityTier ?: performance.qualityTier) ==
            LiquidGlassQualityTier.MINIMAL
    val reduceMotion = performance.motionScale <= 0f
    val isSharedContainer = LocalLiquidGlassContainerMode.current == LiquidGlassContainerMode.Shared

    val host = remember { LiquidChipFluidHost() }
    host.usesBehindDroplet = isSharedContainer

    val defaultTint = if (tint.isSpecified) tint else colorScheme.primary
    val targetRect = host.selectedBounds
    val activeTint = host.selectedTint.takeIf { it.isSpecified } ?: defaultTint

    val left = remember { Animatable(0f) }
    val right = remember { Animatable(0f) }
    val centerY = remember { Animatable(0f) }
    val heightAnim = remember { Animatable(0f) }
    val dropletAlpha = remember { Animatable(0f) }
    val rippleProgress = remember { Animatable(1f) }
    val dropletColor = remember { ColorAnimatable(activeTint) }
    val dropletPath = remember { Path() }
    val haloPath = remember { Path() }
    var hasSnappedInitial by remember { mutableStateOf(false) }

    LaunchedEffect(targetRect, reduceMotion) {
        if (targetRect == null || targetRect.isEmpty) {
            dropletAlpha.animateTo(
                targetValue = 0f,
                animationSpec = if (reduceMotion) snap() else spring(dampingRatio = 0.9f, stiffness = 420f),
            )
            return@LaunchedEffect
        }

        if (!hasSnappedInitial || reduceMotion) {
            left.snapTo(targetRect.left)
            right.snapTo(targetRect.right)
            centerY.snapTo(targetRect.center.y)
            heightAnim.snapTo(targetRect.height)
            dropletAlpha.snapTo(1f)
            rippleProgress.snapTo(1f)
            hasSnappedInitial = true
            return@LaunchedEffect
        }

        val currentCenterX = (left.value + right.value) * 0.5f
        val movingRight = targetRect.center.x >= currentCenterX
        val crossRow = abs(targetRect.center.y - centerY.value) > targetRect.height * 0.5f

        val leadSpec =
            spring<Float>(
                dampingRatio = LiquidChipWaterPhysics.LeadingDampingRatio,
                stiffness = LiquidChipWaterPhysics.LeadingStiffness,
            )
        val trailSpec =
            spring<Float>(
                dampingRatio = LiquidChipWaterPhysics.TrailingDampingRatio,
                stiffness = LiquidChipWaterPhysics.TrailingStiffness,
            )
        val crossRowSpec =
            spring<Float>(
                dampingRatio = LiquidChipWaterPhysics.CrossRowDampingRatio,
                stiffness = LiquidChipWaterPhysics.CrossRowStiffness,
            )

        launch { dropletAlpha.animateTo(1f, spring(dampingRatio = 0.88f, stiffness = 480f)) }
        if (crossRow) {
            // Keep droplet compact and cohesive while arcing across rows in a FlowRow.
            launch { left.animateTo(targetRect.left, crossRowSpec) }
            launch { right.animateTo(targetRect.right, crossRowSpec) }
            launch { centerY.animateTo(targetRect.center.y, crossRowSpec) }
            launch { heightAnim.animateTo(targetRect.height, crossRowSpec) }
        } else {
            // Same-row liquid water stretch: front meniscus shoots forward, tail follows softly.
            launch { left.animateTo(targetRect.left, if (movingRight) trailSpec else leadSpec) }
            launch { right.animateTo(targetRect.right, if (movingRight) leadSpec else trailSpec) }
            launch { centerY.animateTo(targetRect.center.y, leadSpec) }
            launch { heightAnim.animateTo(targetRect.height, trailSpec) }
        }

        // Subtle arrival shimmer wave as the water pools into the target chip.
        launch {
            rippleProgress.snapTo(0f)
            rippleProgress.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.92f, stiffness = 170f),
            )
        }
    }

    LaunchedEffect(activeTint, reduceMotion) {
        if (reduceMotion) {
            dropletColor.snapTo(activeTint)
        } else {
            dropletColor.animateTo(
                targetValue = activeTint,
                animationSpec = spring(dampingRatio = 0.86f, stiffness = 260f),
            )
        }
    }

    val drawDroplet: DrawScope.() -> Unit = {
        val alpha = dropletAlpha.value.coerceIn(0f, 1f)
        if (alpha > 0.005f) {
            val l = left.value
            val r = right.value
            val cy = centerY.value
            val baseH = heightAnim.value
            val width = r - l
            if (width > 2f && baseH > 2f) {
                val vxLead = right.velocity - left.velocity
                val vxAvg = (left.velocity + right.velocity) * 0.5f
                val vy = centerY.velocity
                val speed = abs(left.velocity) + abs(right.velocity) + abs(vy)
                val flowFactor = (speed / 1500f).coerceIn(0f, 1f)

                // Stretch factor rises whenever leading & trailing edges separate or velocity peaks.
                val stretchRatio =
                    ((abs(vxLead) / 1400f) + flowFactor * 0.65f).coerceIn(0f, 1f)
                // Volume-preserving vertical squash when stretching horizontally.
                val height = (baseH * (1f - 0.08f * stretchRatio)).coerceAtLeast(baseH * 0.86f)
                val t = cy - height * 0.5f
                val b = cy + height * 0.5f

                val dirX = if (abs(vxAvg) > 10f) sign(vxAvg) else 0f
                val baseColor = dropletColor.value

                // Lockstep sync with the selected chip's live elastic press/drag + cushion layer
                // strictly in draw phase (zero per-frame recompositions).
                val selectedHighlight = host.selectedHighlight
                val selectedCushion = host.selectedCushion
                val distToTarget =
                    targetRect?.let {
                        abs(l - it.left) + abs(r - it.right) + abs(cy - it.center.y)
                    } ?: 0f
                val attachWeight = (1f - distToTarget / 24.dp.toPx()).coerceIn(0f, 1f)
                val controlTransform =
                    if (selectedHighlight != null && attachWeight > 0.001f) {
                        computeLiquidControlTransform(
                            width = width,
                            height = baseH,
                            density = this,
                            interactiveHighlight = selectedHighlight,
                        )
                    } else {
                        null
                    }
                val cushionScale =
                    if (selectedCushion != null && attachWeight > 0.001f) {
                        1f + (selectedCushion.value - 1f) * attachWeight
                    } else {
                        1f
                    }
                val tx = (controlTransform?.translationX ?: 0f) * attachWeight
                val ty = (controlTransform?.translationY ?: 0f) * attachWeight
                val sx = 1f + ((controlTransform?.scaleX ?: 1f) - 1f) * attachWeight
                val sy = 1f + ((controlTransform?.scaleY ?: 1f) - 1f) * attachWeight
                val pivot = Offset((l + r) * 0.5f, cy)

                withTransform({
                    if (cushionScale != 1f) {
                        scale(scaleX = cushionScale, scaleY = cushionScale, pivot = pivot)
                    }
                    if (tx != 0f || ty != 0f) {
                        translate(left = tx, top = ty)
                    }
                    if (sx != 1f || sy != 1f) {
                        scale(scaleX = sx, scaleY = sy, pivot = pivot)
                    }
                }) {
                    buildLiquidDropletPath(
                        path = dropletPath,
                        left = l,
                        top = t,
                        right = r,
                        bottom = b,
                        stretchFactor = stretchRatio,
                        directionX = dirX,
                    )

                    val targetFillAlpha =
                        if (isSharedContainer) {
                            if (isEssential) 0.30f else glassColors.selectedContainer.alpha
                        } else {
                            (if (isLightSurface) 0.14f else 0.18f) + 0.12f * flowFactor
                        }

                    // 1. Snug ambient surface-tension halo + transient arrival ripple
                    if (!isEssential) {
                        val glowExpand = 1.5.dp.toPx() + 3.5.dp.toPx() * flowFactor
                        buildLiquidDropletPath(
                            path = haloPath,
                            left = l - glowExpand,
                            top = t - glowExpand * 0.65f,
                            right = r + glowExpand,
                            bottom = b + glowExpand * 0.65f,
                            stretchFactor = stretchRatio * 0.7f,
                            directionX = dirX,
                        )
                        drawPath(
                            path = haloPath,
                            color = baseColor.copy(alpha = (0.08f + 0.09f * flowFactor) * alpha),
                        )

                        val ripple = rippleProgress.value.coerceIn(0f, 1f)
                        val rippleAlpha = ((1f - ripple) * 0.18f).coerceAtLeast(0f)
                        if (rippleAlpha > 0.005f) {
                            val rippleExpand = 2.dp.toPx() + 5.dp.toPx() * ripple
                            buildLiquidDropletPath(
                                path = haloPath,
                                left = l - rippleExpand,
                                top = t - rippleExpand * 0.55f,
                                right = r + rippleExpand,
                                bottom = b + rippleExpand * 0.55f,
                                stretchFactor = stretchRatio * 0.5f,
                                directionX = dirX,
                            )
                            drawPath(
                                path = haloPath,
                                color = baseColor.copy(alpha = rippleAlpha * alpha),
                            )
                        }
                    }

                    // 2. Translucent water body with top-to-bottom luminosity gradient
                    val topColor =
                        blend(baseColor, Color.White, if (isLightSurface) 0.28f else 0.22f)
                            .copy(
                                alpha =
                                    (targetFillAlpha * (1.16f + 0.18f * flowFactor))
                                        .coerceAtMost(0.95f) * alpha
                            )
                    val bottomColor =
                        baseColor.copy(alpha = (targetFillAlpha * 0.88f).coerceAtMost(0.95f) * alpha)
                    drawPath(
                        path = dropletPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(topColor, bottomColor),
                            startY = t,
                            endY = b,
                        ),
                    )

                    // 3. Moving light-caustic sheen that pools toward the leading meniscus during glide
                    val sheenCx =
                        (l + r) * 0.5f + dirX * (width * 0.24f * flowFactor)
                    val sheenRadius = (width * 0.65f).coerceAtLeast(height)
                    drawPath(
                        path = dropletPath,
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(
                                    alpha =
                                        ((if (isLightSurface) 0.22f else 0.14f) + 0.18f * flowFactor) * alpha
                                ),
                                Color.Transparent,
                            ),
                            center = Offset(sheenCx, t + height * 0.28f),
                            radius = sheenRadius,
                        ),
                    )

                    // 4. Wet specular glass meniscus rim
                    val rimTop =
                        Color.White.copy(
                            alpha =
                                ((if (isLightSurface) 0.58f else 0.40f) + 0.22f * flowFactor) * alpha
                        )
                    val rimBottom =
                        Color.White.copy(
                            alpha = (if (isLightSurface) 0.14f else 0.10f) * alpha
                        )
                    drawPath(
                        path = dropletPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(rimTop, rimBottom),
                            startY = t,
                            endY = b,
                        ),
                        style = Stroke(width = (1.dp + 0.35.dp * flowFactor).toPx()),
                    )
                }
            }
        }
    }

    Box(
        modifier =
            modifier
                .onGloballyPositioned { coords -> host.updateContainerCoordinates(coords) }
                .then(
                    if (isSharedContainer) {
                        Modifier.drawBehind { drawDroplet() }
                    } else {
                        Modifier.drawWithContent {
                            drawContent()
                            drawDroplet()
                        }
                    }
                )
    ) {
        CompositionLocalProvider(LocalLiquidChipFluidHost provides host) {
            content()
        }
    }
}

/**
 * Builds a C1-smooth water droplet contour inside `[left, top, right, bottom]`.
 *
 * At rest (`stretchFactor <= 0.02f`) this is an exact geometric capsule; while gliding horizontally,
 * the top and bottom walls bow smoothly inward into a subtle concave surface-tension waist.
 */
internal fun buildLiquidDropletPath(
    path: Path,
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    stretchFactor: Float,
    directionX: Float,
) {
    path.rewind()
    val width = right - left
    val height = bottom - top
    if (width <= 0f || height <= 0f) return

    val capRadius = min(width, height) * 0.5f
    val straightSpan = (width - height).coerceAtLeast(0f)
    val clampedStretch = stretchFactor.coerceIn(0f, 1f)
    val pinch =
        (clampedStretch * min(height * 0.22f, straightSpan * 0.20f))
            .coerceAtMost(height * 0.20f)

    if (pinch <= 0.5f || straightSpan <= 4f) {
        path.addRoundRect(
            RoundRect(
                left = left,
                top = top,
                right = right,
                bottom = bottom,
                cornerRadius = CornerRadius(capRadius, capRadius),
            )
        )
        return
    }

    val lx = left + capRadius
    val rx = right - capRadius
    // Shift the concave waist slightly behind the leading edge so the front meniscus looks fuller.
    val waistShift = -directionX.coerceIn(-1f, 1f) * straightSpan * 0.12f * clampedStretch
    val midX = ((lx + rx) * 0.5f + waistShift).coerceIn(lx + straightSpan * 0.2f, rx - straightSpan * 0.2f)
    val d1 = midX - lx
    val d2 = rx - midX

    path.moveTo(lx, top)
    // Top concave meniscus (C1 horizontal tangents at both caps and at the waist minimum)
    path.cubicTo(lx + d1 * 0.55f, top, midX - d1 * 0.45f, top + pinch, midX, top + pinch)
    path.cubicTo(midX + d2 * 0.45f, top + pinch, rx - d2 * 0.55f, top, rx, top)
    // Right semicircular cap
    path.arcTo(
        rect = Rect(right - capRadius * 2f, top, right, bottom),
        startAngleDegrees = -90f,
        sweepAngleDegrees = 180f,
        forceMoveTo = false,
    )
    // Bottom concave meniscus
    path.cubicTo(rx - d2 * 0.55f, bottom, midX + d2 * 0.45f, bottom - pinch, midX, bottom - pinch)
    path.cubicTo(midX - d1 * 0.45f, bottom - pinch, lx + d1 * 0.55f, bottom, lx, bottom)
    // Left semicircular cap
    path.arcTo(
        rect = Rect(left, top, left + capRadius * 2f, bottom),
        startAngleDegrees = 90f,
        sweepAngleDegrees = 180f,
        forceMoveTo = false,
    )
    path.close()
}

internal object LiquidChipWaterPhysics {
    const val LeadingDampingRatio: Float = 0.64f
    const val LeadingStiffness: Float = 380f
    const val TrailingDampingRatio: Float = 0.68f
    const val TrailingStiffness: Float = 145f
    const val CrossRowDampingRatio: Float = 0.72f
    const val CrossRowStiffness: Float = 260f
}

internal data class LiquidChipEntry(
    var bounds: Rect = Rect.Zero,
    var selected: Boolean = false,
    var tint: Color = Color.Unspecified,
    var coordinates: LayoutCoordinates? = null,
    var highlight: InteractiveHighlight? = null,
    var cushion: Animatable<Float, *>? = null,
)

@Stable
internal class LiquidChipFluidHost {
    private var containerCoordinates: LayoutCoordinates? = null
    private val entries = linkedMapOf<Any, LiquidChipEntry>()
    private var selectedVersion by mutableIntStateOf(0)

    var usesBehindDroplet: Boolean by mutableStateOf(true)

    var selectedBounds: Rect? by mutableStateOf(null)
        private set

    var selectedTint: Color by mutableStateOf(Color.Unspecified)
        private set

    var selectedHighlight: InteractiveHighlight? by mutableStateOf(null)
        private set

    var selectedCushion: Animatable<Float, *>? by mutableStateOf(null)
        private set

    fun updateContainerCoordinates(coordinates: LayoutCoordinates) {
        if (!coordinates.isAttached) return
        containerCoordinates = coordinates
        for (entry in entries.values) {
            val childCoords = entry.coordinates
            if (childCoords != null && childCoords.isAttached) {
                val topLeft = coordinates.localPositionOf(childCoords, Offset.Zero)
                val size = childCoords.size
                entry.bounds =
                    Rect(
                        left = topLeft.x,
                        top = topLeft.y,
                        right = topLeft.x + size.width.toFloat(),
                        bottom = topLeft.y + size.height.toFloat(),
                    )
            }
        }
        recomputeSelection()
    }

    fun updateChipState(
        key: Any,
        selected: Boolean,
        tint: Color,
        highlight: InteractiveHighlight? = null,
        cushion: Animatable<Float, *>? = null,
    ) {
        val entry = entries.getOrPut(key) { LiquidChipEntry() }
        val changed =
            entry.selected != selected ||
                entry.tint != tint ||
                entry.highlight !== highlight ||
                entry.cushion !== cushion
        if (changed) {
            entry.selected = selected
            entry.tint = tint
            entry.highlight = highlight
            entry.cushion = cushion
            recomputeSelection()
        }
    }

    fun updateChipCoordinates(key: Any, coordinates: LayoutCoordinates) {
        if (!coordinates.isAttached) return
        val entry = entries.getOrPut(key) { LiquidChipEntry() }
        entry.coordinates = coordinates
        val container = containerCoordinates ?: return
        if (!container.isAttached) return
        val topLeft = container.localPositionOf(coordinates, Offset.Zero)
        val size = coordinates.size
        val rect =
            Rect(
                left = topLeft.x,
                top = topLeft.y,
                right = topLeft.x + size.width.toFloat(),
                bottom = topLeft.y + size.height.toFloat(),
            )
        if (entry.bounds != rect) {
            entry.bounds = rect
            if (entry.selected) {
                recomputeSelection()
            }
        }
    }

    fun unregister(key: Any) {
        val removed = entries.remove(key)
        if (removed?.selected == true) {
            recomputeSelection()
        }
    }

    /** Only uses the shared water droplet when at most one chip is selected in the group. */
    val isSingleSelectionActive: Boolean
        get() {
            selectedVersion
            var count = 0
            for (entry in entries.values) {
                if (entry.selected) {
                    count++
                    if (count > 1) return false
                }
            }
            return count == 1
        }

    internal fun setBoundsForTest(
        key: Any,
        bounds: Rect,
        selected: Boolean,
        tint: Color = Color.Unspecified,
    ) {
        val entry = entries.getOrPut(key) { LiquidChipEntry() }
        entry.bounds = bounds
        entry.selected = selected
        entry.tint = tint
        recomputeSelection()
    }

    private fun recomputeSelection() {
        var found: LiquidChipEntry? = null
        var count = 0
        for (entry in entries.values) {
            if (entry.selected) {
                count++
                found = entry
            }
        }
        selectedVersion++
        if (count == 1 && found != null && !found.bounds.isEmpty) {
            selectedBounds = found.bounds
            selectedTint = found.tint
            selectedHighlight = found.highlight
            selectedCushion = found.cushion
        } else {
            selectedBounds = null
            selectedHighlight = null
            selectedCushion = null
        }
    }
}

internal val LocalLiquidChipFluidHost = compositionLocalOf<LiquidChipFluidHost?> { null }
