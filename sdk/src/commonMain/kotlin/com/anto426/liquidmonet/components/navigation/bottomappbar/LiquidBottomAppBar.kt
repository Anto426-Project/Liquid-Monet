package com.anto426.liquidmonet.components.navigation.bottomappbar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.anto426.liquidmonet.glass.LiquidGlassBackdropPolicy
import com.anto426.liquidmonet.glass.LiquidGlassContainerMode
import com.anto426.liquidmonet.glass.LiquidGlassRole
import com.anto426.liquidmonet.glass.LocalLiquidGlassContainerMode
import com.anto426.liquidmonet.glass.emptyLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.liquidGlass
import com.anto426.liquidmonet.glass.overlay.LocalLiquidGlassContentBackdrop
import com.anto426.liquidmonet.glass.resolveLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.runtime.LocalLiquidGlassPerformance
import com.anto426.liquidmonet.motion.LiquidMotion
import com.anto426.liquidmonet.motion.animateLiquidDpAsState
import com.anto426.liquidmonet.motion.animateLiquidFloatAsState
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.RoundedRectangle

/**
 * Floating refractive bottom action bar pairing contextual icon/button actions with an optional
 * integrated [floatingActionButton] slot and smooth [visible] auto-hide motion.
 */
@Composable
fun LiquidBottomAppBar(
    actions: @Composable RowScope.() -> Unit,
    modifier: Modifier = Modifier,
    floatingActionButton: (@Composable () -> Unit)? = null,
    visible: Boolean = true,
    applyNavigationBarsPadding: Boolean = true,
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
    backdropPolicy: LiquidGlassBackdropPolicy = LiquidGlassBackdropPolicy.SceneFirst,
) {
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop, policy = backdropPolicy)
    val performance = LocalLiquidGlassPerformance.current
    val shape = remember { RoundedRectangle(28.dp) }

    val offsetY by
        animateLiquidDpAsState(
            targetValue = if (visible) 0.dp else 112.dp,
            animationSpec =
                LiquidMotion.spring(
                    performance = performance,
                    dampingRatio = LiquidMotion.SpatialDampingRatio,
                    stiffness = LiquidMotion.SpatialStiffness,
                ),
            label = "bottomAppBarOffsetY",
        )
    val visibilityAlpha by
        animateLiquidFloatAsState(
            targetValue = if (visible) 1f else 0f,
            animationSpec = LiquidMotion.tween(performance, LiquidMotion.FastDurationMillis),
            label = "bottomAppBarAlpha",
        )

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .then(if (applyNavigationBarsPadding) Modifier.navigationBarsPadding() else Modifier)
                .graphicsLayer {
                    translationY = offsetY.toPx()
                    alpha = visibilityAlpha
                }
                .heightIn(min = 64.dp)
                .liquidGlass(
                    backdrop = effectiveBackdrop,
                    shape = shape,
                    role = LiquidGlassRole.Navigation,
                    backdropPolicy = backdropPolicy,
                )
                .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        CompositionLocalProvider(
            LocalLiquidGlassContentBackdrop provides effectiveBackdrop,
            LocalLiquidGlassContainerMode provides LiquidGlassContainerMode.Shared,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                content = actions,
            )
            Spacer(modifier = Modifier.weight(1f))
            if (floatingActionButton != null) {
                Box(contentAlignment = Alignment.Center) {
                    floatingActionButton()
                }
            }
        }
    }
}
