package com.anto426.liquidmonet.components.feedback.shimmer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.anto426.liquidmonet.components.feedback.shimmer.motion.LiquidShimmerMotion
import com.anto426.liquidmonet.glass.LiquidGlassRole
import com.anto426.liquidmonet.glass.emptyLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.liquidGlass
import com.anto426.liquidmonet.glass.resolveLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.runtime.LocalLiquidGlassPerformance
import com.anto426.liquidmonet.glass.runtime.animateFunctionalContent
import com.anto426.liquidmonet.motion.rememberLiquidInfiniteTransition
import com.anto426.liquidmonet.theme.LiquidGlassTheme
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.emptyBackdrop
import com.kyant.shapes.Capsule
import com.kyant.shapes.RoundedRectangle

/** Built-in skeleton layout presets for [LiquidSkeleton]. */
enum class LiquidSkeletonPreset {
    /** Single shimmer placeholder rectangle/capsule (equivalent to [LiquidShimmerBox]). */
    Box,

    /** List row placeholder with optional circular avatar and trailing pill. */
    ListItem,

    /** Media + text glass card placeholder. */
    Card,

    /** Multi-column KPI bento grid placeholder. */
    BentoGrid,

    /** Centered profile header placeholder. */
    ProfileHeader,
}

/**
 * Canonical Liquid Glass skeleton placeholder supporting single shapes ([LiquidSkeletonPreset.Box])
 * and ready-made structural presets ([LiquidSkeletonPreset.ListItem], [LiquidSkeletonPreset.Card],
 * [LiquidSkeletonPreset.BentoGrid], [LiquidSkeletonPreset.ProfileHeader]).
 */
@Composable
fun LiquidSkeleton(
    modifier: Modifier = Modifier,
    preset: LiquidSkeletonPreset = LiquidSkeletonPreset.Box,
    shape: Shape = RoundedRectangle(16.dp),
    tint: Color = Color.Unspecified,
    showAvatar: Boolean = true,
    showTrailing: Boolean = false,
    showMedia: Boolean = true,
    lineCount: Int = 2,
    columns: Int = 2,
    tileCount: Int = 4,
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
) {
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop)
    when (preset) {
        LiquidSkeletonPreset.Box -> {
            LiquidShimmerBox(
                modifier = modifier,
                shape = shape,
                backdrop = effectiveBackdrop,
                tint = tint,
            )
        }

        LiquidSkeletonPreset.ListItem -> {
            Row(
                modifier = modifier.fillMaxWidth().padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (showAvatar) {
                    LiquidShimmerBox(
                        modifier = Modifier.size(44.dp),
                        shape = CircleShape,
                        backdrop = effectiveBackdrop,
                        tint = tint,
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    LiquidShimmerBox(
                        modifier = Modifier.fillMaxWidth(0.68f).height(14.dp),
                        shape = Capsule(),
                        backdrop = effectiveBackdrop,
                        tint = tint,
                    )
                    LiquidShimmerBox(
                        modifier = Modifier.fillMaxWidth(0.45f).height(11.dp),
                        shape = Capsule(),
                        backdrop = effectiveBackdrop,
                        tint = tint,
                    )
                }
                if (showTrailing) {
                    LiquidShimmerBox(
                        modifier = Modifier.size(width = 48.dp, height = 24.dp),
                        shape = Capsule(),
                        backdrop = effectiveBackdrop,
                        tint = tint,
                    )
                }
            }
        }

        LiquidSkeletonPreset.Card -> {
            val cardShape = remember { RoundedRectangle(24.dp) }
            Column(
                modifier =
                    modifier
                        .fillMaxWidth()
                        .liquidGlass(
                            backdrop = effectiveBackdrop,
                            shape = cardShape,
                            role = LiquidGlassRole.Surface,
                        )
                        .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (showMedia) {
                    LiquidShimmerBox(
                        modifier = Modifier.fillMaxWidth().height(124.dp),
                        shape = RoundedRectangle(16.dp),
                        backdrop = effectiveBackdrop,
                        tint = tint,
                    )
                }
                LiquidShimmerBox(
                    modifier = Modifier.fillMaxWidth(0.60f).height(16.dp),
                    shape = Capsule(),
                    backdrop = effectiveBackdrop,
                    tint = tint,
                )
                repeat(lineCount.coerceIn(1, 5)) { idx ->
                    LiquidShimmerBox(
                        modifier =
                            Modifier.fillMaxWidth(if (idx == lineCount - 1) 0.52f else 0.92f).height(12.dp),
                        shape = Capsule(),
                        backdrop = effectiveBackdrop,
                        tint = tint,
                    )
                }
            }
        }

        LiquidSkeletonPreset.BentoGrid -> {
            val safeCols = columns.coerceIn(1, 4)
            val safeTiles = tileCount.coerceAtLeast(1)
            val rows = (safeTiles + safeCols - 1) / safeCols
            Column(
                modifier = modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                for (r in 0 until rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        for (c in 0 until safeCols) {
                            val idx = r * safeCols + c
                            if (idx < safeTiles) {
                                LiquidShimmerBox(
                                    modifier = Modifier.weight(1f).height(88.dp),
                                    shape = RoundedRectangle(20.dp),
                                    backdrop = effectiveBackdrop,
                                    tint = tint,
                                )
                            }
                        }
                    }
                }
            }
        }

        LiquidSkeletonPreset.ProfileHeader -> {
            Column(
                modifier = modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                LiquidShimmerBox(
                    modifier = Modifier.size(72.dp),
                    shape = CircleShape,
                    backdrop = effectiveBackdrop,
                    tint = tint,
                )
                LiquidShimmerBox(
                    modifier = Modifier.fillMaxWidth(0.45f).height(16.dp),
                    shape = Capsule(),
                    backdrop = effectiveBackdrop,
                    tint = tint,
                )
                LiquidShimmerBox(
                    modifier = Modifier.fillMaxWidth(0.65f).height(12.dp),
                    shape = Capsule(),
                    backdrop = effectiveBackdrop,
                    tint = tint,
                )
            }
        }
    }
}

/**
 * LiquidShimmerBox - Organic Liquid Glass Skeleton Placeholder Primitive with Size-Proportional
 * Sweeping Optical Caustic Wave.
 */
@Composable
fun LiquidShimmerBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedRectangle(16.dp),
    backdrop: Backdrop = emptyBackdrop(),
    tint: Color = Color.Unspecified,
) {
    val colorScheme = MaterialTheme.colorScheme
    val glassColors = LiquidGlassTheme.colors
    val isLight = colorScheme.surface.luminance() > 0.5f
    val accentColor = if (tint.isSpecified) tint else colorScheme.primary
    val baseFill =
        if (tint.isSpecified) {
            lerp(glassColors.neutralContainer, accentColor.copy(alpha = if (isLight) 0.14f else 0.18f), 0.55f)
        } else {
            colorScheme.onSurface.copy(alpha = if (isLight) 0.075f else 0.11f)
        }
    val causticShoulder = accentColor.copy(alpha = if (isLight) 0.16f else 0.22f)
    val causticPeak =
        if (tint.isSpecified) {
            lerp(accentColor, Color.White, if (isLight) 0.52f else 0.65f)
                .copy(alpha = if (isLight) 0.56f else 0.42f)
        } else {
            lerp(colorScheme.primary, Color.White, if (isLight) 0.78f else 0.85f)
                .copy(alpha = if (isLight) 0.58f else 0.26f)
        }
    val topSheen = Color.White.copy(alpha = if (isLight) 0.30f else 0.10f)

    val animateShimmer = LocalLiquidGlassPerformance.current.animateFunctionalContent
    val infiniteTransition =
        if (animateShimmer) rememberLiquidInfiniteTransition(label = "glassShimmer") else null
    val translateAnim by
        if (infiniteTransition != null) {
            LiquidShimmerMotion.rememberShimmerTranslation(
                transition = infiniteTransition,
                initialValue = 0f,
                targetValue = 1f,
                label = "shimmerTranslation",
            )
        } else {
            remember { mutableFloatStateOf(0.45f) }
        }

    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop)

    Box(
        modifier =
            modifier
                .liquidGlass(
                    backdrop = effectiveBackdrop,
                    shape = shape,
                    role = LiquidGlassRole.Surface,
                )
                .clip(shape)
                .drawWithCache {
                    val minBandPx = 88.dp.toPx()
                    val bandWidth = (size.width * 0.78f).coerceAtLeast(minBandPx)
                    val diagonalDrop = (size.height * 0.45f).coerceAtLeast(12.dp.toPx())
                    val topSheenBrush =
                        Brush.verticalGradient(
                            0.0f to topSheen,
                            0.35f to Color.Transparent,
                            startY = 0f,
                            endY = size.height.coerceAtLeast(1f),
                        )
                    onDrawBehind {
                        drawRect(color = baseFill)

                        val startX = -bandWidth + (size.width + bandWidth * 2f) * translateAnim
                        val endX = startX + bandWidth
                        drawRect(
                            brush =
                                Brush.linearGradient(
                                    0.0f to Color.Transparent,
                                    0.24f to causticShoulder,
                                    0.50f to causticPeak,
                                    0.76f to causticShoulder,
                                    1.0f to Color.Transparent,
                                    start = Offset(startX, 0f),
                                    end = Offset(endX, diagonalDrop),
                                )
                        )
                        drawRect(brush = topSheenBrush)
                    }
                }
    )
}
