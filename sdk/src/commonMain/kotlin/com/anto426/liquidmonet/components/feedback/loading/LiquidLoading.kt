package com.anto426.liquidmonet.components.feedback.loading

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.anto426.liquidmonet.components.feedback.progressbar.LiquidProgressIndicator
import com.anto426.liquidmonet.components.feedback.progressbar.LiquidProgressIndicatorStyle
import com.anto426.liquidmonet.components.feedback.shimmer.LiquidShimmerBox
import com.anto426.liquidmonet.glass.LiquidGlassRole
import com.anto426.liquidmonet.glass.liquidGlass
import com.anto426.liquidmonet.glass.resolveLiquidGlassBackdrop
import com.anto426.liquidmonet.theme.LiquidGlassTheme
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.emptyBackdrop
import com.kyant.shapes.RoundedRectangle

/** Visual style variant for unified LiquidLoading. */
enum class LiquidLoadingStyle {
    /** Organic 360Â° refractive comet ring spinner with meniscus tip. */
    Circular,
    /** Fluid undulating liquid progress wave along a recessed glass channel. */
    Linear,
    /** 3 harmonic refractive liquid glass droplets with subtle surface-tension glide. */
    Dots,
    /** Breathing luminous refractive orb with dual staggered optical ripples. */
    Pulse,
    /** Optical liquid glass skeleton placeholder with diagonal caustic sweep. */
    Shimmer,
    /** Modal liquid glass card overlay with scaled circular indicator and message. */
    Overlay,
}

/** Dimension scale for unified LiquidLoading. */
enum class LiquidLoadingSize {
    Small,
    Medium,
    Large,
}

/**
 * LiquidLoading - Single Unified Organic Liquid Glass Loading & Progress Component.
 *
 * Configurable with a single consistent API:
 *
 * @param style Visual loading style ([LiquidLoadingStyle.Circular], [LiquidLoadingStyle.Linear],
 *   [LiquidLoadingStyle.Dots], [LiquidLoadingStyle.Pulse], [LiquidLoadingStyle.Shimmer],
 *   [LiquidLoadingStyle.Overlay]).
 * @param progress When non-null (0.0f..1.0f), renders determinate progress; when null, runs
 *   infinite indeterminate animation.
 * @param size Dimension scale ([LiquidLoadingSize.Small], [LiquidLoadingSize.Medium],
 *   [LiquidLoadingSize.Large]).
 * @param message Optional text message displayed alongside/beneath the indicator.
 * @param tint Custom color tint (harmonized with Monet theme by default).
 * @param backdrop Optical glass backdrop reference.
 */
@Composable
fun LiquidLoading(
    modifier: Modifier = Modifier,
    style: LiquidLoadingStyle = LiquidLoadingStyle.Circular,
    progress: Float? = null,
    size: LiquidLoadingSize = LiquidLoadingSize.Medium,
    message: String? = null,
    tint: Color = Color.Unspecified,
    shape: Shape = RoundedRectangle(16.dp),
    backdrop: Backdrop = emptyBackdrop(),
) {
    val colorScheme = MaterialTheme.colorScheme
    val glassColors = LiquidGlassTheme.colors
    val hasCustomTint = tint.isSpecified
    val primaryColor = if (hasCustomTint) tint else colorScheme.primary
    val secondaryColor =
        if (hasCustomTint) {
            lerp(primaryColor, colorScheme.tertiary, 0.30f)
        } else {
            colorScheme.tertiary
        }
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop)
    val explicitProgressColor = if (hasCustomTint) tint else null

    when (style) {
        LiquidLoadingStyle.Circular -> {
            val indicatorSize: Dp =
                when (size) {
                    LiquidLoadingSize.Small -> 24.dp
                    LiquidLoadingSize.Medium -> 40.dp
                    LiquidLoadingSize.Large -> 56.dp
                }
            val strokeWidth: Dp =
                when (size) {
                    LiquidLoadingSize.Small -> 2.6.dp
                    LiquidLoadingSize.Medium -> 3.8.dp
                    LiquidLoadingSize.Large -> 4.8.dp
                }

            if (message != null) {
                Row(
                    modifier = modifier,
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    LiquidProgressIndicator(
                        style = LiquidProgressIndicatorStyle.Circular,
                        progress = progress,
                        modifier = Modifier.size(indicatorSize),
                        indicatorSize = indicatorSize,
                        strokeWidth = strokeWidth,
                        progressColor = explicitProgressColor,
                        backdrop = effectiveBackdrop,
                    )
                    Text(
                        text = message,
                        style =
                            if (size == LiquidLoadingSize.Small) {
                                MaterialTheme.typography.bodySmall
                            } else {
                                MaterialTheme.typography.bodyMedium
                            },
                        color = glassColors.content,
                    )
                }
            } else {
                LiquidProgressIndicator(
                    style = LiquidProgressIndicatorStyle.Circular,
                    progress = progress,
                    modifier = modifier.size(indicatorSize),
                    indicatorSize = indicatorSize,
                    strokeWidth = strokeWidth,
                    progressColor = explicitProgressColor,
                    backdrop = effectiveBackdrop,
                )
            }
        }

        LiquidLoadingStyle.Linear -> {
            val heightDp =
                when (size) {
                    LiquidLoadingSize.Small -> 6.dp
                    LiquidLoadingSize.Medium -> 8.dp
                    LiquidLoadingSize.Large -> 10.dp
                }
            Column(modifier = modifier.fillMaxWidth()) {
                if (message != null) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall,
                        color = glassColors.content,
                        modifier = Modifier.padding(bottom = 6.dp),
                    )
                }
                LiquidProgressIndicator(
                    style = LiquidProgressIndicatorStyle.Linear,
                    progress = progress,
                    height = heightDp,
                    progressColor = explicitProgressColor,
                    backdrop = effectiveBackdrop,
                )
            }
        }

        LiquidLoadingStyle.Dots -> {
            LiquidLoadingDots(
                modifier = modifier,
                loadingSize = size,
                primaryColor = primaryColor,
                secondaryColor = secondaryColor,
                hasCustomTint = hasCustomTint,
                message = message,
            )
        }

        LiquidLoadingStyle.Pulse -> {
            LiquidLoadingPulse(
                modifier = modifier,
                loadingSize = size,
                primaryColor = primaryColor,
                secondaryColor = secondaryColor,
                message = message,
                backdrop = effectiveBackdrop,
            )
        }

        LiquidLoadingStyle.Shimmer -> {
            LiquidShimmerBox(
                modifier = modifier,
                shape = shape,
                backdrop = effectiveBackdrop,
                tint = tint,
            )
        }

        LiquidLoadingStyle.Overlay -> {
            LiquidLoadingOverlay(
                modifier = modifier,
                progress = progress,
                loadingSize = size,
                message = message ?: "Caricamento in corso...",
                primaryColor = primaryColor,
                explicitProgressColor = explicitProgressColor,
                backdrop = effectiveBackdrop,
            )
        }
    }
}
