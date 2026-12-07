package com.anto426.liquidmonet.components.layout.carousel

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.anto426.liquidmonet.components.navigation.pagination.LiquidPageIndicator
import com.anto426.liquidmonet.glass.emptyLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.resolveLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.runtime.LocalLiquidGlassPerformance
import com.kyant.backdrop.Backdrop
import kotlin.math.abs
import kotlinx.coroutines.launch

/** Visual layout presets for [LiquidCarousel]. */
enum class LiquidCarouselStyle {
    /** Prominent focal item with neighboring peeks and subtle depth scaling. */
    Hero,

    /** Free-flowing horizontal strip of uniform glass cards. */
    Uncontained,

    /** Centered snapping carousel where the focused page scales up softly. */
    Centered,
}

/** Computed per-item scale, alpha, and parallax offset based on signed page offset. */
@Immutable
data class LiquidCarouselItemTransform(
    val scale: Float,
    val alpha: Float,
    val parallaxFraction: Float,
)

/**
 * Pure geometry helper computing scale, alpha, and parallax for a carousel page at
 * [signedPageOffset] (`0f` = active centered page).
 */
fun computeLiquidCarouselTransform(
    signedPageOffset: Float,
    style: LiquidCarouselStyle,
    reduceMotion: Boolean = false,
): LiquidCarouselItemTransform {
    val clampedAbs = abs(signedPageOffset).coerceIn(0f, 1.5f)
    val t = clampedAbs.coerceIn(0f, 1f)
    if (reduceMotion) {
        return LiquidCarouselItemTransform(
            scale = 1f,
            alpha = lerp(1f, 0.85f, t),
            parallaxFraction = 0f,
        )
    }
    return when (style) {
        LiquidCarouselStyle.Hero ->
            LiquidCarouselItemTransform(
                scale = lerp(1f, 0.90f, t),
                alpha = lerp(1f, 0.72f, t),
                parallaxFraction = signedPageOffset.coerceIn(-1f, 1f) * 0.16f,
            )
        LiquidCarouselStyle.Centered ->
            LiquidCarouselItemTransform(
                scale = lerp(1f, 0.93f, t),
                alpha = lerp(1f, 0.80f, t),
                parallaxFraction = signedPageOffset.coerceIn(-1f, 1f) * 0.10f,
            )
        LiquidCarouselStyle.Uncontained ->
            LiquidCarouselItemTransform(
                scale = lerp(1f, 0.97f, t),
                alpha = lerp(1f, 0.92f, t),
                parallaxFraction = 0f,
            )
    }
}

/**
 * Elastic multi-item glass carousel built on [HorizontalPager] with optical depth scaling,
 * parallax, and optional synchronized [LiquidPageIndicator].
 */
@Composable
fun <T> LiquidCarousel(
    items: List<T>,
    modifier: Modifier = Modifier,
    style: LiquidCarouselStyle = LiquidCarouselStyle.Centered,
    itemWidth: Dp = 264.dp,
    itemSpacing: Dp = 12.dp,
    showPageIndicator: Boolean = true,
    clipToBounds: Boolean = true,
    pagerState: PagerState = rememberPagerState(pageCount = { items.size.coerceAtLeast(1) }),
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
    itemContent: @Composable (item: T, index: Int, pageOffsetFraction: Float) -> Unit,
) {
    if (items.isEmpty()) return
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop)
    val performance = LocalLiquidGlassPerformance.current
    val reduceMotion = performance.motionScale <= 0f
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth().then(if (clipToBounds) Modifier.clipToBounds() else Modifier),
        ) {
            val resolvedItemWidth =
                when (style) {
                    LiquidCarouselStyle.Hero -> (maxWidth * 0.84f).coerceAtMost(itemWidth.coerceAtLeast(260.dp))
                    LiquidCarouselStyle.Centered -> itemWidth.coerceAtMost(maxWidth - 40.dp)
                    LiquidCarouselStyle.Uncontained -> itemWidth.coerceAtMost(maxWidth - 20.dp)
                }.coerceAtLeast(140.dp)

            val horizontalPadding =
                when (style) {
                    LiquidCarouselStyle.Hero,
                    LiquidCarouselStyle.Centered -> ((maxWidth - resolvedItemWidth) / 2f).coerceAtLeast(12.dp)
                    LiquidCarouselStyle.Uncontained -> 4.dp
                }

            HorizontalPager(
                state = pagerState,
                pageSize = PageSize.Fixed(resolvedItemWidth),
                pageSpacing = itemSpacing,
                contentPadding = PaddingValues(horizontal = horizontalPadding),
                modifier = Modifier.fillMaxWidth(),
            ) { page ->
                val safePage = page.coerceIn(items.indices)
                val signedOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                val transform =
                    computeLiquidCarouselTransform(
                        signedPageOffset = signedOffset,
                        style = style,
                        reduceMotion = reduceMotion,
                    )

                Box(
                    modifier =
                        Modifier.fillMaxWidth().graphicsLayer {
                            scaleX = transform.scale
                            scaleY = transform.scale
                            alpha = transform.alpha
                        },
                ) {
                    itemContent(items[safePage], safePage, transform.parallaxFraction)
                }
            }
        }

        if (showPageIndicator && items.size > 1) {
            LiquidPageIndicator(
                pageCount = items.size,
                currentPage = pagerState.currentPage.coerceIn(items.indices),
                onPageSelected = { target ->
                    coroutineScope.launch { pagerState.animateScrollToPage(target) }
                },
                backdrop = effectiveBackdrop,
            )
        }
    }
}
